// Detects sustained phone movement while the app is open; this is not a validated earthquake sensor.
package com.rokkha.app.domain

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.sqrt

class QuakeDetector(
    context: Context,
    private val onSuspectedVibration: () -> Unit
) : SensorEventListener {

    companion object {
        private const val BASELINE_GRAVITY = 9.81f
        private const val DELTA_THRESHOLD = 0.3f
        private const val REQUIRED_DURATION_MS = 1_500L
        private const val MOVING_AVERAGE_SAMPLES = 8
    }

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val recentDeltas = ArrayDeque<Float>()
    private var aboveThresholdSince = 0L
    private var alarmRaised = false
    var isAvailable: Boolean = accelerometer != null
        private set

    /** Starts listening only while the caller's visible screen is active. */
    fun start(): Boolean {
        val sensor = accelerometer ?: return false
        recentDeltas.clear()
        aboveThresholdSince = 0L
        alarmRaised = false
        return sensorManager.registerListener(
            this,
            sensor,
            SensorManager.SENSOR_DELAY_GAME
        )
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        recentDeltas.clear()
        aboveThresholdSince = 0L
        alarmRaised = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER || event.values.size < 3) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val magnitude = sqrt(x * x + y * y + z * z)
        val delta = abs(magnitude - BASELINE_GRAVITY)

        recentDeltas.addLast(delta)
        if (recentDeltas.size > MOVING_AVERAGE_SAMPLES) recentDeltas.removeFirst()
        if (recentDeltas.size < MOVING_AVERAGE_SAMPLES) return

        val averageDelta = recentDeltas.average().toFloat()
        val now = event.timestamp / 1_000_000L

        if (averageDelta > DELTA_THRESHOLD) {
            if (aboveThresholdSince == 0L) aboveThresholdSince = now
            if (!alarmRaised && now - aboveThresholdSince >= REQUIRED_DURATION_MS) {
                alarmRaised = true
                onSuspectedVibration()
            }
        } else {
            aboveThresholdSince = 0L
            alarmRaised = false
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
