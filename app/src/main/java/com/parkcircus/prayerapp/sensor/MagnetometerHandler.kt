package com.parkcircus.prayerapp.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MagnetometerHandler(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _rawMagX = MutableStateFlow(0f)
    val rawMagX: StateFlow<Float> = _rawMagX.asStateFlow()

    private val _rawMagY = MutableStateFlow(0f)
    val rawMagY: StateFlow<Float> = _rawMagY.asStateFlow()

    private val _rawMagZ = MutableStateFlow(0f)
    val rawMagZ: StateFlow<Float> = _rawMagZ.asStateFlow()

    private val _magAccuracy = MutableStateFlow(SensorManager.SENSOR_STATUS_UNRELIABLE)
    val magAccuracy: StateFlow<Int> = _magAccuracy.asStateFlow()

    private val _isCalibrating = MutableStateFlow(false)
    val isCalibrating: StateFlow<Boolean> = _isCalibrating.asStateFlow()

    fun start() {
        _isCalibrating.value = true
        magnetometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun stop() {
        _isCalibrating.value = false
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
            _rawMagX.value = event.values[0]
            _rawMagY.value = event.values[1]
            _rawMagZ.value = event.values[2]
            _magAccuracy.value = event.accuracy
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) _magAccuracy.value = accuracy
    }
}