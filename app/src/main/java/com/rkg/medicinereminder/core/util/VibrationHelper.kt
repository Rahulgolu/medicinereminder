package com.rkg.medicinereminder.core.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VibrationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    private var stopVibrationRunnable: Runnable? = null
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    /**
     * Starts continuous repeating vibration for alarm alerts, auto-stopping after [maxDurationMs]
     * (default 30 seconds) to prevent battery drain if left unattended.
     */
    fun startAlarmVibration(maxDurationMs: Long = 30_000L) {
        try {
            stopVibration()
            if (vibrator.hasVibrator()) {
                val pattern = longArrayOf(0, 600, 400, 600, 400)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect = VibrationEffect.createWaveform(pattern, 0) // 0 = repeat from index 0
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, 0)
                }
                // Battery protection: auto-stop after maxDurationMs if unattended
                val runnable = Runnable { stopVibration() }
                stopVibrationRunnable = runnable
                mainHandler.postDelayed(runnable, maxDurationMs)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * One-shot vibration pulse for user feedback (e.g. settings toggle / test button).
     */
    fun vibrateOneShot(durationMs: Long = 400L) {
        try {
            if (vibrator.hasVibrator()) {
                vibrator.cancel()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect = VibrationEffect.createOneShot(
                        durationMs,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Stops any ongoing vibration and clears auto-stop timers.
     */
    fun stopVibration() {
        try {
            stopVibrationRunnable?.let { mainHandler.removeCallbacks(it) }
            stopVibrationRunnable = null
            vibrator.cancel()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
