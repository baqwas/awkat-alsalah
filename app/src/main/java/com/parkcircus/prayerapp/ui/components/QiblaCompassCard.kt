package com.parkcircus.prayerapp.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.core.QiblaCalculator
import java.util.Locale
import kotlin.math.abs

@Composable
fun QiblaCompassCard(
    lat: Double,
    lng: Double,
    onCalibrateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val qiblaInfo = remember(lat, lng) { QiblaCalculator.calculate(lat, lng) }
    
    var azimuth by remember { mutableFloatStateOf(0f) }
    var accuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_LOW) }
    
    // Smooth animation for the needle
    val animatedAzimuth by animateFloatAsState(targetValue = azimuth, label = "azimuth")

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        // Use rotation vector for high precision and stability
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        
        val listener = object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientationValues = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientationValues)
                        
                        val azimuthRad = orientationValues[0]
                        var azimuthDeg = Math.toDegrees(azimuthRad.toDouble()).toFloat()
                        // Normalize to 0-360
                        azimuthDeg = (azimuthDeg + 360) % 360
                        azimuth = azimuthDeg
                        accuracy = event.accuracy
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, newAccuracy: Int) {
                if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    accuracy = newAccuracy
                }
            }
        }

        sensorManager?.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    // Alignment logic for haptics
    val bearingDiff = abs(azimuth - qiblaInfo.bearing.toFloat())
    val isAligned = bearingDiff < 2f || bearingDiff > 358f
    
    LaunchedEffect(isAligned) {
        if (isAligned) {
            triggerCompassHapticFeedback(context)
        }
    }

    val cardBg = Color(0xFF070D18)
    val cardBorder = if (isAligned) Color(0xFF10B981) else Color(0xFF1E293B)
    val emeraldGlow = Color(0xFF10B981)
    val goldAccent = Color(0xFFFBBF24)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "QIBLA PRECISION COMPASS",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        if (isAligned) "🕋 ALIGNED TO KAABA" else "ROTATE DEVICE TO FIND KAABA",
                        color = if (isAligned) emeraldGlow else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                        .clickable { onCalibrateClick() }
                        .padding(6.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Calibrate", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Compass Visualizer
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background dial
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2

                    // Outer ring
                    drawCircle(
                        color = Color(0xFF1E293B),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Degree markers
                    for (i in 0 until 360 step 30) {
                        rotate(i.toFloat()) {
                            drawLine(
                                color = Color(0xFF334155),
                                start = Offset(center.x, center.y - radius + 10.dp.toPx()),
                                end = Offset(center.x, center.y - radius),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }

                // Needle showing current orientation vs Qibla
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2
                    
                    // The whole canvas rotates with the device, but we want to show North and Qibla.
                    // If azimuth is 0, North is Up.
                    // The needle should point to Qibla relative to North.
                    
                    // We draw a North marker (static at 0 relative to device?) 
                    // No, usually a compass shows North relative to device.
                    
                    rotate(-animatedAzimuth) {
                        // North Marker
                        drawCircle(
                            color = Color.Red,
                            radius = 4.dp.toPx(),
                            center = Offset(center.x, center.y - radius + 15.dp.toPx())
                        )
                        
                        // Qibla Indicator
                        rotate(qiblaInfo.bearing.toFloat()) {
                            // Needle point
                            drawPath(
                                path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(center.x, center.y - radius + 5.dp.toPx())
                                    lineTo(center.x - 8.dp.toPx(), center.y - radius + 25.dp.toPx())
                                    lineTo(center.x + 8.dp.toPx(), center.y - radius + 25.dp.toPx())
                                    close()
                                },
                                color = goldAccent
                            )
                            
                            // Line to center
                            drawLine(
                                color = goldAccent.copy(alpha = 0.5f),
                                start = center,
                                end = Offset(center.x, center.y - radius + 20.dp.toPx()),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }
                    
                    // Center pivot
                    drawCircle(
                        color = Color.White,
                        radius = 6.dp.toPx(),
                        center = center
                    )
                }

                // Center Text: Distance
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${qiblaInfo.distanceKm.toInt()}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "KM",
                        color = Color.Gray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Footer Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                MetricItem("DEVICE HEADING", "${azimuth.toInt()}°")
                MetricItem("QIBLA BEARING", "${qiblaInfo.bearing.toInt()}°")
                MetricItem("ACCURACY", when(accuracy) {
                    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "HIGH"
                    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "MED"
                    else -> "LOW"
                })
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFF64748B), fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
    }
}

/**
 * Modern vibration helper that supports API 26+ VibrationEffect without deprecation warnings
 */
fun triggerCompassHapticFeedback(context: Context, durationMs: Long = 50L) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        val vibrator = vibratorManager?.defaultVibrator
        vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.vibrate(durationMs)
    }
}
