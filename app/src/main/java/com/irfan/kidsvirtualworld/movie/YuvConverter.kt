package com.irfan.kidsvirtualworld.movie

/** Converts ARGB pixels to planar YUV 4:2:0 (I420), the input format of the video encoder. */
object YuvConverter {

    fun argbToI420(argb: IntArray, width: Int, height: Int, out: ByteArray) {
        val ySize = width * height
        val uvSize = ySize / 4
        var yIdx = 0
        var row = 0
        while (row < height) {
            val rowStart = row * width
            for (col in 0 until width) {
                val c = argb[rowStart + col]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                out[yIdx++] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).toByte()
            }
            row++
        }
        var uIdx = ySize
        var vIdx = ySize + uvSize
        row = 0
        while (row < height) {
            val rowStart = row * width
            val nextRowStart = (row + 1).coerceAtMost(height - 1) * width
            var col = 0
            while (col < width) {
                val c1 = argb[rowStart + col]
                val c2 = argb[nextRowStart + (col + 1).coerceAtMost(width - 1)]
                val r = (((c1 shr 16) and 0xFF) + ((c2 shr 16) and 0xFF)) shr 1
                val g = (((c1 shr 8) and 0xFF) + ((c2 shr 8) and 0xFF)) shr 1
                val b = ((c1 and 0xFF) + (c2 and 0xFF)) shr 1
                out[uIdx++] = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).toByte()
                out[vIdx++] = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).toByte()
                col += 2
            }
            row += 2
        }
    }
}
