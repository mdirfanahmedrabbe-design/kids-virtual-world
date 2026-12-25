package com.irfan.kidsvirtualworld.story

import com.irfan.kidsvirtualworld.world.Characters
import com.irfan.kidsvirtualworld.world.Places
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class StepGeneratorTest {

    @Test
    fun generatesExactlyOneThousandStepsInOrder() {
        assertEquals(1000, StepGenerator.TOTAL_STEPS)
        val all = StepGenerator.generateAll()
        assertEquals(1000, all.size)
        assertEquals((1..1000).toList(), all.map { it.dayNumber })
    }

    @Test
    fun everyStepIsWellFormed() {
        val placeIds = Places.all.map { it.id }.toSet()
        val emotionIds = Emotion.entries.map { it.id }.toSet()
        val castIds = Characters.all.map { it.id }.toSet()

        for (day in 1..1000) {
            val step = StepGenerator.generate(day)
            assertTrue("titleBn day $day", step.titleBn.isNotBlank())
            assertTrue("titleEn day $day", step.titleEn.isNotBlank())
            assertTrue("goalBn day $day", step.goalBn.isNotBlank())
            assertTrue("goalEn day $day", step.goalEn.isNotBlank())
            assertTrue("learningBn day $day", step.learningBn.isNotBlank())
            assertTrue("learningEn day $day", step.learningEn.isNotBlank())
            assertTrue("scenes day $day", step.scenes.size in 4..6)

            var sum = 0
            for ((i, scene) in step.scenes.withIndex()) {
                assertEquals("scene index", i, scene.index)
                assertTrue("speaker day $day", scene.speakerId in castIds)
                assertTrue("line day $day scene $i", scene.line.isNotBlank())
                assertFalse("placeholder day $day", scene.line.contains("{") || scene.line.contains("}"))
                assertTrue("emotion day $day", scene.emotionId in emotionIds)
                assertTrue("place day $day", scene.placeId in placeIds)
                assertTrue("scene duration day $day", scene.durationSec >= 60)
                sum += scene.durationSec
            }
            assertEquals("total duration day $day", step.totalDurationSec, sum)
            assertTrue("story time day $day = ${step.totalDurationSec}", step.totalDurationSec in 1200..1500)

            // Narrator opens and closes the step; the friends speak in between.
            assertEquals("first speaker day $day", Characters.NARRATOR, step.scenes.first().speakerId)
            assertEquals("last speaker day $day", Characters.NARRATOR, step.scenes.last().speakerId)
            for (i in 1 until step.scenes.size - 1) {
                assertNotEquals("middle speaker day $day", Characters.NARRATOR, step.scenes[i].speakerId)
            }
            // The close must mention the learning point that is shown in the app.
            assertTrue("learning in close day $day", step.scenes.last().line.contains(step.learningEn))
        }
    }

    @Test
    fun isDeterministic() {
        for (day in listOf(1, 2, 7, 50, 51, 333, 777, 999, 1000)) {
            assertEquals("day $day", StepGenerator.generate(day), StepGenerator.generate(day))
        }
    }

    @Test
    fun stepsAreVariedAcrossTheStory() {
        val all = StepGenerator.generateAll()
        assertEquals("titles", 400, all.map { it.titleEn }.distinct().size)
        assertEquals("seasons", 20, all.map { it.seasonIndex }.distinct().size)
        assertEquals("learning points", 20, all.map { it.learningEn }.distinct().size)
        assertTrue("dialogue variety", all.flatMap { it.scenes }.map { it.line }.distinct().size > 300)
        // Every character speaks in the story.
        val speakers = all.flatMap { it.scenes }.map { it.speakerId }.toSet()
        for (ch in Characters.all) {
            assertTrue("${ch.id} speaks", ch.id in speakers)
        }
    }

    @Test
    fun durationStaysBetweenTwentyAndTwentyFiveMinutes() {
        for (day in 1..1000) {
            val d = StepGenerator.durationForDay(day)
            assertTrue("day $day duration $d", d in 20 * 60..25 * 60)
        }
    }

    @Test
    fun sceneCountsCoverFourFiveAndSix() {
        val counts = (1..1000).map { StepGenerator.sceneCountForDay(it) }.toSet()
        assertEquals(setOf(4, 5, 6), counts)
    }

    @Test
    fun rejectsOutOfRangeDay() {
        for (bad in listOf(0, -1, 1001)) {
            try {
                StepGenerator.generate(bad)
                fail("day $bad should be rejected")
            } catch (e: IllegalArgumentException) {
                // expected
            }
        }
    }
}
