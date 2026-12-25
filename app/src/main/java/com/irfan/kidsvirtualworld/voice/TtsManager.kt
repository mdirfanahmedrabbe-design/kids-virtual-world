package com.irfan.kidsvirtualworld.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.irfan.kidsvirtualworld.story.Emotion
import com.irfan.kidsvirtualworld.world.Character
import com.irfan.kidsvirtualworld.world.Characters
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Wraps Android TextToSpeech: English voices, one pitch/rate per character and emotion,
 * live speaking for the player and file synthesis (WAV) for the movie recorder.
 */
class TtsManager(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private val initLock = Any()
    private var initStarted = false

    private val readyLatch = CountDownLatch(1)
    private val doneLatches = ConcurrentHashMap<String, CountDownLatch>()
    private val voiceLock = Any()

    @Volatile var isReady: Boolean = false
        private set
    @Volatile var englishVoiceAvailable: Boolean = false
        private set
    @Volatile var statusBn: String = "ভয়েস প্রস্তুত হচ্ছে…"
        private set
    /** "দুই রকম ইংরেজি ভয়েস" or "এক রকম ইংরেজি ভয়েস" after init. */
    @Volatile var voiceInfoBn: String = ""
        private set

    private val engineVoices = LinkedHashMap<String, android.speech.tts.Voice>()
    private var selectedVoices = HashMap<String, android.speech.tts.Voice?>() // character id -> voice
    private var fallbackVoice: android.speech.tts.Voice? = null

    fun init() {
        synchronized(initLock) {
            if (initStarted) return
            initStarted = true
        }
        tts = TextToSpeech(appContext) { status -> onInit(status) }
    }

    private fun onInit(status: Int) {
        try {
            val engine = tts
            if (status != TextToSpeech.SUCCESS || engine == null) {
                englishVoiceAvailable = false
                statusBn = "ইংরেজি ভয়েস পাওয়া যায়নি"
                return
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    doneLatches[utteranceId]?.countDown()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    doneLatches[utteranceId]?.countDown()
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    doneLatches[utteranceId]?.countDown()
                }
            })

            val list: List<android.speech.tts.Voice> = try {
                engine.voices?.toList() ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
            for (v in list) {
                val loc = v.locale ?: continue
                if (!loc.language.equals("en", ignoreCase = true)) continue
                if (v.isNetworkConnectionRequired) continue
                engineVoices[v.name] = v
            }
            val infos = engineVoices.values.map { VoiceInfo(it.name, it.locale.toLanguageTag(), it.isNetworkConnectionRequired) }
            val english = infos.filter { it.locale.startsWith("en", ignoreCase = true) }

            if (english.isEmpty()) {
                // No voice list on this engine: ask for English directly.
                val us = engine.setLanguage(Locale.US)
                val ok = us >= TextToSpeech.LANG_AVAILABLE
                if (!ok) engine.setLanguage(Locale.UK)
                englishVoiceAvailable = ok || engine.setLanguage(Locale.UK) >= TextToSpeech.LANG_AVAILABLE
                statusBn = if (englishVoiceAvailable) "ইংরেজি ভয়েস প্রস্তুত" else "ইংরেজি ভয়েস পাওয়া যায়নি"
                voiceInfoBn = if (englishVoiceAvailable) "ফোনের ডিফল্ট ইংরেজি ভয়েস" else ""
                return
            }

            // Pick a voice per character. The narrator takes a second English voice when present.
            for (ch in Characters.all) {
                val info = VoiceMapper.pickVoice(infos, ch)
                selectedVoices[ch.id] = info?.let { engineVoices[it.name] }
            }
            fallbackVoice = engineVoices.values.firstOrNull {
                it.locale.language.equals("en", true) &&
                    (it.locale.country.equals("US", true) || it.locale.country.equals("GB", true))
            } ?: engineVoices.values.first()

            englishVoiceAvailable = true
            statusBn = "ইংরেজি ভয়েস প্রস্তুত"
            val distinct = engineVoices.values.map { it.locale.toLanguageTag() }.distinct().size
            voiceInfoBn = if (engineVoices.size > 1) {
                "${engineVoices.size}টি ইংরেজি ভয়েস পাওয়া গেছে" + if (distinct > 1) " • কথক আলাদা ভয়েসে বলেন" else ""
            } else {
                "একটি ইংরেজি ভয়েস • কথক নিচু গলায় বলেন"
            }
        } catch (e: Exception) {
            englishVoiceAvailable = false
            statusBn = "ইংরেজি ভয়েস পাওয়া যায়নি"
        } finally {
            isReady = true
            readyLatch.countDown()
        }
    }

    /** Waits until the TTS engine finished starting (or the timeout passed). */
    fun awaitReady(timeoutMs: Long): Boolean {
        return try {
            readyLatch.await(timeoutMs, TimeUnit.MILLISECONDS) && isReady && englishVoiceAvailable
        } catch (e: InterruptedException) {
            false
        }
    }

    fun isUsable(): Boolean = isReady && englishVoiceAvailable

    private fun applyVoice(engine: TextToSpeech, character: Character) {
        val v = selectedVoices[character.id] ?: fallbackVoice
        if (v != null) {
            try {
                engine.voice = v
            } catch (e: Exception) {
                // Some engines reject a voice switch mid-run; the language stays English.
            }
        } else {
            engine.language = Locale.US
        }
    }

    private fun paramsBundle(p: VoiceParams) = android.os.Bundle().apply {
        putFloat("rate", p.rate)
        putFloat("pitch", p.pitch)
    }

    /** Speaks one line live. Returns false when TTS is not usable. */
    fun speak(
        text: String,
        character: Character,
        emotion: Emotion,
        speedScale: Float,
        utteranceId: String,
        flush: Boolean = true
    ): Boolean {
        val engine = tts ?: return false
        if (!isUsable()) return false
        val p = VoiceMapper.paramsFor(character, emotion, speedScale)
        return try {
            synchronized(voiceLock) {
                applyVoice(engine, character)
                engine.setPitch(p.pitch)
                engine.setSpeechRate(p.rate)
                val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(text, mode, paramsBundle(p), utteranceId) == TextToSpeech.SUCCESS
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Synthesizes one line into a WAV file for the movie recorder. Blocking: call from a
     * background thread only. The engine's callbacks arrive on the main thread, so the
     * main thread must stay free while this waits.
     */
    fun synthesizeToWav(
        text: String,
        character: Character,
        emotion: Emotion,
        speedScale: Float,
        outFile: File
    ): Boolean {
        val engine = tts ?: return false
        if (!isUsable()) return false
        return try {
            if (outFile.exists()) outFile.delete()
            outFile.parentFile?.mkdirs()
            val p = VoiceMapper.paramsFor(character, emotion, speedScale)
            val id = "kvw_syn_${System.nanoTime()}"
            val latch = CountDownLatch(1)
            doneLatches[id] = latch
            val result: Int
            synchronized(voiceLock) {
                applyVoice(engine, character)
                engine.setPitch(p.pitch)
                engine.setSpeechRate(p.rate)
                result = engine.synthesizeToFile(text, paramsBundle(p), outFile, id)
            }
            if (result != TextToSpeech.SUCCESS) {
                doneLatches.remove(id)
                return false
            }
            latch.await(120, TimeUnit.SECONDS)
            doneLatches.remove(id)
            outFile.exists() && outFile.length() > 44
        } catch (e: Exception) {
            false
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (e: Exception) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
        }
    }
}
