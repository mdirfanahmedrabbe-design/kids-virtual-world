package com.irfan.kidsvirtualworld.util

import java.time.LocalDate
import java.util.Locale

/** Bengali text and number helpers for the UI. */
object Formats {

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val monthsBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    /** "12" -> "১২" */
    fun bn(value: Any?): String {
        val s = value?.toString() ?: return ""
        val sb = StringBuilder(s.length)
        for (c in s) sb.append(if (c in '0'..'9') bnDigits[c - '0'] else c)
        return sb.toString()
    }

    /** "2026-12-25" -> "২৫ ডিসেম্বর ২০২৬" */
    fun bnDate(isoDate: String): String {
        return try {
            val d = LocalDate.parse(isoDate)
            bnDate(d)
        } catch (e: Exception) {
            isoDate
        }
    }

    fun bnDate(d: LocalDate): String =
        "${bn(d.dayOfMonth)} ${monthsBn[d.monthValue - 1]} ${bn(d.year)}"

    /** 1365 -> "২২ মিনিট" (rounded to the nearest minute). */
    fun minutesBn(seconds: Int): String {
        val m = Math.max(1, Math.round(seconds / 60f))
        return "${bn(m)} মিনিট"
    }

    /** 135 -> "০২:১৫" */
    fun clock(seconds: Int): String {
        val s = Math.max(0, seconds)
        return bn(String.format(Locale.US, "%02d:%02d", s / 60, s % 60))
    }

    /** 15_204_112 -> "14.5 MB" */
    fun size(bytes: Long): String {
        if (bytes < 1024) return "${bn(bytes)} B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.US, "%.0f KB", kb).let { bn(it) }
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb).let { bn(it) }
        return String.format(Locale.US, "%.2f GB", mb / 1024.0).let { bn(it) }
    }
}
