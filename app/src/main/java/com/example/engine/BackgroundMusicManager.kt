package com.example.engine

import android.content.Context
import android.media.MediaPlayer
import com.example.R

/**
 * Plays the bundled game background soundtrack (R.raw.bgm_signal_zero) with
 * seamless looping, live volume adjustment, and lifecycle-aware pause/resume.
 */
class BackgroundMusicManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    @Volatile private var isEnabled: Boolean = true
    @Volatile private var isAppForeground: Boolean = true
    @Volatile private var targetVolume: Float = 0.55f

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
        syncPlaybackState()
    }

    fun setVolume(volume: Float) {
        targetVolume = volume.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(targetVolume, targetVolume)
        } catch (_: Throwable) {
        }
    }

    fun onForegroundChanged(foreground: Boolean) {
        isAppForeground = foreground
        syncPlaybackState()
    }

    private fun syncPlaybackState() {
        if (isEnabled && isAppForeground) {
            ensureStarted()
        } else {
            pauseIfPlaying()
        }
    }

    private fun ensureStarted() {
        try {
            val existing = mediaPlayer
            if (existing != null) {
                existing.setVolume(targetVolume, targetVolume)
                if (!existing.isPlaying) {
                    existing.start()
                }
                return
            }

            val mp = MediaPlayer.create(context, R.raw.bgm_signal_zero)
            if (mp != null) {
                mp.isLooping = true
                mp.setVolume(targetVolume, targetVolume)
                mp.start()
                mediaPlayer = mp
            }
        } catch (_: Throwable) {
            // Gracefully ignore audio unavailability on headless/test devices
        }
    }

    private fun pauseIfPlaying() {
        try {
            val existing = mediaPlayer
            if (existing != null && existing.isPlaying) {
                existing.pause()
            }
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Throwable) {
        } finally {
            mediaPlayer = null
        }
    }
}
