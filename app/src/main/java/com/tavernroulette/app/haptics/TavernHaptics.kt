package com.tavernroulette.app.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class TavernHaptics(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile
    var isEnabled: Boolean = true

    fun tick() {
        vibrateOneShot(12L, 95)
    }

    fun heartbeat(progress: Float) {
        val amp = (70 + (progress * 185)).toInt().coerceIn(60, 255)
        vibrateOneShot(26L, amp)
    }

    fun emptyClick() {
        val timings = longArrayOf(0, 18, 45, 14)
        val amps = intArrayOf(0, 130, 0, 80)
        vibrateWaveform(timings, amps)
    }

    fun shotBlast() {
        val timings = longArrayOf(0, 90, 40, 140)
        val amps = intArrayOf(0, 255, 0, 220)
        vibrateWaveform(timings, amps)
    }

    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        if (!isEnabled || vibrator?.hasVibrator() != true) return
        vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        if (!isEnabled || vibrator?.hasVibrator() != true) return
        vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }
}
