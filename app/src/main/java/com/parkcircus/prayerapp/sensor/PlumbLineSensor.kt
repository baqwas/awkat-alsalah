package com.parkcircus.prayerapp.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.sqrt

data class PlumbReading(val pitch: Float, val roll: Float)

/**
 * Gravity-only orientation for the Rasad guide. It deliberately does not
 * register a magnetometer or rotation-vector sensor.
 */
class PlumbLineSensor(context: Context) : SensorEventListener {
    private val manager = context.applicationContext
        .getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val _reading = MutableStateFlow(PlumbReading(0f, 0f))
    val reading: StateFlow<PlumbReading> = _reading.asStateFlow()

    fun start() {
        accelerometer?.let { manager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    fun stop() {
        manager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER || event.values.size < 3) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        _reading.value = PlumbReading(
            pitch = Math.toDegrees(atan2(-x.toDouble(), sqrt(y * y + z * z).toDouble())).toFloat(),
            roll = Math.toDegrees(atan2(y.toDouble(), z.toDouble())).toFloat()
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
