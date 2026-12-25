package com.irfan.kidsvirtualworld.sim

import com.irfan.kidsvirtualworld.story.StepGenerator

/**
 * Result of planning one launch.
 * [newMissedDays] are the days that passed while the app was closed (never seen before).
 * [todayDay] is today's step if it was not processed yet, otherwise null.
 */
data class CatchUpPlan(
    val todayIndex: Int,
    val newMissedDays: List<Int>,
    val todayDay: Int?
) {
    val hasCatchUp: Boolean get() = newMissedDays.isNotEmpty()
}

/**
 * Pure planning logic for the daily unlock and catch-up.
 * The plan is computed only from (lastProcessedDay, todayIndex), so running it
 * twice with the saved [lastProcessedDay] gives an empty plan the second time.
 * That is what keeps steps from being duplicated or lost.
 */
object CatchUpPlanner {

    fun plan(
        lastProcessedDay: Int,
        todayIndex: Int,
        totalSteps: Int = StepGenerator.TOTAL_STEPS
    ): CatchUpPlan {
        val today = todayIndex.coerceIn(1, totalSteps)
        val last = lastProcessedDay.coerceIn(0, totalSteps)
        if (today <= last) return CatchUpPlan(today, emptyList(), null)
        val missed = if (today - last > 1) (last + 1 until today).toList() else emptyList()
        return CatchUpPlan(today, missed, today)
    }
}
