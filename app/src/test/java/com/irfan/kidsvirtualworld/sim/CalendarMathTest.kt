package com.irfan.kidsvirtualworld.sim

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CalendarMathTest {

    private val install = LocalDate.of(2026, 12, 25)

    @Test
    fun installDayIsStepOne() {
        assertEquals(1, CalendarMath.dayIndexFor(install, install))
    }

    @Test
    fun eachDayAddsOneStep() {
        assertEquals(2, CalendarMath.dayIndexFor(install, install.plusDays(1)))
        assertEquals(11, CalendarMath.dayIndexFor(install, install.plusDays(10)))
        assertEquals(31, CalendarMath.dayIndexFor(install, install.plusDays(30)))
    }

    @Test
    fun dayIndexCrossesMonthAndYearBoundaries() {
        // 2026-12-25 + 10 days = 2027-01-04
        assertEquals(11, CalendarMath.dayIndexFor(install, LocalDate.of(2027, 1, 4)))
        // 2028 is a leap year: 2028-02-28 + 1 day = 2028-02-29
        val leapInstall = LocalDate.of(2028, 2, 28)
        assertEquals(2, CalendarMath.dayIndexFor(leapInstall, LocalDate.of(2028, 2, 29)))
        assertEquals(3, CalendarMath.dayIndexFor(leapInstall, LocalDate.of(2028, 3, 1)))
    }

    @Test
    fun dayIndexIsClampedToTheThousandSteps() {
        assertEquals(1000, CalendarMath.dayIndexFor(install, install.plusDays(999)))
        assertEquals(1000, CalendarMath.dayIndexFor(install, install.plusDays(5000)))
    }

    @Test
    fun clockMovedBackNeverGoesBelowOne() {
        assertEquals(1, CalendarMath.dayIndexFor(install, install.minusDays(1)))
        assertEquals(1, CalendarMath.dayIndexFor(install, install.minusYears(1)))
    }

    @Test
    fun daysSinceInstallIsSigned() {
        assertEquals(5L, CalendarMath.daysSinceInstall(install, install.plusDays(5)))
        assertEquals(0L, CalendarMath.daysSinceInstall(install, install))
        assertEquals(-2L, CalendarMath.daysSinceInstall(install, install.minusDays(2)))
    }

    @Test
    fun dateForDayMapsStepBackToCalendarDate() {
        assertEquals(install, CalendarMath.dateForDay(install, 1))
        assertEquals(install.plusDays(9), CalendarMath.dateForDay(install, 10))
        assertEquals(LocalDate.of(2027, 1, 4), CalendarMath.dateForDay(install, 11))
    }
}
