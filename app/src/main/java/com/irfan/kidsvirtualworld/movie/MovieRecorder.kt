package com.irfan.kidsvirtualworld.movie

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import com.irfan.kidsvirtualworld.engine.MusicSynth
import com.irfan.kidsvirtualworld.engine.ScenePainter
import com.irfan.kidsvirtualworld.story.StoryStep
import com.irfan.kidsvirtualworld.voice.TtsManager
import com.irfan.kidsvirtualworld.voice.WavReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteOrder

/**
 * Renders one whole step into a 9:16 vertical MP4 (720 x 1280) completely off-screen:
 * the scene painter draws every frame, Android TTS supplies the English voices (WAV),
 * procedural music and sound effects are mixed in, and MediaCodec + MediaMuxer encode
 * H.264 + AAC. The frame rate is low (8 fps) and bitrates are small to fit a 2 GB phone.
 */
class MovieRecorder(private val context: Context, private val tts: TtsManager) {

    data class Result(val ok: Boolean, val bytes: Long, val message: String)

    companion object {
        const val WIDTH = 720
        const val HEIGHT = 1280
        const val FPS = 8
        const val SAMPLE_RATE = 22050
        const val VIDEO_BITRATE = 140_000
        const val AUDIO_BITRATE = 32_000
        const val VOICE_DELAY_SEC = 1.2
        const val MUSIC_GAIN = 0.24f
        const val SFX_GAIN = 0.5f
        const val THUMB_WIDTH = 360
        const val THUMB_HEIGHT = 640
    }

