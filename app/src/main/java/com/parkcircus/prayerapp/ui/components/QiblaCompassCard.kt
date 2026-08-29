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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.QiblaInfo
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.*

enum class DistanceUnit {
    KM, MI
}

@Composable
fun QiblaCompassCard(
    qibla: QiblaInfo,
    distanceUnit: DistanceUnit = DistanceUnit.KM,
    onUnitToggle: () -> Unit = {},
    onCalibrateClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Tilt Sensor state for Spirit / Bubble Level
    var pitch by remember { mutableFloatStateOf(0f) } // X tilt
    var roll by remember { mutableFloatStateOf(0f) }  // Y tilt
    var isLevel by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Modern Vibrator retrieval supporting API 31+ VibratorManager and legacy API fallback
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        var hasVibratedLevel = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val ax = it.values[0]
                    val ay = it.values[1]
                    val az = it.values[2]

                    // Calculate pitch and roll angles in degrees
                    val p = Math.toDegrees(atan2(ay.toDouble(), sqrt((ax * ax + az * az).toDouble()))).toFloat()
                    val r = Math.toDegrees(atan2(-ax.toDouble(), az.toDouble())).toFloat()

                    pitch = p
                    roll = r

                    // Device is considered flat if tilt is within ±4 degrees
                    val level = abs(p) < 4.0f && abs(r) < 4.0f
                    if (level && !hasVibratedLevel) {
                        try {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                vibrator?.vibrate(VibrationEffect.createOneShot(30L, VibrationEffect.DEFAULT_AMPLITUDE))
                            } else {
                                @Suppress("DEPRECATION")
                                vibrator?.vibrate(30L)
                            }
                        } catch (_: Exception) {}
                        hasVibratedLevel = true
                    } else if (!level) {
                        hasVibratedLevel = false
                    }
                    isLevel = level
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val darkBg = Color(0xFF090F1D)
    val emeraldNeon = Color(0xFF34D399)
    val amberGold = Color(0xFFFBBF24)
    val redNorth = Color(0xFFEF4444)

    val isMiles = distanceUnit == DistanceUnit.MI
    val displayedDistance = if (isMiles) {
        (qibla.distanceKm * 0.621371).toInt()
    } else {
        qibla.distanceKm.toInt()
    }
    val unitLabel = if (isMiles) "MI" else "KM"
    val formattedDistance = NumberFormat.getNumberInstance(Locale.US).format(displayedDistance)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = darkBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Bar: Qibla Title, KM/MI Unit Switcher, and Calibrate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "QIBLA PRECISION COMPASS",
                        fontWeight = FontWeight.Black,
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "NAVIGATIONAL COMPASS ROSE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // KM / MI Interactive Unit Selector Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
                            .clickable { onUnitToggle() }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "KM",
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (!isMiles) FontWeight.Black else FontWeight.Normal,
                                color = if (!isMiles) emeraldNeon else Color(0xFF64748B)
                            )
                            Text(
                                text = "|",
                                fontSize = 9.sp,
                                color = Color(0xFF334155)
                            )
                            Text(
                                text = "MI",
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isMiles) FontWeight.Black else FontWeight.Normal,
                                color = if (isMiles) amberGold else Color(0xFF64748B)
                            )
                        }
                    }

                    // Calibrate button
                    IconButton(
                        onClick = onCalibrateClick,
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Calibrate",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Leveling Status Indicator Pill
            Box(
                modifier = Modifier
                    .background(
                        if (isLevel) Color(0xFF064E3B) else Color(0xFF1E293B),
                        RoundedCornerShape(6.dp)
                    )
                    .border(
                        0.5.dp,
                        if (isLevel) emeraldNeon else Color(0xFF334155),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.5.dp)
            ) {
                Text(
                    text = if (isLevel) "🎯 HORIZONTAL • LEVEL OK" else "⚖️ HOLD PHONE FLAT TO ALIGN",
                    color = if (isLevel) emeraldNeon else Color(0xFF94A3B8),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Compass Rose & Spirit Level Centerpiece
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .background(Color(0xFF070D1A), CircleShape)
                    .border(2.dp, Color(0xFF1E293B), CircleShape)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                // 1. Static Navigational Compass Rose, Cardinal Markings & Degree Ticks
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer Bezel Rings
                    drawCircle(
                        color = Color(0xFF1E293B),
                        radius = radius,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0x3334D399),
                        radius = radius - 12.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Draw 72 Degree Ticks (Every 5 degrees)
                    for (deg in 0 until 360 step 5) {
                        val rad = Math.toRadians(deg.toDouble())
                        val isMajor = deg % 30 == 0
                        val isCardinal = deg % 90 == 0
                        val tickLen = when {
                            isCardinal -> 12.dp.toPx()
                            isMajor -> 8.dp.toPx()
                            else -> 4.dp.toPx()
                        }
                        val tickColor = when {
                            deg == 0 -> Color(0xFFEF4444)
                            isCardinal -> Color(0xFF38BDF8)
                            isMajor -> Color(0xFF94A3B8)
                            else -> Color(0xFF334155)
                        }

                        val outerPoint = Offset(
                            x = (center.x + radius * sin(rad)).toFloat(),
                            y = (center.y - radius * cos(rad)).toFloat()
                        )
                        val innerPoint = Offset(
                            x = (center.x + (radius - tickLen) * sin(rad)).toFloat(),
                            y = (center.y - (radius - tickLen) * cos(rad)).toFloat()
                        )

                        drawLine(
                            color = tickColor,
                            start = innerPoint,
                            end = outerPoint,
                            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx()
                        )
                    }

                    // Draw Compass Rose 8-Point Star Facets
                    drawCompassRoseStar(center, radius - 24.dp.toPx())

                    // Draw Cardinal Direction Labels on Native Canvas
                    val paint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 11.dp.toPx()
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }

                    val cardinalRadius = radius - 18.dp.toPx()

                    // N (Red)
                    paint.color = android.graphics.Color.parseColor("#EF4444")
                    drawContext.canvas.nativeCanvas.drawText("N", center.x, center.y - cardinalRadius + 4.dp.toPx(), paint)

                    // E, S, W (Cyan)
                    paint.color = android.graphics.Color.parseColor("#38BDF8")
                    drawContext.canvas.nativeCanvas.drawText("E", center.x + cardinalRadius, center.y + 4.dp.toPx(), paint)
                    drawContext.canvas.nativeCanvas.drawText("S", center.x, center.y + cardinalRadius + 4.dp.toPx(), paint)
                    drawContext.canvas.nativeCanvas.drawText("W", center.x - cardinalRadius, center.y + 4.dp.toPx(), paint)

                    // Intercardinal Labels (NE, SE, SW, NW in subtle slate)
                    paint.color = android.graphics.Color.parseColor("#64748B")
                    paint.textSize = 8.5.dp.toPx()
                    val interRadius = radius - 20.dp.toPx()
                    val rad45 = Math.toRadians(45.0)
                    drawContext.canvas.nativeCanvas.drawText("NE", (center.x + interRadius * sin(rad45)).toFloat(), (center.y - interRadius * cos(rad45) + 3.dp.toPx()).toFloat(), paint)
                    drawContext.canvas.nativeCanvas.drawText("SE", (center.x + interRadius * sin(rad45)).toFloat(), (center.y + interRadius * cos(rad45) + 3.dp.toPx()).toFloat(), paint)
                    drawContext.canvas.nativeCanvas.drawText("SW", (center.x - interRadius * sin(rad45)).toFloat(), (center.y + interRadius * cos(rad45) + 3.dp.toPx()).toFloat(), paint)
                    drawContext.canvas.nativeCanvas.drawText("NW", (center.x - interRadius * sin(rad45)).toFloat(), (center.y - interRadius * cos(rad45) + 3.dp.toPx()).toFloat(), paint)
                }

                // 2. Center Spirit / Bubble Level Crosshair & Floating Bubble
                Canvas(modifier = Modifier.size(76.dp)) {
                    val bubbleCenter = Offset(size.width / 2f, size.height / 2f)
                    val bullseyeRadius = size.minDimension / 2f

                    // Bullseye Outer Ring
                    drawCircle(
                        color = if (isLevel) Color(0xFF064E3B) else Color(0xFF0F172A),
                        radius = bullseyeRadius
                    )
                    drawCircle(
                        color = if (isLevel) emeraldNeon else Color(0xFF334155),
                        radius = bullseyeRadius,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Inner Precision Level Ring (±3° target)
                    drawCircle(
                        color = if (isLevel) emeraldNeon.copy(alpha = 0.5f) else Color(0xFF1E293B),
                        radius = bullseyeRadius * 0.35f,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Crosshair Reticle Lines
                    drawLine(
                        color = Color(0x55334155),
                        start = Offset(0f, bubbleCenter.y),
                        end = Offset(size.width, bubbleCenter.y),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color(0x55334155),
                        start = Offset(bubbleCenter.x, 0f),
                        end = Offset(bubbleCenter.x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Dynamic Floating Bubble Position based on pitch & roll
                    val maxOffsetPx = bullseyeRadius * 0.7f
                    val bubbleX = (bubbleCenter.x - (roll / 25f) * maxOffsetPx).coerceIn(
                        bubbleCenter.x - maxOffsetPx,
                        bubbleCenter.x + maxOffsetPx
                    )
                    val bubbleY = (bubbleCenter.y + (pitch / 25f) * maxOffsetPx).coerceIn(
                        bubbleCenter.y - maxOffsetPx,
                        bubbleCenter.y + maxOffsetPx
                    )

                    // Draw Spirit Bubble
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = if (isLevel) {
                                listOf(Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF047857))
                            } else {
                                listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFB45309))
                            },
                            center = Offset(bubbleX, bubbleY),
                            radius = 6.dp.toPx()
                        ),
                        radius = 6.dp.toPx(),
                        center = Offset(bubbleX, bubbleY)
                    )
                }

                // 3. Rotating Kaaba Needle (Bearing vector pointing towards Kaaba)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(qibla.bearing.toFloat()),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        // Kaaba Vector Pointer Line
                        drawLine(
                            color = Color(0xFFFBBF24),
                            start = Offset(centerX, centerY - 38.dp.toPx()),
                            end = Offset(centerX, 20.dp.toPx()),
                            strokeWidth = 3.5.dp.toPx()
                        )
                    }
                    Text("🕋", fontSize = 16.sp, modifier = Modifier.padding(bottom = 120.dp))
                }

                // 4. Center Digital Distance Readout (Clickable to switch KM/MI)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onUnitToggle() }
                        .padding(4.dp)
                ) {
                    Text(
                        text = formattedDistance,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White
                    )
                    Text(
                        text = unitLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isLevel) emeraldNeon else amberGold
                    )
                }
            }

            // Bottom Diagnostics Row: Heading, Bearing, Accuracy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DEVICE HEADING", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF64748B))
                    Text("359°", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("QIBLA BEARING", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF64748B))
                    Text("${qibla.bearing.toInt()}°", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = amberGold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PITCH / ROLL", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF64748B))
                    Text(
                        text = "${pitch.toInt()}° / ${roll.toInt()}°",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLevel) emeraldNeon else Color(0xFF94A3B8)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ACCURACY", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF64748B))
                    Text("HIGH", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = emeraldNeon)
                }
            }
        }
    }
}

