package com.irfan.kidsvirtualworld.story

import com.irfan.kidsvirtualworld.world.Characters
import com.irfan.kidsvirtualworld.world.Places
import java.util.Random

/**
 * Deterministic generator for the 1000 steps.
 * Step N always gives the same story on every phone and every run, so a step
 * can be regenerated from its day number and never has to be downloaded.
 */
object StepGenerator {

    const val TOTAL_STEPS = StoryContent.TOTAL_STEPS            // 1000
    const val MIN_DURATION_SEC = 20 * 60                        // 20 minutes
    const val MAX_DURATION_SEC = 25 * 60                        // 25 minutes
    const val MIN_SCENES = 4
    const val MAX_SCENES = 6

    private val castOrder = Characters.kids.map { it.id }

    fun seasonFor(dayNumber: Int): Season {
        val idx = ((dayNumber - 1) / StoryContent.SEASON_LENGTH).coerceIn(0, StoryContent.SEASON_COUNT - 1)
        return StoryContent.seasons[idx]
    }

    fun themeFor(dayNumber: Int): Theme {
        val season = seasonFor(dayNumber)
        val idx = Math.floorMod((dayNumber - 1) + (season.index - 1) * 3, StoryContent.themes.size)
        return StoryContent.themes[idx]
    }

    /** Story time of the step, 1200..1500 seconds (20..25 minutes). */
    fun durationForDay(dayNumber: Int): Int =
        MIN_DURATION_SEC + Math.floorMod(dayNumber * 37 + 11, MAX_DURATION_SEC - MIN_DURATION_SEC + 1)

    fun sceneCountForDay(dayNumber: Int): Int = MIN_SCENES + Math.floorMod(dayNumber, MAX_SCENES - MIN_SCENES + 1)

