package com.irfan.kidsvirtualworld.engine

import com.irfan.kidsvirtualworld.story.Emotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicSynthTest {

    @Test
    fun musicStaysInsideTheSafeRangeAndIsNotSilent() {
        for (emotion in Emotion.entries) {
            val mood = MusicSynth.moodFor(emotion)
            var peak = 0.0
            var energy = 0.0
            var t = 0.0
            while (t < 12.0) {
                val v = MusicSynth.musicSample(t, mood)
                assertTrue("range at $t for $emotion", v in -0.76..0.76)
                peak = Math.max(peak, Math.abs(v))
                energy += v * v
                t += 0.01
            }
            assertTrue("peak $peak for $emotion", peak > 0.2)
            assertTrue("energy for $emotion", energy > 1.0)
        }
    }

    @Test
    fun musicIsDeterministic() {
        val mood = MusicSynth.moodFor(Emotion.HAPPY)
        for (t in listOf(0.0, 0.37, 1.5, 7.77)) {
            assertEquals(MusicSynth.musicSample(t, mood), MusicSynth.musicSample(t, mood), 0.0)
        }
    }

    @Test
    fun negativeTimeIsSilent() {
        assertEquals(0.0, MusicSynth.musicSample(-1.0, MusicSynth.moodFor(Emotion.HAPPY)), 0.0)
        assertEquals(0.0, MusicSynth.chimeSample(-0.2), 0.0)
        assertEquals(0.0, MusicSynth.popSample(-0.01), 0.0)
    }

    @Test
    fun moodsDifferByEmotion() {
        val happy = MusicSynth.moodFor(Emotion.HAPPY)
        val sad = MusicSynth.moodFor(Emotion.SAD)
        val excited = MusicSynth.moodFor(Emotion.EXCITED)
        assertNotEquals(happy.notes.toList(), sad.notes.toList())
        assertTrue("sad is slower than happy", sad.beatSec > happy.beatSec)
        assertTrue("excited is faster than happy", excited.beatSec < happy.beatSec)
        assertEquals(MusicSynth.moodFor(Emotion.KIND), happy)
        assertEquals(MusicSynth.moodFor(Emotion.CALM), MusicSynth.moodFor(Emotion.CALM))
    }

    @Test
    fun chimeAndPopAreShortAndBounded() {
        var t = 0.0
        while (t < 0.5) {
            val c = MusicSynth.chimeSample(t)
            assertTrue("chime at $t", c in -1.0..1.0)
            t += 0.005
        }
        assertEquals(0.0, MusicSynth.chimeSample(2.0), 0.0)
        assertTrue("chime starts near zero", Math.abs(MusicSynth.chimeSample(0.0)) < 0.01)

        t = 0.0
        while (t < 0.2) {
            val p = MusicSynth.popSample(t)
            assertTrue("pop at $t", p in -1.0..1.0)
            t += 0.005
        }
        assertEquals(0.0, MusicSynth.popSample(0.3), 0.0)
        assertTrue("pop is audible", Math.abs(MusicSynth.popSample(0.03)) > 0.05)
    }
}
