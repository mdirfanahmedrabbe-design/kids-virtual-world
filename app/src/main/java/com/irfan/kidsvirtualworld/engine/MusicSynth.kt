package com.irfan.kidsvirtualworld.engine

import com.irfan.kidsvirtualworld.story.Emotion

/**
 * Tiny procedural music and sound effect generator. No audio files are downloaded or shipped:
 * everything is computed from sine waves, so it costs zero bytes in the APK and zero money.
 */
object MusicSynth {

    data class Mood(
        val notes: DoubleArray,
        val pattern: IntArray,
        val beatSec: Double,
        val bassEveryBeats: Int,
        val gain: Double
    )

    private val HAPPY_MOOD = Mood(
        notes = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25),
        pattern = intArrayOf(0, 2, 4, 2, 5, 4, 3, 1),
        beatSec = 0.42, bassEveryBeats = 4, gain = 1.0
    )
    private val EXCITED_MOOD = Mood(
        notes = doubleArrayOf(293.66, 329.63, 392.00, 440.00, 587.33, 659.25),
        pattern = intArrayOf(0, 2, 3, 5, 4, 3, 2, 4),
        beatSec = 0.34, bassEveryBeats = 4, gain = 1.0
    )
    private val CALM_MOOD = Mood(
        notes = doubleArrayOf(220.00, 261.63, 293.66, 329.63, 392.00, 440.00),
        pattern = intArrayOf(0, 1, 2, 4, 3, 2, 1, 2),
        beatSec = 0.62, bassEveryBeats = 4, gain = 0.9
    )
    private val SAD_MOOD = Mood(
        notes = doubleArrayOf(220.00, 246.94, 261.63, 293.66, 329.63, 349.23),
        pattern = intArrayOf(0, 2, 1, 3, 2, 1, 0, 1),
        beatSec = 0.78, bassEveryBeats = 4, gain = 0.85
    )
    private val SCARED_MOOD = Mood(
        notes = doubleArrayOf(233.08, 261.63, 311.13, 349.23, 392.00, 466.16),
        pattern = intArrayOf(0, 3, 1, 4, 2, 5, 1, 3),
        beatSec = 0.40, bassEveryBeats = 2, gain = 0.85
    )

    fun moodFor(emotion: Emotion): Mood = when (emotion) {
        Emotion.HAPPY, Emotion.KIND -> HAPPY_MOOD
        Emotion.EXCITED -> EXCITED_MOOD
        Emotion.CALM -> CALM_MOOD
        Emotion.SAD -> SAD_MOOD
        Emotion.SCARED, Emotion.SURPRISED -> SCARED_MOOD
    }

    /** Background music sample at absolute time [timeSec], in -0.75..0.75. */
    fun musicSample(timeSec: Double, mood: Mood): Double {
        if (timeSec < 0) return 0.0
        val beatPos = timeSec / mood.beatSec
        val beatIndex = Math.floor(beatPos).toInt()
        val pos = beatPos - beatIndex

        val noteIndex = mood.pattern[Math.floorMod(beatIndex, mood.pattern.size)]
        val freq = mood.notes[Math.floorMod(noteIndex, mood.notes.size)]
        val attack = (pos / 0.10).coerceAtMost(1.0)
        val decay = Math.exp(-3.0 * pos)
        val melody = (Math.sin(2.0 * Math.PI * freq * timeSec) * 0.7 +
            Math.sin(4.0 * Math.PI * freq * timeSec) * 0.18) * attack * decay * 0.58

        // Soft bass pulse.
        val bassPos = beatPos / mood.bassEveryBeats
        val bassBeat = Math.floor(bassPos).toInt()
        val bassFrac = bassPos - bassBeat
        val bassNote = mood.notes[Math.floorMod(bassBeat, mood.notes.size)] / 2.0
        val bass = Math.sin(2.0 * Math.PI * bassNote * timeSec) * Math.exp(-1.6 * bassFrac) * 0.34

        return ((melody + bass) * mood.gain).coerceIn(-0.75, 0.75)
    }

    /** A friendly "ding" played at the start of every scene. [tSec] from 0. */
    fun chimeSample(tSec: Double): Double {
        if (tSec < 0 || tSec > 1.4) return 0.0
        val env = Math.exp(-4.5 * tSec) * (tSec / 0.015).coerceAtMost(1.0)
        return ((Math.sin(2.0 * Math.PI * 880.0 * tSec) * 0.6 +
            Math.sin(2.0 * Math.PI * 1318.5 * tSec) * 0.4) * env * 0.6).coerceIn(-1.0, 1.0)
    }

    /** A small "blip" played just before a character starts to speak. */
    fun popSample(tSec: Double): Double {
        if (tSec < 0 || tSec > 0.14) return 0.0
        val frac = tSec / 0.14
        val freq = 520.0 + 700.0 * frac
        return (Math.sin(2.0 * Math.PI * freq * tSec) * (1.0 - frac) * 0.35).coerceIn(-1.0, 1.0)
    }
}
