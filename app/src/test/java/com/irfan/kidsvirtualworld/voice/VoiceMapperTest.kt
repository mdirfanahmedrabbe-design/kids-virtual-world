package com.irfan.kidsvirtualworld.voice

import com.irfan.kidsvirtualworld.story.Emotion
import com.irfan.kidsvirtualworld.world.Characters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceMapperTest {

    @Test
    fun everyCharacterHasADistinctBasePitch() {
        val pitches = Characters.all.map { it.voice.basePitch }
        assertEquals("all base pitches unique", pitches.distinct().size, Characters.all.size)
    }

    @Test
    fun childrenSpeakHigherThanAdultsAndNarratorIsLowest() {
        val narrator = Characters.narrator.voice.basePitch
        val kids = listOf(Characters.tommy, Characters.lily, Characters.rocky, Characters.benu).map { it.voice.basePitch }
        val adults = listOf(Characters.dadi, Characters.rahim).map { it.voice.basePitch }
        assertTrue(narrator < adults.min())
        assertTrue(adults.max() < kids.min())
        assertTrue(Characters.lily.voice.basePitch > Characters.tommy.voice.basePitch)
        assertTrue(Characters.benu.voice.basePitch > Characters.lily.voice.basePitch)
    }

    @Test
    fun narratorPrefersTheSecondEnglishVoice() {
        assertTrue(Characters.narrator.voice.preferSecondVoice)
        for (ch in Characters.kids) assertTrue(!ch.voice.preferSecondVoice)
    }

    @Test
    fun paramsAlwaysStayInsideSafeTtsRanges() {
        for (ch in Characters.all) {
            for (emotion in Emotion.entries) {
                for (speed in listOf(0.6f, 0.8f, 1.0f, 1.2f, 1.4f, 3.0f)) {
                    val p = VoiceMapper.paramsFor(ch, emotion, speed)
                    assertTrue("pitch ${ch.id} $emotion $speed = ${p.pitch}", p.pitch in VoiceMapper.MIN_PITCH..VoiceMapper.MAX_PITCH)
                    assertTrue("rate ${ch.id} $emotion $speed = ${p.rate}", p.rate in VoiceMapper.MIN_RATE..VoiceMapper.MAX_RATE)
                }
            }
        }
    }

    @Test
    fun emotionShiftsPitchAndRateInTheRightDirection() {
        val ch = Characters.tommy
        val calm = VoiceMapper.paramsFor(ch, Emotion.CALM)

        val happy = VoiceMapper.paramsFor(ch, Emotion.HAPPY)
        assertTrue(happy.pitch > calm.pitch)
        assertTrue(happy.rate >= calm.rate)

        val surprised = VoiceMapper.paramsFor(ch, Emotion.SURPRISED)
        assertTrue(surprised.pitch > happy.pitch)

        val excited = VoiceMapper.paramsFor(ch, Emotion.EXCITED)
        assertTrue(excited.rate > calm.rate)
        assertTrue(excited.pitch > calm.pitch)

        val sad = VoiceMapper.paramsFor(ch, Emotion.SAD)
        assertTrue(sad.pitch < calm.pitch)
        assertTrue(sad.rate < calm.rate)

        val scared = VoiceMapper.paramsFor(ch, Emotion.SCARED)
        assertTrue(scared.rate > excited.rate)

        val kind = VoiceMapper.paramsFor(ch, Emotion.KIND)
        assertTrue(kind.pitch < calm.pitch)
        assertTrue(kind.rate < calm.rate)
    }

    @Test
    fun excitementIsSlowerThanScaredAndFasterThanSad() {
        val ch = Characters.maya
        val sad = VoiceMapper.paramsFor(ch, Emotion.SAD).rate
        val calm = VoiceMapper.paramsFor(ch, Emotion.CALM).rate
        val excited = VoiceMapper.paramsFor(ch, Emotion.EXCITED).rate
        val scared = VoiceMapper.paramsFor(ch, Emotion.SCARED).rate
        assertTrue(sad < calm && calm < excited && excited < scared)
    }

    @Test
    fun speedSettingScalesTheRateAndLeavesPitchAlone() {
        val ch = Characters.lily
        val normal = VoiceMapper.paramsFor(ch, Emotion.HAPPY, 1.0f)
        val slow = VoiceMapper.paramsFor(ch, Emotion.HAPPY, 0.8f)
        val fast = VoiceMapper.paramsFor(ch, Emotion.HAPPY, 1.2f)
        assertEquals(normal.pitch, slow.pitch, 0.0001f)
        assertEquals(normal.pitch, fast.pitch, 0.0001f)
        assertTrue(slow.rate < normal.rate)
        assertTrue(fast.rate > normal.rate)
    }

    @Test
    fun calmEmotionDoesNotChangeTheBaseVoice() {
        for (ch in Characters.all) {
            val p = VoiceMapper.paramsFor(ch, Emotion.CALM, 1.0f)
            assertEquals(ch.voice.basePitch, p.pitch, 0.0001f)
            assertEquals(ch.voice.baseRate, p.rate, 0.0001f)
        }
    }

    @Test
    fun noEnglishVoiceMeansNoVoice() {
        assertNull(VoiceMapper.pickVoice(emptyList(), Characters.narrator))
        assertNull(VoiceMapper.pickVoice(listOf(VoiceInfo("bn-1", "bn-BD"), VoiceInfo("hi-1", "hi-IN")), Characters.tommy))
    }

    @Test
    fun firstEnglishVoiceIsUsedWhenOnlyOneExists() {
        val us = VoiceInfo("en-us-x-iom-local", "en-US")
        val picked = VoiceMapper.pickVoice(listOf(VoiceInfo("bn-1", "bn-BD"), us), Characters.narrator)
        assertNotNull(picked)
        assertEquals(us, picked)
        assertSame(us, VoiceMapper.pickVoice(listOf(us), Characters.tommy))
    }

    @Test
    fun narratorGetsTheSecondEnglishVoiceWhenInstalled() {
        val us = VoiceInfo("en-us-x-iom-local", "en-US")
        val gb = VoiceInfo("en-gb-x-gba-local", "en-GB")
        val voices = listOf(us, gb, VoiceInfo("en-us-x-sfg-network", "en-US", needsNetwork = true))

        val narrator = VoiceMapper.pickVoice(voices, Characters.narrator)
        val tommy = VoiceMapper.pickVoice(voices, Characters.tommy)
        val lily = VoiceMapper.pickVoice(voices, Characters.lily)

        assertEquals(us, tommy)
        assertEquals(us, lily)
        assertNotNull(narrator)
        assertEquals(gb, narrator)
    }

    @Test
    fun networkVoicesAreOnlyUsedAsLastResort() {
        val offline = VoiceInfo("en-gb-x-gba-local", "en-GB")
        val network = VoiceInfo("en-us-x-sfg-network", "en-US", needsNetwork = true)
        // Offline GB is the only offline choice, so everybody uses it and the narrator keeps it too.
        assertEquals(offline, VoiceMapper.pickVoice(listOf(network, offline), Characters.narrator))
        assertEquals(offline, VoiceMapper.pickVoice(listOf(network, offline), Characters.tommy))
        // Only a network voice: better than silence.
        assertEquals(network, VoiceMapper.pickVoice(listOf(network), Characters.tommy))
    }

    @Test
    fun voiceHeightLabelsAreInBengali() {
        assertEquals("নিচু গলা", VoiceMapper.pitchBandBn(Characters.narrator))
        assertEquals("নিচু গলা", VoiceMapper.pitchBandBn(Characters.rahim))
        assertEquals("মাঝারি গলা", VoiceMapper.pitchBandBn(Characters.dadi))
        assertEquals("চড়া, শিশুসুলভ গলা", VoiceMapper.pitchBandBn(Characters.tommy))
    }
}
