package com.irfan.kidsvirtualworld.voice

import java.io.File

/**
 * Reads the WAV file that Android TextToSpeech writes with synthesizeToFile()
 * and turns it into mono float samples at the movie's sample rate.
 */
object WavReader {

    fun readResampled(file: File, targetRate: Int): FloatArray {
        return try {
            parse(file.readBytes(), targetRate)
        } catch (e: Exception) {
            FloatArray(0)
        }
    }

    fun parse(bytes: ByteArray, targetRate: Int): FloatArray {
        if (bytes.size < 44) return FloatArray(0)
        if (bytes[0] != 'R'.code.toByte() || bytes[1] != 'I'.code.toByte() ||
            bytes[2] != 'F'.code.toByte() || bytes[3] != 'F'.code.toByte()
        ) return FloatArray(0)

        var pos = 12
        var audioFormat = 1
        var channels = 1
        var sampleRate = 16000
        var bitsPerSample = 16
        var dataStart = -1
        var dataLen = 0

        fun u16(o: Int): Int = (bytes[o].toInt() and 0xFF) or ((bytes[o + 1].toInt() and 0xFF) shl 8)
        fun u32(o: Int): Int = (bytes[o].toInt() and 0xFF) or ((bytes[o + 1].toInt() and 0xFF) shl 8) or
            ((bytes[o + 2].toInt() and 0xFF) shl 16) or ((bytes[o + 3].toInt() and 0xFF) shl 24)

        while (pos + 8 <= bytes.size) {
            val id = String(bytes, pos, 4, Charsets.US_ASCII)
            val size = u32(pos + 4)
            val body = pos + 8
            if (id == "fmt " && body + 16 <= bytes.size) {
                audioFormat = u16(body)
                channels = u16(body + 2).coerceAtLeast(1)
                sampleRate = u32(body + 4).coerceAtLeast(1)
                bitsPerSample = u16(body + 14)
            } else if (id == "data") {
                dataStart = body
                dataLen = Math.min(size.toLong(), (bytes.size - body).toLong()).toInt().coerceAtLeast(0)
                break
            }
            if (size < 0) break
            pos = body + size + (size and 1)
        }
        if (dataStart < 0 || dataLen <= 0) return FloatArray(0)
        // 1 = PCM, 0xFFFE = WAVE_FORMAT_EXTENSIBLE (PCM is the common case for TTS output).
        if (audioFormat != 1 && audioFormat != 0xFFFE) return FloatArray(0)
        if (bitsPerSample != 16 && bitsPerSample != 8) return FloatArray(0)

        val bytesPerSample = bitsPerSample / 8
        val frameBytes = bytesPerSample * channels
        if (frameBytes <= 0) return FloatArray(0)
        val frames = dataLen / frameBytes
        if (frames <= 0) return FloatArray(0)

        val mono = FloatArray(frames)
        for (f in 0 until frames) {
            var sum = 0f
            val base = dataStart + f * frameBytes
            for (c in 0 until channels) {
                val o = base + c * bytesPerSample
                val v: Float = if (bitsPerSample == 16) {
                    val lo = bytes[o].toInt() and 0xFF
                    val hi = bytes[o + 1].toInt()
                    ((hi shl 8) or lo).toShort().toFloat() / 32768f
                } else {
                    ((bytes[o].toInt() and 0xFF) - 128) / 128f
                }
                sum += v
            }
            mono[f] = sum / channels
        }

        if (sampleRate == targetRate) return mono

        val outFrames = Math.max(1, (frames.toLong() * targetRate / sampleRate).toInt())
        val out = FloatArray(outFrames)
        val ratio = sampleRate.toDouble() / targetRate
        for (i in 0 until outFrames) {
            val src = i * ratio
            val i0 = src.toInt().coerceIn(0, frames - 1)
            val i1 = (i0 + 1).coerceAtMost(frames - 1)
            val frac = (src - i0).toFloat()
            out[i] = mono[i0] * (1f - frac) + mono[i1] * frac
        }
        return out
    }
}