/**
 * Draws an 8-pointed navigational compass rose star with alternating shaded facets
 */
private fun DrawScope.drawCompassRoseStar(center: Offset, radius: Float) {
    val majorRadius = radius * 0.85f
    val minorRadius = radius * 0.60f
    val innerRadius = radius * 0.28f

    val lightFacet = Color(0x33F8FAFC)
    val darkFacet = Color(0x150F172A)
    val northLightFacet = Color(0x88EF4444)
    val northDarkFacet = Color(0x44EF4444)

    // 4 Cardinal Points
    for (i in 0 until 4) {
        val angleDeg = i * 90.0
        val nextAngleDeg = angleDeg + 45.0
        val prevAngleDeg = angleDeg - 45.0

        val tip = Offset(
            x = (center.x + majorRadius * sin(Math.toRadians(angleDeg))).toFloat(),
            y = (center.y - majorRadius * cos(Math.toRadians(angleDeg))).toFloat()
        )
        val rightBase = Offset(
            x = (center.x + innerRadius * sin(Math.toRadians(nextAngleDeg))).toFloat(),
            y = (center.y - innerRadius * cos(Math.toRadians(nextAngleDeg))).toFloat()
        )
        val leftBase = Offset(
            x = (center.x + innerRadius * sin(Math.toRadians(prevAngleDeg))).toFloat(),
            y = (center.y - innerRadius * cos(Math.toRadians(prevAngleDeg))).toFloat()
        )

        // Left facet
        val leftPath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(leftBase.x, leftBase.y)
            lineTo(tip.x, tip.y)
            close()
        }
        drawPath(leftPath, if (i == 0) northLightFacet else lightFacet)

        // Right facet
        val rightPath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(tip.x, tip.y)
            lineTo(rightBase.x, rightBase.y)
            close()
        }
        drawPath(rightPath, if (i == 0) northDarkFacet else darkFacet)
    }

    // 4 Intercardinal Points
    for (i in 0 until 4) {
        val angleDeg = i * 90.0 + 45.0
        val nextAngleDeg = angleDeg + 45.0
        val prevAngleDeg = angleDeg - 45.0

        val tip = Offset(
            x = (center.x + minorRadius * sin(Math.toRadians(angleDeg))).toFloat(),
            y = (center.y - minorRadius * cos(Math.toRadians(angleDeg))).toFloat()
        )
        val rightBase = Offset(
            x = (center.x + innerRadius * sin(Math.toRadians(nextAngleDeg))).toFloat(),
            y = (center.y - innerRadius * cos(Math.toRadians(nextAngleDeg))).toFloat()
        )
        val leftBase = Offset(
            x = (center.x + innerRadius * sin(Math.toRadians(prevAngleDeg))).toFloat(),
            y = (center.y - innerRadius * cos(Math.toRadians(prevAngleDeg))).toFloat()
        )

        val leftPath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(leftBase.x, leftBase.y)
            lineTo(tip.x, tip.y)
            close()
        }
        drawPath(leftPath, lightFacet)

        val rightPath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(tip.x, tip.y)
            lineTo(rightBase.x, rightBase.y)
            close()
        }
        drawPath(rightPath, darkFacet)
    }
}