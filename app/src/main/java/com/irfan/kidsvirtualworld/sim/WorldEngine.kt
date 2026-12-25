package com.irfan.kidsvirtualworld.sim

import android.content.Context
import com.irfan.kidsvirtualworld.media.DownloadsExporter
import com.irfan.kidsvirtualworld.movie.MovieRecorder
import com.irfan.kidsvirtualworld.story.Emotion
import com.irfan.kidsvirtualworld.story.StepGenerator
import com.irfan.kidsvirtualworld.story.StoryStep
import com.irfan.kidsvirtualworld.util.Formats
import com.irfan.kidsvirtualworld.voice.TtsManager
import com.irfan.kidsvirtualworld.world.Character
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

data class MovieJobState(
    val active: Boolean = false,
    val day: Int = 0,
    val index: Int = 1,
    val total: Int = 0,
    val progress: Float = 0f
)

/** Everything the Compose UI draws. */
data class UiState(
    val loaded: Boolean = false,
    val todayDay: Int = 1,
    val todayRecord: StepRecord? = null,
    val todayStep: StoryStep? = null,
    val records: List<StepRecord> = emptyList(),      // newest first
    val settings: Settings = Settings(),
    val movieJob: MovieJobState = MovieJobState(),
    val queueCount: Int = 0,
    val storageMoviesBytes: Long = 0L,
    val storageStepsBytes: Long = 0L,
    val catchUpNote: String = "",
    val ttsStatus: String = "",
    val ttsInfo: String = "",
    val message: String = "",
    val installDate: String = ""
) {
    val finishedCount: Int get() = records.count { it.isFinished }
    val autoDoneCount: Int get() = records.count { it.status == StepStatus.AUTO_DONE }
    val totalDays: Int get() = StepGenerator.TOTAL_STEPS
}

/**
 * The offline "world engine": unlocks one step per day, catches up missed days,
 * stores steps as JSON, and renders each step's movie in a background queue.
 * It has no network code at all.
 */
class WorldEngine(context: Context) {

    private val appContext = context.applicationContext
    private val store = WorldStore(appContext)
    val tts = TtsManager(appContext)
    private val recorder = MovieRecorder(appContext, tts)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    private var state = SimState()
    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    private val movieRequests = Channel<Int>(Channel.UNLIMITED)
    private val queuedDays = LinkedHashSet<Int>()
    private val failedDays = LinkedHashSet<Int>()
    private val stepCache = HashMap<Int, StoryStep>()
    @Volatile private var started = false
    @Volatile private var livePlaying = false
    @Volatile private var catchUpNote = ""
    @Volatile private var movieJob = MovieJobState()
    @Volatile private var message = ""

    fun start() {
        synchronized(this) {
            if (started) return
            started = true
        }
        tts.init()
        scope.launch { movieWorker() }
        scope.launch { launchSequence() }
        scope.launch {
            tts.awaitReady(10_000)
            publish()
        }
    }

    private suspend fun launchSequence() {
        mutex.withLock {
            val loaded = store.loadState().normalized()
            val r = SimulationRules.onLaunch(loaded, LocalDate.now())
            state = r.state
            for (day in r.daysToSave) ensureStep(day)
            for (rec in state.records) {
                if (!rec.movieReady && rec.isFinished) {
                    val f = store.movieFile(rec.day)
                    if (f.exists() && f.length() > 1024) {
                        state = state.withRecord(rec.copy(movieReady = true, movieBytes = f.length()))
                    }
                }
            }
            store.saveState(state)
            catchUpNote = when {
                r.newAutoCount > 0 -> "আপনি ${Formats.bn(r.newAutoCount)}টি দিন অনুপস্থিত ছিলেন। ${Formats.bn(r.newAutoCount)}টি ধাপ স্বয়ংক্রিয়ভাবে শেষ হয়েছে।"
                r.newMissedCount > 0 -> "${Formats.bn(r.newMissedCount)}টি দিন বাদ পড়েছিল। চাইলে সেই ধাপগুলো সম্পন্ন করতে পারেন।"
                else -> ""
            }
            publish()
            for (day in r.daysToRender) enqueueMovie(day)
        }
    }

