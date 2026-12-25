package com.irfan.kidsvirtualworld.sim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatchUpPlannerTest {

    @Test
    fun firstLaunchUnlocksDayOne() {
        val plan = CatchUpPlanner.plan(lastProcessedDay = 0, todayIndex = 1)
        assertEquals(1, plan.todayIndex)
        assertEquals(1, plan.todayDay)
        assertTrue(plan.newMissedDays.isEmpty())
        assertFalse(plan.hasCatchUp)
    }

    @Test
    fun nextDayUnlocksNextStepWithoutMissedDays() {
        val plan = CatchUpPlanner.plan(lastProcessedDay = 1, todayIndex = 2)
        assertEquals(2, plan.todayDay)
        assertTrue(plan.newMissedDays.isEmpty())
    }

    @Test
    fun fourDayGapIsCaughtUpInOrder() {
        val plan = CatchUpPlanner.plan(lastProcessedDay = 1, todayIndex = 5)
        assertEquals(listOf(2, 3, 4), plan.newMissedDays)
        assertEquals(5, plan.todayDay)
        assertTrue(plan.hasCatchUp)
    }

    @Test
    fun sameDayRelaunchAddsNothing() {
        val plan = CatchUpPlanner.plan(lastProcessedDay = 5, todayIndex = 5)
        assertTrue(plan.newMissedDays.isEmpty())
        assertNull(plan.todayDay)
        assertEquals(5, plan.todayIndex)
    }

    @Test
    fun runningThePlanTwiceNeverDuplicatesDays() {
        // Launch after a 10-day absence: day 1 was done before, today is day 11.
        val first = CatchUpPlanner.plan(lastProcessedDay = 1, todayIndex = 11)
        assertEquals((2..10).toList(), first.newMissedDays)
        assertEquals(11, first.todayDay)

        // After the engine has processed the plan, lastProcessedDay is 11.
        val second = CatchUpPlanner.plan(lastProcessedDay = 11, todayIndex = 11)
        assertTrue(second.newMissedDays.isEmpty())
        assertNull(second.todayDay)

        // All new days are unique and do not include already processed days.
        val all = (first.newMissedDays + listOfNotNull(first.todayDay))
        assertEquals(all, all.distinct())
        assertFalse(1 in all)
    }

    @Test
    fun clockMovedBackDoesNothing() {
        val plan = CatchUpPlanner.plan(lastProcessedDay = 10, todayIndex = 8)
        assertTrue(plan.newMissedDays.isEmpty())
        assertNull(plan.todayDay)
        assertEquals(8, plan.todayIndex)
    }

    @Test
    fun storyStopsAtStepOneThousand() {
        val beforeLast = CatchUpPlanner.plan(lastProcessedDay = 998, todayIndex = 1001, totalSteps = 1000)
        assertEquals(listOf(999), beforeLast.newMissedDays)
        assertEquals(1000, beforeLast.todayDay)

        val afterEnd = CatchUpPlanner.plan(lastProcessedDay = 1000, todayIndex = 1002, totalSteps = 1000)
        assertTrue(afterEnd.newMissedDays.isEmpty())
        assertNull(afterEnd.todayDay)
        assertEquals(1000, afterEnd.todayIndex)
    }

    @Test
    fun todayIndexIsClampedIntoTheStory() {
        val p1 = CatchUpPlanner.plan(lastProcessedDay = 0, todayIndex = 0, totalSteps = 1000)
        assertEquals(1, p1.todayIndex)
        assertEquals(1, p1.todayDay)

        val p2 = CatchUpPlanner.plan(lastProcessedDay = 0, todayIndex = 5000, totalSteps = 1000)
        assertEquals(1000, p2.todayIndex)
        assertEquals(999, p2.newMissedDays.size)
        assertEquals(1000, p2.todayDay)
    }

    @Test
    fun lastProcessedDayIsClampedToo() {
        val plan = CatchUpPlanner.plan(lastProcessedDay = 2000, todayIndex = 1000, totalSteps = 1000)
        assertTrue(plan.newMissedDays.isEmpty())
        assertNull(plan.todayDay)
    }
}