    suspend fun record(
        step: StoryStep,
        outFile: File,
        thumbFile: File?,
        speedScale: Float,
        voiceOn: Boolean,
        onProgress: (Float) -> Unit
    ): Result = withContext(Dispatchers.Default) {
        val tmpFile = File(outFile.parentFile, outFile.name + ".part")
        val wavDir = File(context.cacheDir, "tts_wav").apply { mkdirs() }
        var videoCodec: MediaCodec? = null
        var audioCodec: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var bitmap: Bitmap? = null
        var success = false

        try {
            if (step.scenes.isEmpty()) return@withContext Result(false, 0, "দৃশ্য নেই")
            outFile.parentFile?.mkdirs()
            if (tmpFile.exists()) tmpFile.delete()
            onProgress(0.0f)

            // 1) English voice lines: one short WAV per scene from the phone's own TTS.
            val voiceClips = arrayOfNulls<FloatArray>(step.scenes.size)
            if (voiceOn && tts.isUsable()) {
                for ((i, scene) in step.scenes.withIndex()) {
                    if (!isActive) return@withContext Result(false, 0, "বাতিল হয়েছে")
                    val wav = File(wavDir, "step_${step.dayNumber}_scene_$i.wav")
                    if (tts.synthesizeToWav(scene.line, scene.speaker, scene.emotion, speedScale, wav)) {
                        val pcm = WavReader.readResampled(wav, SAMPLE_RATE)
                        if (pcm.isNotEmpty()) voiceClips[i] = pcm
                    }
                    wav.delete()
                    onProgress(0.08f * (i + 1) / step.scenes.size)
                }
            }

            // 2) Encoders and muxer.
            val opened = openVideoEncoder()
            val vCodec = opened.first
            val colorFormat = opened.second
            videoCodec = vCodec

            val audioFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
            }
            val aCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            aCodec.configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            aCodec.start()
            audioCodec = aCodec

            val mux = MediaMuxer(tmpFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = mux

            var muxerStarted = false
            var videoTrack = -1
            var audioTrack = -1
            var videoFormatAdded = false
            var audioFormatAdded = false
            var videoEos = false
            var audioEos = false
            val info = MediaCodec.BufferInfo()

            fun startMuxerIfReady() {
                if (!muxerStarted && videoFormatAdded && audioFormatAdded) {
                    mux.start()
                    muxerStarted = true
                }
            }

            fun drain(codec: MediaCodec, isVideo: Boolean, timeoutUs: Long) {
                while (true) {
                    val outIndex = codec.dequeueOutputBuffer(info, timeoutUs)
                    if (outIndex == MediaCodec.INFO_TRY_AGAIN_LATER) return
                    if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (isVideo) {
                            if (!videoFormatAdded) {
                                videoTrack = mux.addTrack(codec.outputFormat)
                                videoFormatAdded = true
                            }
                        } else {
                            if (!audioFormatAdded) {
                                audioTrack = mux.addTrack(codec.outputFormat)
                                audioFormatAdded = true
                            }
                        }
                        startMuxerIfReady()
                        continue
                    }
                    if (outIndex < 0) return
                    val buf = codec.getOutputBuffer(outIndex)
                    var size = info.size
                    if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) size = 0
                    if (buf != null && size > 0 && muxerStarted) {
                        buf.position(info.offset)
                        buf.limit(info.offset + size)
                        info.size = size
                        mux.writeSampleData(if (isVideo) videoTrack else audioTrack, buf, info)
                    }
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        if (isVideo) videoEos = true else audioEos = true
                    }
                    codec.releaseOutputBuffer(outIndex, false)
                    if ((isVideo && videoEos) || (!isVideo && audioEos)) return
                }
            }

            val yuv = ByteArray(WIDTH * HEIGHT * 3 / 2)
            val nv12 = ByteArray(WIDTH * HEIGHT * 3 / 2)
            val pixels = IntArray(WIDTH * HEIGHT)
            val pcm = ShortArray(4096)
            val audioChunkPcm = ShortArray(1024)

            fun queueVideoFrame(ptsUs: Long) {
                var inIndex = -1
                while (inIndex < 0) {
                    inIndex = vCodec.dequeueInputBuffer(20_000)
                    if (inIndex < 0) drain(vCodec, true, 0)
                }
                writeVideoInput(vCodec, inIndex, colorFormat, yuv, nv12)
                vCodec.queueInputBuffer(inIndex, 0, yuv.size, ptsUs, 0)
                drain(vCodec, true, 0)
            }

            fun queueAudio(samples: ShortArray, count: Int, startSampleIndex: Long) {
                var offset = 0
                while (offset < count) {
                    val chunk = Math.min(1024, count - offset)
                    val ptsUs = (startSampleIndex + offset) * 1_000_000L / SAMPLE_RATE
                    var inIndex = -1
                    while (inIndex < 0) {
                        inIndex = aCodec.dequeueInputBuffer(20_000)
                        if (inIndex < 0) drain(aCodec, false, 0)
                    }
                    val ib = aCodec.getInputBuffer(inIndex)!!
                    ib.clear()
                    val maxShorts = ib.capacity() / 2
                    val writeCount = Math.min(chunk, maxShorts)
                    System.arraycopy(samples, offset, audioChunkPcm, 0, writeCount)
                    ib.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(audioChunkPcm, 0, writeCount)
                    aCodec.queueInputBuffer(inIndex, 0, writeCount * 2, ptsUs, 0)
                    offset += writeCount
                }
                drain(aCodec, false, 0)
            }

            // 3) Frame plan.
            val n = step.scenes.size
            val framesPerScene = IntArray(n) { Math.max(1, step.scenes[it].durationSec) * FPS }
            val sceneStartFrame = IntArray(n)
            val sceneStartSample = LongArray(n)
            run {
                var fAcc = 0
                var sAcc = 0L
                for (i in 0 until n) {
                    sceneStartFrame[i] = fAcc
                    sceneStartSample[i] = sAcc
                    fAcc += framesPerScene[i]
                    sAcc += framesPerScene[i].toLong() * SAMPLE_RATE / FPS
                }
            }
            val totalFrames = sceneStartFrame[n - 1] + framesPerScene[n - 1]

            // 4) Render + encode every frame, one second of audio per 8 frames.
            val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
            bitmap = bmp
            val canvas = Canvas(bmp)
            var sceneIdx = 0
            var lastProgressStep = -1
            for (f in 0 until totalFrames) {
                if (!isActive) return@withContext Result(false, 0, "বাতিল হয়েছে")
                while (sceneIdx < n - 1 && f >= sceneStartFrame[sceneIdx + 1]) sceneIdx++
                val scene = step.scenes[sceneIdx]
                val localFrame = f - sceneStartFrame[sceneIdx]
                val sceneT = localFrame / FPS.toFloat()

                ScenePainter.draw(canvas, step, sceneIdx, sceneT, WIDTH, HEIGHT)
                bmp.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT)
                YuvConverter.argbToI420(pixels, WIDTH, HEIGHT, yuv)
                queueVideoFrame(f * 1_000_000L / FPS)

                val s0 = f.toLong() * SAMPLE_RATE / FPS
                val s1 = (f + 1).toLong() * SAMPLE_RATE / FPS
                val count = (s1 - s0).toInt()
                val clip = voiceClips[sceneIdx]
                val mood = MusicSynth.moodFor(scene.emotion)
                val sceneStartT = sceneStartSample[sceneIdx].toDouble() / SAMPLE_RATE
                for (i in 0 until count) {
                    val absSample = s0 + i
                    val tAbs = absSample.toDouble() / SAMPLE_RATE
                    val tLocal = tAbs - sceneStartT
                    val vi = if (clip != null) ((tLocal - VOICE_DELAY_SEC) * SAMPLE_RATE).toInt() else -1
                    val inVoice = clip != null && vi >= 0 && vi < clip.size
                    var mix = if (inVoice) clip!![vi] * 0.95f else 0f
                    val duck = if (inVoice) 0.35 else 1.0
                    mix += (MusicSynth.musicSample(tAbs, mood) * duck * MUSIC_GAIN).toFloat()
                    if (tLocal < 1.4) mix += (MusicSynth.chimeSample(tLocal) * SFX_GAIN).toFloat()
                    val popT = tLocal - (VOICE_DELAY_SEC - 0.14)
                    if (clip != null && popT in 0.0..0.14) mix += (MusicSynth.popSample(popT) * SFX_GAIN).toFloat()
                    pcm[i] = (mix.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
                }
                queueAudio(pcm, count, s0)

                val progress = 0.08f + 0.90f * (f + 1) / totalFrames
                val stepInt = (progress * 100).toInt()
                if (stepInt != lastProgressStep) {
                    lastProgressStep = stepInt
                    onProgress(progress)
                }
            }

            // 5) End of stream for both encoders.
            run {
                val videoEndPts = totalFrames * 1_000_000L / FPS
                var idx = -1
                while (idx < 0) {
                    idx = vCodec.dequeueInputBuffer(50_000)
                    if (idx < 0) drain(vCodec, true, 0)
                }
                vCodec.queueInputBuffer(idx, 0, 0, videoEndPts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                while (!videoEos) drain(vCodec, true, 50_000)

                val audioEndPts = totalFrames.toLong() * SAMPLE_RATE / FPS * 1_000_000L / SAMPLE_RATE
                idx = -1
                while (idx < 0) {
                    idx = aCodec.dequeueInputBuffer(50_000)
                    if (idx < 0) drain(aCodec, false, 0)
                }
                aCodec.queueInputBuffer(idx, 0, 0, audioEndPts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                while (!audioEos) drain(aCodec, false, 50_000)
            }

            // 6) Close everything cleanly.
            runCatching { vCodec.stop() }
            runCatching { vCodec.release() }
            videoCodec = null
            runCatching { aCodec.stop() }
            runCatching { aCodec.release() }
            audioCodec = null
            if (muxerStarted) runCatching { mux.stop() }
            runCatching { mux.release() }
            muxer = null

            bmp.recycle()
            bitmap = null

            if (tmpFile.length() < 1024) return@withContext Result(false, 0, "ভিডিও তৈরি হয়নি")

            if (outFile.exists()) outFile.delete()
            if (!tmpFile.renameTo(outFile)) {
                tmpFile.copyTo(outFile, overwrite = true)
                tmpFile.delete()
            }

            // 7) Thumbnail for the "সব ভিডিও" card.
            if (thumbFile != null) {
                runCatching { writeThumbnail(step, thumbFile) }
            }
            success = true
            onProgress(1.0f)
            Result(true, outFile.length(), "")
        } catch (e: Exception) {
            Result(false, 0, e.message ?: e.javaClass.simpleName)
        } finally {
            runCatching { videoCodec?.stop() }
            runCatching { videoCodec?.release() }
            runCatching { audioCodec?.stop() }
            runCatching { audioCodec?.release() }
            runCatching { if (muxer != null) muxer!!.release() }
            runCatching { bitmap?.recycle() }
            if (!success) runCatching { if (tmpFile.exists()) tmpFile.delete() }
        }
    }

    private fun openVideoEncoder(): Pair<MediaCodec, Int> {
        val candidates = intArrayOf(
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible,
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar,
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
        )
        var lastError: Exception? = null
        for (fmt in candidates) {
            var codec: MediaCodec? = null
            try {
                val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, WIDTH, HEIGHT).apply {
                    setInteger(MediaFormat.KEY_COLOR_FORMAT, fmt)
                    setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE)
                    setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
                    setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
                }
                codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
                codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                codec.start()
                return codec to fmt
            } catch (e: Exception) {
                lastError = e
                runCatching { codec?.release() }
            }
        }
        throw lastError ?: IllegalStateException("video encoder unavailable")
    }

    private fun writeVideoInput(codec: MediaCodec, inIndex: Int, colorFormat: Int, yuv: ByteArray, nv12: ByteArray) {
        val ySize = WIDTH * HEIGHT
        val uvW = WIDTH / 2
        val uvH = HEIGHT / 2
        val uvSize = uvW * uvH
        if (colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible) {
            val img = runCatching { codec.getInputImage(inIndex) }.getOrNull()
            if (img != null) {
                val yPlane = img.planes[0]
                val uPlane = img.planes[1]
                val vPlane = img.planes[2]
                val yBuf = yPlane.buffer
                val uBuf = uPlane.buffer
                val vBuf = vPlane.buffer
                for (row in 0 until HEIGHT) {
                    val srcBase = row * WIDTH
                    val dstBase = row * yPlane.rowStride
                    val dstStep = yPlane.pixelStride
                    for (col in 0 until WIDTH) {
                        yBuf.put(dstBase + col * dstStep, yuv[srcBase + col])
                    }
                }
                for (row in 0 until uvH) {
                    val srcBase = row * uvW
                    val uBase = row * uPlane.rowStride
                    val vBase = row * vPlane.rowStride
                    val uStep = uPlane.pixelStride
                    val vStep = vPlane.pixelStride
                    for (col in 0 until uvW) {
                        uBuf.put(uBase + col * uStep, yuv[ySize + srcBase + col])
                        vBuf.put(vBase + col * vStep, yuv[ySize + uvSize + srcBase + col])
                    }
                }
                return
            }
        }
        val buf = codec.getInputBuffer(inIndex) ?: return
        buf.clear()
        if (colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) {
            System.arraycopy(yuv, 0, nv12, 0, ySize)
            for (i in 0 until uvSize) {
                nv12[ySize + 2 * i] = yuv[ySize + i]
                nv12[ySize + 2 * i + 1] = yuv[ySize + uvSize + i]
            }
            buf.put(nv12, 0, Math.min(nv12.size, buf.capacity()))
        } else {
            buf.put(yuv, 0, Math.min(yuv.size, buf.capacity()))
        }
    }

    private fun writeThumbnail(step: StoryStep, thumbFile: File) {
        thumbFile.parentFile?.mkdirs()
        val bmp = Bitmap.createBitmap(THUMB_WIDTH, THUMB_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val sceneIndex = if (step.scenes.size > 1) 1 else 0
        ScenePainter.draw(canvas, step, sceneIndex, 6f, THUMB_WIDTH, THUMB_HEIGHT)
        FileOutputStream(thumbFile).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 82, out)
        }
        bmp.recycle()
    }
}
