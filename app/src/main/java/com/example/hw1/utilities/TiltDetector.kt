package com.example.hw1.utilities

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import com.example.hw1.interfaces.Callback_Tilt

class TiltDetector(context: Context, private val callbackTilt: Callback_Tilt) {

    private val sensorManager = context.getSystemService(SensorManager::class.java)

    private val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastMove: Long = 0L

    private val sensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            tilt(event.values[0])
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
            // not needed
        }
    }

    // x is positive when the phone leans left and negative when it leans right:
    private fun tilt(x: Float) {
        // the sensor reports many times a second - one lane at a time:
        if (SystemClock.elapsedRealtime() - lastMove < Constants.Tilt.DELAY)
            return
        if (x > Constants.Tilt.MIN_TILT) {
            lastMove = SystemClock.elapsedRealtime()
            callbackTilt.tiltLeft()
        } else if (x < -Constants.Tilt.MIN_TILT) {
            lastMove = SystemClock.elapsedRealtime()
            callbackTilt.tiltRight()
        }
    }

    fun start() {
        sensorManager.registerListener(
            sensorEventListener,
            sensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )
    }

    fun stop() {
        sensorManager.unregisterListener(sensorEventListener)
    }
}
