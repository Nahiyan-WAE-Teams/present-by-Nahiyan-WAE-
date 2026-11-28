package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playUiTick(enabled: Boolean) {
        if (!enabled) return
        playTone(freqHz = 740.0, durationMs = 36, gain = 0.09f)
    }

    fun playSignalPing(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playToneSync(freqHz = 587.33, durationMs = 70, gain = 0.11f)
            playToneSync(freqHz = 880.0, durationMs = 110, gain = 0.10f)
        }
    }

    fun playSuccessChime(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playToneSync(freqHz = 523.25, durationMs = 75, gain = 0.10f)
            playToneSync(freqHz = 659.25, durationMs = 75, gain = 0.10f)
            playToneSync(freqHz = 783.99, durationMs = 130, gain = 0.11f)
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, gain: Float) {
        scope.launch {
            playToneSync(freqHz, durationMs, gain)
        }
    }

    private fun playToneSync(freqHz: Double, durationMs: Int, gain: Float) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(64)
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-4.2 * (i.toDouble() / count))
                val wave = sin(2.0 * PI * freqHz * t) * env * gain
                samples[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, samples.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Gracefully ignore audio unavailability on headless/test devices
        }
    }
}
