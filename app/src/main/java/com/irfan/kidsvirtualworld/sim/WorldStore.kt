package com.irfan.kidsvirtualworld.sim

import android.content.Context
import android.util.AtomicFile
import com.google.gson.GsonBuilder
import com.irfan.kidsvirtualworld.story.StoryStep
import java.io.File
import java.util.Locale

/**
 * Local storage only: filesDir/state.json for progress and settings,
 * filesDir/steps/step_0001.json for the generated steps, filesDir/movies/ for MP4s.
 * Nothing leaves the phone and nothing is ever deleted by the app.
 */
class WorldStore(context: Context) {

    private val root: File = context.filesDir
    val stepsDir = File(root, "steps")
    val moviesDir = File(root, "movies")
    val thumbsDir = File(moviesDir, "thumbs")
    private val stateFile = File(root, "state.json")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    init {
        stepsDir.mkdirs()
        moviesDir.mkdirs()
        thumbsDir.mkdirs()
    }

    fun loadState(): SimState {
        return try {
            if (!stateFile.exists()) return SimState()
            val text = stateFile.readText()
            if (text.isBlank()) return SimState()
            gson.fromJson(text, SimState::class.java)?.normalized() ?: SimState()
        } catch (e: Exception) {
            SimState()
        }
    }

    fun saveState(state: SimState) {
        val atomic = AtomicFile(stateFile)
        var stream: java.io.FileOutputStream? = null
        try {
            stream = atomic.startWrite()
            stream.write(gson.toJson(state).toByteArray(Charsets.UTF_8))
            atomic.finishWrite(stream)
        } catch (e: Exception) {
            if (stream != null) atomic.failWrite(stream)
        }
    }

    fun stepFile(day: Int): File = File(stepsDir, String.format(Locale.US, "step_%04d.json", day))

    fun saveStep(step: StoryStep) {
        try {
            stepFile(step.dayNumber).writeText(gson.toJson(step))
        } catch (e: Exception) {
            // The step can always be regenerated from its day number.
        }
    }

    fun stepExists(day: Int): Boolean = stepFile(day).exists()

    fun loadStep(day: Int): StoryStep? {
        return try {
            val f = stepFile(day)
            if (!f.exists()) null else gson.fromJson(f.readText(), StoryStep::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun movieFile(day: Int): File = File(moviesDir, String.format(Locale.US, "step_%04d.mp4", day))

    fun thumbFile(day: Int): File = File(thumbsDir, String.format(Locale.US, "step_%04d.jpg", day))

    fun stepsDirBytes(): Long = dirBytes(stepsDir)

    fun moviesDirBytes(): Long = dirBytes(moviesDir)

    private fun dirBytes(dir: File): Long {
        var total = 0L
        try {
            dir.listFiles()?.forEach { f ->
                if (f.isDirectory) total += dirBytes(f) else total += f.length()
            }
        } catch (e: Exception) {
        }
        return total
    }
}
