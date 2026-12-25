package com.irfan.kidsvirtualworld.story

import com.irfan.kidsvirtualworld.world.Character
import com.irfan.kidsvirtualworld.world.Characters
import com.irfan.kidsvirtualworld.world.Place
import com.irfan.kidsvirtualworld.world.Places

/** Emotion tag of a line. Drives TTS pitch/rate, face expression and body motion. */
enum class Emotion(val id: String, val bn: String) {
    CALM("calm", "শান্ত"),
    HAPPY("happy", "খুশি"),
    SURPRISED("surprised", "বিস্মিত"),
    SAD("sad", "মন খারাপ"),
    EXCITED("excited", "উত্তেজিত"),
    SCARED("scared", "ভীত"),
    KIND("kind", "স্নেহময়");

    companion object {
        fun fromId(id: String?): Emotion = entries.firstOrNull { it.id == id } ?: CALM
    }
}

/** One scene of a step: where it happens, who speaks, the English line and its emotion. */
data class Scene(
    val index: Int = 0,
    val placeId: String = "",
    val speakerId: String = "",
    val line: String = "",
    val emotionId: String = "calm",
    val durationSec: Int = 0,
    val motion: String = "idle"
) {
    val emotion: Emotion get() = Emotion.fromId(emotionId)
    val speaker: Character get() = Characters.byId(speakerId)
    val place: Place get() = Places.byId(placeId)
}

/** One daily step of the 1000-step story. Stored as JSON in app storage. */
data class StoryStep(
    val dayNumber: Int = 0,
    val titleEn: String = "",
    val titleBn: String = "",
    val goalEn: String = "",
    val goalBn: String = "",
    val seasonIndex: Int = 1,
    val seasonTitleBn: String = "",
    val learningEn: String = "",
    val learningBn: String = "",
    val scenes: List<Scene> = emptyList(),
    val totalDurationSec: Int = 0,
    val version: Int = 1
) {
    fun sceneStartSec(sceneIndex: Int): Int {
        var sum = 0
        for (i in 0 until sceneIndex.coerceAtMost(scenes.size)) sum += scenes[i].durationSec
        return sum
    }
}
