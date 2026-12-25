package com.irfan.kidsvirtualworld.voice

import com.irfan.kidsvirtualworld.story.Emotion
import com.irfan.kidsvirtualworld.world.Character

data class VoiceParams(val pitch: Float, val rate: Float)

/** One English voice installed on the phone. */
data class VoiceInfo(
    val name: String,
    val locale: String,
    val needsNetwork: Boolean = false
)

/**
 * Pure mapping from (character, emotion, speed) to TextToSpeech pitch/rate,
 * and from the installed voices to the voice used for a character.
 */
object VoiceMapper {

    const val MIN_PITCH = 0.5f
    const val MAX_PITCH = 2.0f
    const val MIN_RATE = 0.5f
    const val MAX_RATE = 1.8f
    const val MIN_SPEED = 0.6f
    const val MAX_SPEED = 1.4f

    /** Emotion shifts added to the character's base voice. */
    fun emotionShift(emotion: Emotion): VoiceParams = when (emotion) {
        Emotion.CALM -> VoiceParams(0f, 0f)
        Emotion.HAPPY -> VoiceParams(0.10f, 0.05f)
        Emotion.SURPRISED -> VoiceParams(0.20f, 0.08f)
        Emotion.SAD -> VoiceParams(-0.14f, -0.14f)
        Emotion.EXCITED -> VoiceParams(0.16f, 0.16f)
        Emotion.SCARED -> VoiceParams(0.12f, 0.22f)
        Emotion.KIND -> VoiceParams(-0.04f, -0.10f)
    }

    fun paramsFor(character: Character, emotion: Emotion, speedScale: Float = 1f): VoiceParams {
        val shift = emotionShift(emotion)
        val speed = speedScale.coerceIn(MIN_SPEED, MAX_SPEED)
        val pitch = (character.voice.basePitch + shift.pitch).coerceIn(MIN_PITCH, MAX_PITCH)
        val rate = ((character.voice.baseRate + shift.rate) * speed).coerceIn(MIN_RATE, MAX_RATE)
        return VoiceParams(round2(pitch), round2(rate))
    }

    /**
     * Picks an English voice. The narrator gets a second English voice when one is installed
     * (different name or different English locale); otherwise everyone shares the first one
     * and the narrator is still separated by its lower pitch.
     */
    fun pickVoice(voices: List<VoiceInfo>, character: Character): VoiceInfo? {
        val english = voices.filter { it.locale.startsWith("en", ignoreCase = true) }
        if (english.isEmpty()) return null
        val offline = english.filter { !it.needsNetwork }.ifEmpty { english }
        val primary = offline.firstOrNull { it.locale.startsWith("en_US", true) || it.locale.startsWith("en-US", true) }
            ?: offline.first()
        if (!character.voice.preferSecondVoice) return primary
        val second = offline.firstOrNull { it.name != primary.name && !it.locale.equals(primary.locale, ignoreCase = true) }
            ?: offline.firstOrNull { it.name != primary.name }
        return second ?: primary
    }

    /** Bengali label for the voice height, shown in the character list. */
    fun pitchBandBn(character: Character): String = when {
        character.voice.basePitch < 0.9f -> "নিচু গলা"
        character.voice.basePitch < 1.3f -> "মাঝারি গলা"
        else -> "চড়া, শিশুসুলভ গলা"
    }

    private fun round2(v: Float): Float = Math.round(v * 100f) / 100f
}
