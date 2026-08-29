package com.parkcircus.prayerapp.ui.dialogs

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.sqrt

@Composable
fun CompassCalibrationDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current

    var rawX by remember { mutableFloatStateOf(0f) }
    var rawY by remember { mutableFloatStateOf(0f) }
    var rawZ by remember { mutableFloatStateOf(0f) }
    var accuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_LOW) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null && event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    rawX = event.values[0]
                    rawY = event.values[1]
                    rawZ = event.values[2]
                    accuracy = event.accuracy
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, newAccuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    accuracy = newAccuracy
                }
            }
        }

        sensorManager?.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_FASTEST)
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val totalField = sqrt((rawX * rawX + rawY * rawY + rawZ * rawZ).toDouble()).toFloat()

    val accuracyLabel = when (accuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "HIGH (Optimal)"
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "MEDIUM (Acceptable)"
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "LOW (Needs 8-motion)"
        else -> "UNRELIABLE"
    }

    val accuracyColor = when (accuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> Color(0xFF34D399)
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> Color(0xFFFBBF24)
        else -> Color(0xFFEF4444)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🧲", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Magnetometer Calibration",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Calibration Instruction Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF040814))
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("♾️", fontSize = 28.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Wave device smoothly in a Figure-8 motion in the air to recalibrate magnetic field sensors.",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            lineHeight = 15.sp
                        )
                    }
                }

                // Sensor Status Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sensor Accuracy:", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accuracyColor.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accuracyColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = accuracyColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                accuracyLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accuracyColor
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0x1FFFFFFF))

                // Raw Diagnostics Table
                Text("REAL-TIME DIAGNOSTICS (μT)", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.Gray)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Mag X", fontSize = 9.sp, color = Color.Gray)
                        Text(String.format(Locale.US, "%.1f", rawX), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Mag Y", fontSize = 9.sp, color = Color.Gray)
                        Text(String.format(Locale.US, "%.1f", rawY), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Mag Z", fontSize = 9.sp, color = Color.Gray)
                        Text(String.format(Locale.US, "%.1f", rawZ), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Field", fontSize = 9.sp, color = Color.Gray)
                        Text(String.format(Locale.US, "%.1f", totalField), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("DONE", color = Color(0xFF020617), fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        }
    )
}
