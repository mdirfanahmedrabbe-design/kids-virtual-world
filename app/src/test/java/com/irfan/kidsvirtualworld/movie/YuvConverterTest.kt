package com.irfan.kidsvirtualworld.movie

import org.junit.Assert.assertEquals
import org.junit.Test

class YuvConverterTest {

    private fun u(b: Byte): Int = b.toInt() and 0xFF

    @Test
    fun whiteBecomesStandardLimitedRangeYuv() {
        val w = 4
        val h = 4
        val argb = IntArray(w * h) { 0xFFFFFFFF.toInt() }
        val out = ByteArray(w * h * 3 / 2)
        YuvConverter.argbToI420(argb, w, h, out)
        assertEquals(24, out.size)
        // Y plane
        for (i in 0 until 16) assertEquals(235, u(out[i]))
        // U and V planes
        for (i in 16 until 24) assertEquals(128, u(out[i]))
    }

    @Test
    fun blackBecomesStandardLimitedRangeYuv() {
        val w = 4
        val h = 4
        val argb = IntArray(w * h) { 0xFF000000.toInt() }
        val out = ByteArray(w * h * 3 / 2)
        YuvConverter.argbToI420(argb, w, h, out)
        for (i in 0 until 16) assertEquals(16, u(out[i]))
        for (i in 16 until 24) assertEquals(128, u(out[i]))
    }

    @Test
    fun redHasHighVAndLowU() {
        val w = 2
        val h = 2
        val argb = IntArray(4) { 0xFFFF0000.toInt() }
        val out = ByteArray(w * h * 3 / 2)
        YuvConverter.argbToI420(argb, w, h, out)
        val y = u(out[0])
        val uu = u(out[4])
        val vv = u(out[5])
        // BT.601 limited range: Y = 82, U = 90, V = 240 for pure red (with rounding).
        assertEquals(82, y)
        assertEquals(90, uu)
        assertEquals(240, vv)
    }

    @Test
    fun chromaAveragesTheTwoByTwoBlock() {
        // 2x2 block: two white pixels and two black pixels -> chroma stays neutral, luma differs.
        val w = 2
        val h = 2
        val argb = intArrayOf(0xFFFFFFFF.toInt(), 0xFF000000.toInt(), 0xFF000000.toInt(), 0xFFFFFFFF.toInt())
        val out = ByteArray(w * h * 3 / 2)
        YuvConverter.argbToI420(argb, w, h, out)
        assertEquals(235, u(out[0]))
        assertEquals(16, u(out[1]))
        assertEquals(16, u(out[2]))
        assertEquals(235, u(out[3]))
        assertEquals(128, u(out[4]))
        assertEquals(128, u(out[5]))
    }
}
