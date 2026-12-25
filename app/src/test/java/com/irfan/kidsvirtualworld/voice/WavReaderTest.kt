package com.irfan.kidsvirtualworld.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import kotlin.math.PI
import kotlin.math.sin

class WavReaderTest {

    private fun buildWav(sampleRate: Int, channels: Int, samples: ShortArray, bits: Int = 16): ByteArray {
        val bytesPerSample = bits / 8
        val dataLen = samples.size * bytesPerSample
        val out = ByteArrayOutputStream()
        fun ascii(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun le32(v: Int) {
            out.write(v and 0xFF); out.write((v shr 8) and 0xFF); out.write((v shr 16) and 0xFF); out.write((v shr 24) and 0xFF)
        }
        fun le16(v: Int) {
            out.write(v and 0xFF); out.write((v shr 8) and 0xFF)
        }
        ascii("RIFF"); le32(36 + dataLen); ascii("WAVE")
        ascii("fmt "); le32(16); le16(1); le16(channels); le32(sampleRate); le32(sampleRate * channels * bytesPerSample); le16(channels * bytesPerSample); le16(bits)
        ascii("data"); le32(dataLen)
        for (s in samples) {
            val v = s.toInt()
            out.write(v and 0xFF); out.write((v shr 8) and 0xFF)
        }
        return out.toByteArray()
    }

    private fun sine(freq: Double, sampleRate: Int, frames: Int, amp: Double = 0.5, phaseOffset: Double = 0.0): ShortArray {
        return ShortArray(frames) { i -> (sin(2.0 * PI * freq * i / sampleRate + phaseOffset) * amp * 32767.0).toInt().toShort() }
    }

    @Test
    fun readsMono16BitAtTheSameRate() {
        val sr = 16000
        val pcm = sine(440.0, sr, 1600)
        val out = WavReader.parse(buildWav(sr, 1, pcm), sr)
        assertEquals(1600, out.size)
        for (i in out.indices) {
            assertEquals(pcm[i] / 32768f, out[i], 0.001f)
        }
    }

    @Test
    fun resamplesFromTtsRateToMovieRate() {
        val sr = 16000
        val frames = 1600 // 0.1 s
        val out = WavReader.parse(buildWav(sr, 1, sine(440.0, sr, frames)), 22050)
        assertEquals((frames.toLong() * 22050 / 16000).toInt(), out.size)
        // Still a 440 Hz sine of amplitude 0.5: check peak value and zero crossings.
        val peak = out.maxOf { kotlin.math.abs(it) }
        assertTrue("peak $peak", peak in 0.40f..0.55f)
        var crossings = 0
        for (i in 1 until out.size) if (out[i - 1] <= 0f && out[i] > 0f) crossings++
        assertTrue("crossings $crossings", crossings in 43..45) // 440 Hz * 0.1 s = 44 cycles
    }

    @Test
    fun downsamplesHighRateTtsOutput() {
        val sr = 44100
        val frames = 4410 // 0.1 s
        val out = WavReader.parse(buildWav(sr, 1, sine(300.0, sr, frames)), 22050)
        assertEquals(2205, out.size)
    }

    @Test
    fun averagesStereoChannelsToMono() {
        // Left = +0.5, right = -0.5  => mono = 0
        val sr = 8000
        val frames = 100
        val interleaved = ShortArray(frames * 2) { i -> if (i % 2 == 0) 16384 else -16384 }
        val out = WavReader.parse(buildWav(sr, 2, interleaved), sr)
        assertEquals(frames, out.size)
        for (v in out) assertEquals(0f, v, 0.001f)
    }

    @Test
    fun reads8BitUnsignedPcm() {
        val sr = 8000
        val out = WavReader.parse(buildWav8(sr, byteArrayOf(0x80.toByte(), 0xFF.toByte(), 0x00.toByte(), 0x80.toByte())), sr)
        assertEquals(4, out.size)
        assertEquals(0f, out[0], 0.001f)
        assertEquals(127f / 128f, out[1], 0.01f)
        assertEquals(-1f, out[2], 0.001f)
        assertEquals(0f, out[3], 0.001f)
    }

    private fun buildWav8(sampleRate: Int, data: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        fun ascii(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun le32(v: Int) { out.write(v and 0xFF); out.write((v shr 8) and 0xFF); out.write((v shr 16) and 0xFF); out.write((v shr 24) and 0xFF) }
        fun le16(v: Int) { out.write(v and 0xFF); out.write((v shr 8) and 0xFF) }
        ascii("RIFF"); le32(36 + data.size); ascii("WAVE")
        ascii("fmt "); le32(16); le16(1); le16(1); le32(sampleRate); le32(sampleRate); le16(1); le16(8)
        ascii("data"); le32(data.size); out.write(data)
        return out.toByteArray()
    }

    @Test
    fun rejectsNonWavAndEmptyData() {
        assertEquals(0, WavReader.parse(ByteArray(0), 22050).size)
        assertEquals(0, WavReader.parse("not a wav file at all, just some text padding to be long enough".toByteArray(), 22050).size)
        assertEquals(0, WavReader.parse(buildWav(16000, 1, ShortArray(0)), 22050).size)
    }

    @Test
    fun skipsExtraChunksBeforeData() {
        // WAV with a LIST chunk between fmt and data, like some TTS engines write.
        val sr = 16000
        val samples = sine(440.0, sr, 320)
        val base = buildWav(sr, 1, samples)
        val fmtEnd = 12 + 8 + 16 // end of fmt chunk
        val extra = "LIST".toByteArray(Charsets.US_ASCII) + byteArrayOf(4, 0, 0, 0) + "INFO".toByteArray(Charsets.US_ASCII)
        val patched = base.copyOfRange(0, fmtEnd) + extra + base.copyOfRange(fmtEnd, base.size)
        val out = WavReader.parse(patched, sr)
        assertEquals(320, out.size)
    }
}