    private fun ensureStep(day: Int): StoryStep {
        stepCache[day]?.let { return it }
        val stored = store.loadStep(day)
        val step = stored ?: StepGenerator.generate(day).also { store.saveStep(it) }
        stepCache[day] = step
        if (stepCache.size > 12) stepCache.keys.firstOrNull { it != day }?.let { stepCache.remove(it) }
        return step
    }

    suspend fun stepForPlayback(day: Int): StoryStep? = withContext(Dispatchers.IO) {
        mutex.withLock { runCatching { ensureStep(day) }.getOrNull() }
    }

    private fun enqueueMovie(day: Int) {
        synchronized(queuedDays) {
            if (day in queuedDays || day in failedDays) return
            queuedDays.add(day)
        }
        publish()
        movieRequests.trySend(day)
    }

    /** Single background worker: renders one movie at a time, oldest request first. */
    private suspend fun movieWorker() {
        for (day in movieRequests) {
            try {
                // Do not fight the live player for the TTS engine.
                while (livePlaying) delay(1000)
                val rec = mutex.withLock { state.record(day) }
                if (rec == null || (rec.movieReady && store.movieFile(day).exists())) {
                    continue
                }
                val outFile = store.movieFile(day)
                val thumbFile = store.thumbFile(day)
                if (outFile.exists() && outFile.length() > 1024) {
                    // Already rendered earlier (for example before the app was closed).
                    mutex.withLock {
                        val cur = state.record(day)
                        if (cur != null) {
                            state = state.withRecord(settleAfterMovie(cur, outFile.length()))
                            store.saveState(state)
                        }
                    }
                    continue
                }
                val step = mutex.withLock { ensureStep(day) }
                val settings = mutex.withLock { state.settings }
                val index = pendingRenderCount()
                movieJob = MovieJobState(active = true, day = day, index = index, total = index, progress = 0f)
                publish()
                val result = recorder.record(step, outFile, thumbFile, settings.speed, settings.voiceOn) { p ->
                    movieJob = movieJob.copy(progress = p)
                    publish()
                }
                if (result.ok) {
                    mutex.withLock {
                        val cur = state.record(day)
                        if (cur != null) {
                            state = state.withRecord(settleAfterMovie(cur, result.bytes))
                            store.saveState(state)
                        }
                    }
                } else if (result.message != "বাতিল হয়েছে") {
                    failedDays.add(day)
                }
            } catch (e: Exception) {
                failedDays.add(day)
            } finally {
                synchronized(queuedDays) { queuedDays.remove(day) }
                movieJob = MovieJobState()
                publish()
            }
        }
    }

    private fun settleAfterMovie(cur: StepRecord, bytes: Long): StepRecord {
        var updated = cur.copy(movieReady = true, movieBytes = bytes)
        // Rendering today's movie off-screen is a full playthrough, so today's step is complete.
        if (updated.status == StepStatus.TODAY) {
            updated = updated.copy(status = StepStatus.DONE, auto = false, completedDate = LocalDate.now().toString())
        }
        return updated
    }

    private fun pendingRenderCount(): Int = synchronized(queuedDays) { queuedDays.size }

    // ------------------------------------------------------------------ actions

    fun markCompletedByWatch(day: Int) {
        scope.launch {
            mutex.withLock {
                val cur = state.record(day) ?: return@withLock
                if (cur.status == StepStatus.DONE) return@withLock
                val updated = cur.copy(status = StepStatus.DONE, auto = false, completedDate = LocalDate.now().toString())
                state = state.withRecord(updated)
                store.saveState(state)
                publish()
                if (!updated.movieReady) enqueueMovie(day)
            }
        }
    }

    fun completeMissed(day: Int) {
        scope.launch {
            mutex.withLock {
                val cur = state.record(day) ?: return@withLock
                if (cur.status != StepStatus.MISSED) return@withLock
                ensureStep(day)
                val updated = cur.copy(status = StepStatus.DONE, auto = false, completedDate = LocalDate.now().toString())
                state = state.withRecord(updated)
                store.saveState(state)
                publish()
                enqueueMovie(day)
            }
        }
    }

    fun setLivePlaying(active: Boolean) {
        livePlaying = active
        if (active) tts.stop()
    }

    fun setVoiceOn(on: Boolean) = updateSettings { it.copy(voiceOn = on) }

