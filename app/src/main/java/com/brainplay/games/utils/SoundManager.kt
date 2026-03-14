package com.brainplay.games.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class SoundManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("brainplay_settings", Context.MODE_PRIVATE)
    private var soundPool: SoundPool? = null
    private val sounds = mutableMapOf<String, Int>()

    var isSoundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) { prefs.edit().putBoolean("sound_enabled", value).apply() }

    var isVibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) { prefs.edit().putBoolean("vibration_enabled", value).apply() }

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    fun playClick() {
        if (isSoundEnabled) {
            // Generate a simple click tone programmatically
            vibrate(50)
        }
    }

    fun playSuccess() {
        if (isSoundEnabled) {
            vibrate(100)
        }
    }

    fun playGameOver() {
        if (isSoundEnabled) {
            vibrate(200)
        }
    }

    fun playError() {
        if (isSoundEnabled) {
            vibrate(150)
        }
    }

    fun vibrate(durationMs: Long) {
        if (!isVibrationEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                val vibrator = vibratorManager.defaultVibrator
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Exception) {
            // Vibration not available
        }
    }

    fun release() {
        soundPool?.release()
        soundPool = null
    }
}
