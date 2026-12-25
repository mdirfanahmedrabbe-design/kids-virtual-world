package com.irfan.kidsvirtualworld.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.irfan.kidsvirtualworld.story.Emotion

/** Quiet generated background music for the live player (no audio files, no network). */
class LiveMusic {

    @Volatile private var running = false
    @Volatile private var mood: MusicSynth.Mood = MusicSynth.moodFor(Emotion.CALM)
    private var thread: Thread? = null

    fun start() {
        if (running) return
        running = true
        thread = Thread({ loop() }, "kvw-live-music").apply {
            isDaemon = true
            start()
        }
    }

    fun setEmotion(emotion: Emotion) {
        mood = MusicSynth.moodFor(emotion)
    }

    fun stop() {
        running = false
        thread?.interrupt()
        thread = null
    }

    private fun loop() {
        val sr = 22050
        val minBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minBuf <= 0) return
        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sr)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(Math.max(minBuf, 4096) * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            return
        }
        try {
            track.play()
            val chunk = 1024
            val samples = ShortArray(chunk)
            var startSample = 0L
            while (running) {
                val m = mood
                val base = startSample.toDouble() / sr
                for (i in 0 until chunk) {
                    val t = base + i.toDouble() / sr
                    val v = MusicSynth.musicSample(t, m) * 0.14
                    samples[i] = (v.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
                }
                track.write(samples, 0, chunk)
                startSample += chunk
            }
        } catch (e: Exception) {
            // Interrupted on stop.
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
