package com.parkcircus.prayerapp.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.hardware.display.DisplayManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

data class CompassReading(
    val magneticAzimuth: Float,
    val trueAzimuth: Float,
    val pitch: Float,
    val roll: Float,
    val declination: Float
)

/**
 * Rotation-vector compass with gravity/magnetic fallback and display-aware tilt compensation.
 * GeomagneticField supplies the current WMM declination (including the 2026 model epoch).
 */
class CompassSensor(context: Context) : SensorEventListener {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationVector = manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetic = manager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val displayManager = appContext.getSystemService(DisplayManager::class.java)
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasMagnetic = false
    private val rotation = FloatArray(9)
    private val remappedRotation = FloatArray(9)
    private val orientation = FloatArray(3)
    private var lastLocation = Triple(0.0, 0.0, 0.0)

    private val _reading = MutableStateFlow<CompassReading?>(null)
    val reading: StateFlow<CompassReading?> = _reading.asStateFlow()

    fun setLocation(latitude: Double, longitude: Double, altitudeMeters: Double = 0.0) {
        lastLocation = Triple(latitude, longitude, altitudeMeters)
    }

    fun start() {
        rotationVector?.let { manager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        // Keep gravity/magnetic streams available for devices without a reliable rotation vector.
        accelerometer?.let { manager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        magnetic?.let { manager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    fun stop() = manager?.unregisterListener(this)

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                event.values.copyInto(gravity, endIndex = minOf(3, event.values.size))
                hasGravity = true
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                event.values.copyInto(geomagnetic, endIndex = minOf(3, event.values.size))
                hasMagnetic = true
            }
        }

        if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            SensorManager.getRotationMatrixFromVector(rotation, event.values)
        } else if (!(hasGravity && hasMagnetic) ||
            !SensorManager.getRotationMatrix(rotation, null, gravity, geomagnetic)
        ) {
            return
        }

        val displayRotation = displayManager?.getDisplay(android.view.Display.DEFAULT_DISPLAY)?.rotation
            ?: Surface.ROTATION_0
        val (axisX, axisY) = when (displayRotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }
        SensorManager.remapCoordinateSystem(rotation, axisX, axisY, remappedRotation)
        SensorManager.getOrientation(remappedRotation, orientation)

        val (lat, lng, altitude) = lastLocation
        val field = android.hardware.GeomagneticField(
            lat.toFloat(), lng.toFloat(), altitude.toFloat(), System.currentTimeMillis()
        )
        val magneticAzimuth = Math.toDegrees(orientation[0].toDouble()).toFloat().normalizeDegrees()
        _reading.value = CompassReading(
            magneticAzimuth = magneticAzimuth,
            trueAzimuth = (magneticAzimuth + field.declination).normalizeDegrees(),
            pitch = Math.toDegrees(orientation[1].toDouble()).toFloat(),
            roll = Math.toDegrees(orientation[2].toDouble()).toFloat(),
            declination = field.declination
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun Float.normalizeDegrees(): Float {
        val normalized = (this % 360f + 360f) % 360f
        return (normalized * 10f).roundToInt() / 10f
    }
}
