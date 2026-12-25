package com.irfan.kidsvirtualworld.sim

import com.irfan.kidsvirtualworld.story.StepGenerator
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Pure date math for the daily simulation. Day 1 is the install day. */
object CalendarMath {

    /** Whole days from the install day to [today]. Can be negative if the clock was moved back. */
    fun daysSinceInstall(installDate: LocalDate, today: LocalDate): Long =
        ChronoUnit.DAYS.between(installDate, today)

    /** Step number for [today], always clamped to 1..totalSteps. Day 1 = install day. */
    fun dayIndexFor(installDate: LocalDate, today: LocalDate, totalSteps: Int = StepGenerator.TOTAL_STEPS): Int {
        val raw = daysSinceInstall(installDate, today) + 1L
        return raw.coerceIn(1L, totalSteps.toLong()).toInt()
    }

    /** Calendar date that belongs to a step number. */
    fun dateForDay(installDate: LocalDate, dayNumber: Int): LocalDate =
        installDate.plusDays((dayNumber - 1).toLong())
}
