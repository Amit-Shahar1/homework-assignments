package com.example.hw1.utilities

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import com.example.hw1.R

class SignalManager private constructor(context: Context) {
    private val context: Context = context.applicationContext

    enum class ToastLength(val length: Int) {
        SHORT(Toast.LENGTH_SHORT),
        LONG(Toast.LENGTH_LONG)
    }

    companion object {
        @Volatile
        private var instance: SignalManager? = null

        fun init(context: Context): SignalManager {
            return instance ?: synchronized(this) {
                instance ?: SignalManager(context).also { instance = it }
            }
        }

        fun getInstance(): SignalManager {
            return instance ?: throw IllegalStateException(
                "SignalManager must be initialized by calling init(context) before use."
            )
        }
    }

    fun toast(text: String, duration: ToastLength) {
        Toast
            .makeText(
                context,
                text,
                duration.length
            )
            .show()
    }

    fun crashSound() {
        val mediaPlayer = MediaPlayer.create(context, R.raw.crash)
        mediaPlayer.setOnCompletionListener { it.release() }
        mediaPlayer.start()
    }

    fun vibrate() {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(
                    Context.VIBRATOR_MANAGER_SERVICE
                ) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(
                    Context.VIBRATOR_SERVICE
                ) as Vibrator
            }

        val oneShotVibrationEffect =
            VibrationEffect
                .createOneShot(
                    Constants.Vibration.DURATION,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )

        vibrator.vibrate(oneShotVibrationEffect)
    }
}
