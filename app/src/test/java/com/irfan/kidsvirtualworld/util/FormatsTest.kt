package com.irfan.kidsvirtualworld.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FormatsTest {

    @Test
    fun digitsBecomeBengaliDigits() {
        assertEquals("১২৩৪৫৬৭৮৯০", Formats.bn("1234567890"))
        assertEquals("ধাপ ১২ / ১০০০", Formats.bn("ধাপ 12 / 1000"))
        assertEquals("", Formats.bn(null))
    }

    @Test
    fun datesAreShownInBengali() {
        assertEquals("২৫ ডিসেম্বর ২০২৬", Formats.bnDate(LocalDate.of(2026, 12, 25)))
        assertEquals("১ জানুয়ারি ২০২৭", Formats.bnDate("2027-01-01"))
        assertEquals("not-a-date", Formats.bnDate("not-a-date"))
    }

    @Test
    fun minutesAndClockAreInBengali() {
        assertEquals("২২ মিনিট", Formats.minutesBn(1320))
        assertEquals("২০ মিনিট", Formats.minutesBn(1200))
        assertEquals("০২:১৫", Formats.clock(135))
        assertEquals("২০:০০", Formats.clock(1200))
        assertEquals("০০:০০", Formats.clock(-5))
    }

    @Test
    fun fileSizesUseReadableUnits() {
        assertEquals("৫১২ B", Formats.size(512))
        assertEquals("১০ KB", Formats.size(10_240))
        assertEquals("১৫.০ MB", Formats.size(15L * 1024 * 1024))
        assertEquals("১.৫০ GB", Formats.size(1536L * 1024 * 1024))
    }
}
