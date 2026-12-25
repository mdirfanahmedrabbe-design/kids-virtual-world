package com.irfan.kidsvirtualworld.sim

import com.irfan.kidsvirtualworld.story.StepGenerator
import com.irfan.kidsvirtualworld.story.StoryStep
import java.time.LocalDate

/**
 * Pure state transition that runs on every app launch. It is the single place that
 * decides what happens to missed days, today's step and pending movies.
 * Because it only reads (installDate, lastProcessedDay, records, settings), running it
 * again with the state it returned adds nothing: no step is lost and none is duplicated.
 */
object SimulationRules {

    data class LaunchResult(
        val state: SimState,
        val daysToSave: List<Int>,
        val daysToRender: List<Int>,
        val newAutoCount: Int,
        val newMissedCount: Int,
        val todayDay: Int?
    )

    fun onLaunch(input: SimState, today: LocalDate): LaunchResult {
        var st = input.normalized()
        val todayIso = today.toString()
        val install = runCatching { LocalDate.parse(st.installDate) }.getOrNull() ?: today
        if (st.installDate.isBlank()) st = st.copy(installDate = todayIso)
        val total = if (st.totalDays in 1..StepGenerator.TOTAL_STEPS) st.totalDays else StepGenerator.TOTAL_STEPS
        val todayIndex = CalendarMath.dayIndexFor(install, today, total)
        val plan = CatchUpPlanner.plan(st.lastProcessedDay, todayIndex, total)

        val toSave = LinkedHashSet<Int>()
        val toRender = LinkedHashSet<Int>()
        var newAuto = 0
        var newMissed = 0
        var todayDay: Int? = null

        // 1) Days that passed while the app was closed.
        for (day in plan.newMissedDays) {
            toSave.add(day)
            if (st.record(day) == null) {
                val base = baseRecord(StepGenerator.generate(day), dateFor(install, day))
                if (st.settings.catchUpOn) {
                    st = st.withRecord(base.copy(status = StepStatus.AUTO_DONE, auto = true, completedDate = todayIso))
                    newAuto++
                    toRender.add(day)
                } else {
                    st = st.withRecord(base.copy(status = StepStatus.MISSED))
                    newMissed++
                }
            }
        }

        // 2) Days that were skipped while catch-up was off, and catch-up is switched on now.
        if (st.settings.catchUpOn) {
            for (rec in st.records.filter { it.status == StepStatus.MISSED }.toList()) {
                st = st.withRecord(rec.copy(status = StepStatus.AUTO_DONE, auto = true, completedDate = todayIso))
                toSave.add(rec.day)
                newAuto++
                toRender.add(rec.day)
            }
        }

        // 3) Today's step unlocks once.
        if (plan.todayDay != null) {
            val day = plan.todayDay
            todayDay = day
            toSave.add(day)
            if (st.record(day) == null) {
                st = st.withRecord(baseRecord(StepGenerator.generate(day), dateFor(install, day)))
                toRender.add(day)
            }
        }

        // 4) Every finished step that has no movie yet, plus today's step while its movie is pending.
        for (rec in st.records) if (rec.needsMovie) toRender.add(rec.day)
        st.record(todayIndex)?.let {
            if (it.status == StepStatus.TODAY && !it.movieReady) toRender.add(it.day)
        }

        if (todayIndex > st.lastProcessedDay) st = st.copy(lastProcessedDay = todayIndex)
        st = st.normalized()
        return LaunchResult(st, toSave.toList(), toRender.toList(), newAuto, newMissed, todayDay)
    }

    fun dateFor(install: LocalDate, day: Int): String = CalendarMath.dateForDay(install, day).toString()

    fun baseRecord(step: StoryStep, date: String): StepRecord = StepRecord(
        day = step.dayNumber,
        date = date,
        titleBn = step.titleBn,
        titleEn = step.titleEn,
        durationSec = step.totalDurationSec,
        sceneCount = step.scenes.size,
        status = StepStatus.TODAY
    )
}
