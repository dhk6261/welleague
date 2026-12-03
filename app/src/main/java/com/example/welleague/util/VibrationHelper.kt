package com.example.welleague.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object VibrationHelper {
    private val SUCCESS_PATTERN = longArrayOf(0, 120, 80, 220)
    private const val NO_REPEAT = -1

    fun vibrateSuccess(context: Context) {
        val vibrator = vibratorOf(context) ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(SUCCESS_PATTERN, NO_REPEAT))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(SUCCESS_PATTERN, NO_REPEAT)
        }
    }

    private fun vibratorOf(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
}
