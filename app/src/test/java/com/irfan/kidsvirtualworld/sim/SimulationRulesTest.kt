package com.irfan.kidsvirtualworld.sim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SimulationRulesTest {

    private val day1 = LocalDate.of(2026, 12, 25)

    @Test
    fun firstLaunchCreatesTodayRecordAndInstalls() {
        val result = SimulationRules.onLaunch(SimState(), day1)
        val st = result.state
        assertEquals("2026-12-25", st.installDate)
        assertEquals(1, st.lastProcessedDay)
        assertEquals(1, st.records.size)
        val rec = st.record(1)!!
        assertEquals(StepStatus.TODAY, rec.status)
        assertFalse(rec.auto)
        assertEquals("2026-12-25", rec.date)
        assertEquals(listOf(1), result.daysToSave)
        assertEquals(listOf(1), result.daysToRender)
        assertEquals(1, result.todayDay)
        assertEquals(0, result.newAutoCount)

        // Re-launching the same day changes nothing and never duplicates the record.
        val again = SimulationRules.onLaunch(st, day1)
        assertEquals(1, again.state.records.size)
        assertEquals(0, again.newAutoCount)
        assertNull(again.todayDay)
        assertTrue(again.daysToSave.isEmpty())
        // The movie for today is still pending, so it is queued again (not re-created).
        assertEquals(listOf(1), again.daysToRender)
    }

    @Test
    fun missedDaysAreCaughtUpInOrderWithTheirOwnDates() {
        val first = SimulationRules.onLaunch(SimState(), day1).state
        val today = day1.plusDays(3) // days 2, 3 were missed, today is day 4
        val result = SimulationRules.onLaunch(first, today)
        val st = result.state

        assertEquals(4, st.lastProcessedDay)
        assertEquals(listOf(1, 2, 3, 4), st.records.map { it.day })
        assertTrue(result.daysToRender.containsAll(listOf(2, 3)))

        for (d in listOf(2, 3)) {
            val rec = st.record(d)!!
            assertEquals(StepStatus.AUTO_DONE, rec.status)
            assertTrue(rec.auto)
            assertEquals(SimulationRules.dateFor(day1, d), rec.date)
            assertEquals(today.toString(), rec.completedDate)
            assertTrue(rec.titleBn.isNotBlank())
            assertTrue(rec.needsMovie)
        }
        val todayRec = st.record(4)!!
        assertEquals(StepStatus.TODAY, todayRec.status)
        assertFalse(todayRec.auto)
        assertEquals("2026-12-28", todayRec.date)
        assertEquals(2, result.newAutoCount)
        assertEquals(0, result.newMissedCount)
        assertEquals(4, result.todayDay)
        assertTrue(result.daysToRender.containsAll(listOf(2, 3, 4)))
    }

    @Test
    fun catchUpIsIdempotentAfterTheMovieQueueIsProcessed() {
        val install = SimulationRules.onLaunch(SimState(), day1).state
        val first = SimulationRules.onLaunch(install, day1.plusDays(5))

        // Simulate that all movies were rendered and records settled.
        var settled = first.state
        for (rec in settled.records.toList()) {
            settled = settled.withRecord(rec.copy(movieReady = true, movieBytes = 1000L, status = if (rec.status == StepStatus.TODAY) StepStatus.DONE else rec.status, completedDate = if (rec.status == StepStatus.TODAY) day1.plusDays(5).toString() else rec.completedDate))
        }
        val second = SimulationRules.onLaunch(settled, day1.plusDays(5))
        assertEquals(settled.records, second.state.records)
        assertTrue(second.daysToRender.isEmpty())
        assertEquals(0, second.newAutoCount)
        assertTrue(second.daysToSave.isEmpty())
        assertEquals(second.state.records.map { it.day }.distinct().size, second.state.records.size)
    }

    @Test
    fun catchUpOffMarksDaysMissedButKeepsThem() {
        val install = SimulationRules.onLaunch(SimState(settings = Settings(catchUpOn = false)), day1).state
        val result = SimulationRules.onLaunch(install, day1.plusDays(2)) // day 2 missed, today day 3
        val st = result.state

        val rec2 = st.record(2)!!
        assertEquals(StepStatus.MISSED, rec2.status)
        assertFalse(rec2.auto)
        assertFalse(rec2.isFinished)
        assertEquals("", rec2.completedDate)
        assertEquals(1, result.newMissedCount)
        assertEquals(0, result.newAutoCount)
        assertEquals(3, st.records.size)
        assertEquals(StepStatus.TODAY, st.record(3)!!.status)
        // Only today's movie is queued; the missed day waits for the user or for catch-up.
        assertFalse(2 in result.daysToRender)
        assertTrue(3 in result.daysToRender)
    }

    @Test
    fun switchingCatchUpOnLaterFinishesSkippedDaysWithoutDuplicates() {
        val install = SimulationRules.onLaunch(SimState(settings = Settings(catchUpOn = false)), day1).state
        val missed = SimulationRules.onLaunch(install, day1.plusDays(2)).state
        val today = day1.plusDays(2)

        // Turn catch-up on and launch again on the same day.
        val enabled = missed.copy(settings = missed.settings.copy(catchUpOn = true))
        val result = SimulationRules.onLaunch(enabled, today)
        val st = result.state

        assertEquals(3, st.records.size)
        assertEquals(1, result.newAutoCount)
        val rec2 = st.record(2)!!
        assertEquals(StepStatus.AUTO_DONE, rec2.status)
        assertTrue(rec2.auto)
        assertEquals(today.toString(), rec2.completedDate)
        assertTrue(2 in result.daysToRender)
        // Running again adds nothing.
        val again = SimulationRules.onLaunch(st, today)
        assertEquals(st.records, again.state.records)
        assertEquals(0, again.newAutoCount)
    }

    @Test
    fun duplicateStoredRecordsAreMergedAndNeverGrow() {
        val base = SimulationRules.onLaunch(SimState(), day1).state
        val todayRec = base.record(1)!!
        val duplicate = base.copy(
            records = listOf(
                todayRec,
                todayRec.copy(status = StepStatus.DONE, movieReady = true, movieBytes = 500L, completedDate = "2026-12-25"),
                todayRec.copy(day = 1, titleBn = "old")
            )
        )
        val result = SimulationRules.onLaunch(duplicate, day1)
        assertEquals(1, result.state.records.size)
        // The most complete record wins.
        assertEquals(StepStatus.DONE, result.state.record(1)!!.status)
        assertTrue(result.state.record(1)!!.movieReady)
    }

    @Test
    fun clockMovedBackChangesNothing() {
        val install = SimulationRules.onLaunch(SimState(), day1).state
        val later = SimulationRules.onLaunch(install, day1.plusDays(4)).state
        val back = SimulationRules.onLaunch(later, day1.plusDays(1))
        assertEquals(later.records, back.state.records)
        assertEquals(5, back.state.lastProcessedDay)
        assertTrue(back.daysToSave.isEmpty())
        // Only already known steps with a pending movie are queued again; no new day is created.
        assertTrue(back.daysToRender.all { d -> later.records.any { it.day == d } })
        assertFalse(5 in back.daysToRender)
        assertNull(back.todayDay)
    }

    @Test
    fun storyEndsAfterStepOneThousand() {
        val install = SimulationRules.onLaunch(SimState(), day1).state
        val far = day1.plusDays(1500)
        val result = SimulationRules.onLaunch(install, far)
        val st = result.state
        assertEquals(1000, st.lastProcessedDay)
        assertEquals(1000, st.records.size)
        assertEquals((1..1000).toList(), st.records.map { it.day })
        assertEquals(1000, result.todayDay)
        // Day 1000 is today's step, days 2..999 were caught up.
        assertEquals(StepStatus.TODAY, st.record(1000)!!.status)
        assertEquals(998, result.newAutoCount)
        assertNotNull(st.record(2))
        assertTrue(st.record(2)!!.auto)

        // A launch on the next day adds nothing.
        val next = SimulationRules.onLaunch(st, far.plusDays(1))
        assertEquals(st.records.size, next.state.records.size)
        assertNull(next.todayDay)
    }
}