    fun generate(dayNumber: Int): StoryStep {
        require(dayNumber in 1..TOTAL_STEPS) { "dayNumber must be 1..$TOTAL_STEPS, was $dayNumber" }

        val season = seasonFor(dayNumber)
        val theme = themeFor(dayNumber)
        val rnd = Random(dayNumber * 1_000_003L + 77L)
        val sceneCount = sceneCountForDay(dayNumber)
        val dayInSeason = (dayNumber - 1) % StoryContent.SEASON_LENGTH + 1

        fun placeFor(sceneIdx: Int): String =
            season.places[Math.floorMod(dayInSeason + sceneIdx * 2 + season.index, season.places.size)]

        // Speaker A opens with the wish or the problem, speaker B reacts, speaker C adds the turning point.
        val a = rnd.nextInt(castOrder.size)
        val b = (a + 1 + rnd.nextInt(castOrder.size - 1)) % castOrder.size
        var c = rnd.nextInt(castOrder.size)
        while (c == a || c == b) c = (c + 1) % castOrder.size

        val speakerA = castOrder[a]
        val speakerB = castOrder[b]
        val speakerC = castOrder[c]

        val scenes = ArrayList<Scene>(sceneCount)

        // 1) Narrator opens the day.
        val openLine = StoryContent.narratorOpenings[rnd.nextInt(StoryContent.narratorOpenings.size)]
        val openMiddle = StoryContent.narratorOpeningMiddles[rnd.nextInt(StoryContent.narratorOpeningMiddles.size)]
        val openText = fill(
            openLine.text, dayNumber, season, theme
        ) + " " + fill(openMiddle, dayNumber, season, theme) +
            " Today's goal: " + season.goalEn
        scenes += Scene(
            index = 0, placeId = placeFor(0), speakerId = Characters.NARRATOR,
            line = openText, emotionId = openLine.emotion.id, motion = motionFor(openLine.emotion)
        )

        // 2) Speaker A states the wish or the problem.
        val openA = theme.open[rnd.nextInt(theme.open.size)]
        scenes += Scene(
            index = 1, placeId = placeFor(1), speakerId = speakerA,
            line = openA.text, emotionId = openA.emotion.id, motion = motionFor(openA.emotion)
        )

        // 3) Speaker B reacts.
        val reply = theme.reply[rnd.nextInt(theme.reply.size)]
        scenes += Scene(
            index = 2, placeId = placeFor(2), speakerId = speakerB,
            line = reply.text, emotionId = reply.emotion.id, motion = motionFor(reply.emotion)
        )

        when (sceneCount) {
            5 -> {
                // 4) Speaker B finds the happy ending.
                val resolve = theme.resolve[rnd.nextInt(theme.resolve.size)]
                scenes += Scene(
                    index = 3, placeId = placeFor(3), speakerId = speakerB,
                    line = resolve.text, emotionId = resolve.emotion.id, motion = motionFor(resolve.emotion)
                )
            }
            6 -> {
                // 4) A helper (Dadi or Rahim Chacha) or speaker C gives the turning point.
                if (rnd.nextInt(3) == 0) {
                    val helper = StoryContent.helperLines[rnd.nextInt(StoryContent.helperLines.size)]
                    scenes += Scene(
                        index = 3, placeId = placeFor(3), speakerId = helper.characterId,
                        line = helper.line.text, emotionId = helper.line.emotion.id,
                        motion = motionFor(helper.line.emotion)
                    )
                } else {
                    val turn = theme.turn[rnd.nextInt(theme.turn.size)]
                    scenes += Scene(
                        index = 3, placeId = placeFor(3), speakerId = speakerC,
                        line = turn.text, emotionId = turn.emotion.id, motion = motionFor(turn.emotion)
                    )
                }
                // 5) Speaker A makes everyone happy.
                val resolve = theme.resolve[rnd.nextInt(theme.resolve.size)]
                scenes += Scene(
                    index = 4, placeId = placeFor(4), speakerId = speakerA,
                    line = resolve.text, emotionId = resolve.emotion.id, motion = motionFor(resolve.emotion)
                )
            }
        }

        // Last) Narrator closes the day with the learning point.
        val closeLine = StoryContent.narratorClosings[rnd.nextInt(StoryContent.narratorClosings.size)]
        val farewell = StoryContent.narratorFarewells[rnd.nextInt(StoryContent.narratorFarewells.size)]
        val closeText = fill(closeLine.text, dayNumber, season, theme) + " " +
            fill(farewell, dayNumber, season, theme)
        scenes += Scene(
            index = scenes.size, placeId = placeFor(scenes.size), speakerId = Characters.NARRATOR,
            line = closeText, emotionId = closeLine.emotion.id, motion = motionFor(closeLine.emotion)
        )

        // Give every scene a share of the story time.
        val total = durationForDay(dayNumber)
        val weights = scenes.map { if (it.speakerId == Characters.NARRATOR) 3 else 2 }
        val weightSum = weights.sum()
        var assigned = 0
        val timed = scenes.mapIndexed { i, scene ->
            val d = if (i == scenes.lastIndex) total - assigned else total * weights[i] / weightSum
            assigned += d
            scene.copy(durationSec = d)
        }

        return StoryStep(
            dayNumber = dayNumber,
            titleEn = "${theme.en}: ${season.titleEn}",
            titleBn = "${theme.bn}: ${season.titleBn}",
            goalEn = season.goalEn,
            goalBn = season.goalBn,
            seasonIndex = season.index,
            seasonTitleBn = season.titleBn,
            learningEn = theme.learningEn,
            learningBn = theme.learningBn,
            scenes = timed,
            totalDurationSec = total,
            version = 1
        )
    }

    fun generateAll(): List<StoryStep> = (1..TOTAL_STEPS).map { generate(it) }

    private fun fill(template: String, dayNumber: Int, season: Season, theme: Theme): String =
        template
            .replace("{village}", Places.VILLAGE_EN)
            .replace("{day}", dayNumber.toString())
            .replace("{seasonEn}", season.titleEn)
            .replace("{goalEn}", season.goalEn)
            .replace("{learningEn}", theme.learningEn)

    private fun motionFor(emotion: Emotion): String = when (emotion) {
        Emotion.CALM -> "idle"
        Emotion.HAPPY -> "bounce"
        Emotion.EXCITED -> "jump"
        Emotion.SURPRISED -> "jump"
        Emotion.SAD -> "droop"
        Emotion.SCARED -> "shake"
        Emotion.KIND -> "wave"
    }
}
