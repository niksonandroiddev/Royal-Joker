package com.lilyxgame.c.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Light, settings-gated haptic feedback. */
class HapticsManager(context: Context) {

    @Volatile
    var enabled: Boolean = true

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    /** Tiny tick while extending a chain. */
    fun tick() = vibrate(8, 60)

    /** Chain released / obstacle broken. */
    fun light() = vibrate(18, 120)

    /** Special piece detonated. */
    fun medium() = vibrate(32, 180)

    /** Combos, Showtime, victory. */
    fun heavy() = vibrate(60, 255)

    private fun vibrate(millis: Long, amplitude: Int) {
        if (!enabled) return
        val v = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(millis, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(millis)
            }
        }
    }
}