    fun setSpeed(speed: Float) = updateSettings { it.copy(speed = speed) }

    fun setCatchUpOn(on: Boolean) {
        scope.launch {
            mutex.withLock {
                state = state.copy(settings = state.settings.copy(catchUpOn = on))
                store.saveState(state)
                if (on) {
                    for (rec in state.records.filter { it.status == StepStatus.MISSED }.toList()) {
                        ensureStep(rec.day)
                        state = state.withRecord(rec.copy(status = StepStatus.AUTO_DONE, auto = true, completedDate = LocalDate.now().toString()))
                        enqueueMovie(rec.day)
                    }
                    store.saveState(state)
                }
                publish()
            }
        }
    }

    private fun updateSettings(change: (Settings) -> Settings) {
        scope.launch {
            mutex.withLock {
                state = state.copy(settings = change(state.settings))
                store.saveState(state)
                publish()
            }
        }
    }

    fun downloadMovie(day: Int) {
        scope.launch {
            val rec = mutex.withLock { state.record(day) }
            if (rec == null || !rec.movieReady) {
                message = "ভিডিও এখনো তৈরি হয়ে যায়নি।"
                publish()
                return@launch
            }
            val file = store.movieFile(day)
            val name = String.format(java.util.Locale.US, "KidsVirtualWorld_step_%04d.mp4", day)
            val ok = DownloadsExporter.export(appContext, file, name)
            if (ok) {
                mutex.withLock {
                    val cur = state.record(day)
                    if (cur != null) {
                        state = state.withRecord(cur.copy(exported = true))
                        store.saveState(state)
                    }
                    message = "ভিডিও Downloads/KidsVirtualWorld ফোল্ডারে সেভ হয়েছে।"
                    publish()
                }
            } else {
                message = "ডাউনলোড হয়নি। ফোনের জায়গা দেখে আবার চেষ্টা করুন।"
                publish()
            }
        }
    }

    fun speakSample(character: Character) {
        if (!tts.isUsable()) {
            message = "ইংরেজি ভয়েস পাওয়া যায়নি। ফোনের Text-to-Speech সেটিংসে English voice ইনস্টল করুন।"
            publish()
            return
        }
        val ok = tts.speak(character.sampleLine, character, Emotion.HAPPY, state.settings.speed, "sample_${character.id}")
        if (!ok) {
            message = "ভয়েস চালানো যায়নি।"
            publish()
        }
    }

    fun stopSpeaking() = tts.stop()

    fun clearMessage() {
        if (message.isNotEmpty()) {
            message = ""
            publish()
        }
    }

    fun movieFile(day: Int): File = store.movieFile(day)

    fun thumbFile(day: Int): File = store.thumbFile(day)

    // ------------------------------------------------------------------ state publishing

    private fun publish() {
        val s = state
        val todayDay = todayIndexOf(s)
        val recs = s.records.sortedByDescending { it.day }
        val todayRec = s.record(todayDay) ?: recs.firstOrNull { it.status == StepStatus.TODAY }
        val todayStep = try {
            if (todayRec != null) stepCache[todayRec.day] ?: store.loadStep(todayRec.day) ?: StepGenerator.generate(todayRec.day).also { stepCache[todayRec.day] = it }
            else null
        } catch (e: Exception) {
            null
        }
        val job = movieJob
        _ui.value = UiState(
            loaded = true,
            todayDay = todayRec?.day ?: todayDay,
            todayRecord = todayRec,
            todayStep = todayStep,
            records = recs,
            settings = s.settings,
            movieJob = if (job.active) job else MovieJobState(),
            queueCount = pendingRenderCount(),
            storageMoviesBytes = recs.sumOf { it.movieBytes },
            storageStepsBytes = try { store.stepsDirBytes() } catch (e: Exception) { 0L },
            catchUpNote = catchUpNote,
            ttsStatus = tts.statusBn,
            ttsInfo = tts.voiceInfoBn,
            message = message,
            installDate = s.installDate
        )
    }

    private fun todayIndexOf(s: SimState): Int {
        val install = runCatching { LocalDate.parse(s.installDate) }.getOrNull() ?: return 1
        return CalendarMath.dayIndexFor(install, LocalDate.now(), s.totalDays.coerceIn(1, StepGenerator.TOTAL_STEPS))
    }
}
