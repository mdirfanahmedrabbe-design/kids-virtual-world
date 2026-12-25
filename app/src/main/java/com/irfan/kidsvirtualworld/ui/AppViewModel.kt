package com.irfan.kidsvirtualworld.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.irfan.kidsvirtualworld.KidsWorldApp
import com.irfan.kidsvirtualworld.sim.UiState
import com.irfan.kidsvirtualworld.story.Scene
import com.irfan.kidsvirtualworld.story.StoryStep
import com.irfan.kidsvirtualworld.world.Character
import kotlinx.coroutines.flow.StateFlow
import java.io.File

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val engine = (app as KidsWorldApp).engine
    val ui: StateFlow<UiState> = engine.ui

    suspend fun stepFor(day: Int): StoryStep? = engine.stepForPlayback(day)

    fun markWatched(day: Int) = engine.markCompletedByWatch(day)

    fun download(day: Int) = engine.downloadMovie(day)

    fun completeMissed(day: Int) = engine.completeMissed(day)

    fun setVoiceOn(on: Boolean) = engine.setVoiceOn(on)

    fun setSpeed(speed: Float) = engine.setSpeed(speed)

    fun setCatchUpOn(on: Boolean) = engine.setCatchUpOn(on)

    fun speakSample(character: Character) = engine.speakSample(character)

    fun stopSpeaking() = engine.stopSpeaking()

    fun setLivePlaying(active: Boolean) = engine.setLivePlaying(active)

    fun speakScene(scene: Scene, speed: Float, utteranceId: String): Boolean =
        engine.tts.speak(scene.line, scene.speaker, scene.emotion, speed, utteranceId)

    fun ttsUsable(): Boolean = engine.tts.isUsable()

    fun ttsStatus(): String = engine.tts.statusBn

    fun clearMessage() = engine.clearMessage()

    fun movieFile(day: Int): File = engine.movieFile(day)

    fun thumbFile(day: Int): File = engine.thumbFile(day)
}
