package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun CompassCalibrationDialog(
    rawX: Float,
    rawY: Float,
    rawZ: Float,
    accuracy: Int,
    onDismiss: () -> Unit
) {
    val totalMag = Math.sqrt((rawX * rawX + rawY * rawY + rawZ * rawZ).toDouble()).toFloat()
    val accuracyText = when (accuracy) {
        3 -> "HIGH (Calibrated)"
        2 -> "MEDIUM (Fair)"
        1 -> "LOW (Needs Motion)"
        else -> "UNRELIABLE (Figure-8 Required)"
    }
    val accuracyColor = when (accuracy) {
        3 -> Color(0xFF34D399)
        2 -> Color(0xFFFBBF24)
        else -> Color(0xFFEF4444)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Compass & Magnetometer", fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "To calibrate your device's magnetic sensor for accurate Qibla orientation, slowly wave your phone in a figure-eight (∞) motion in 3D space.",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    lineHeight = 16.sp
                )

                // Accuracy badge
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sensor Accuracy", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(accuracyText, fontSize = 11.sp, color = accuracyColor, fontWeight = FontWeight.Black)
                        }

                        HorizontalDivider(color = Color(0x1FFFFFFF), thickness = 1.dp)

                        // 3-Axis Raw Field Vectors
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("X-Axis: ${String.format(Locale.US, "%.1f", rawX)} µT", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                            Text("Y-Axis: ${String.format(Locale.US, "%.1f", rawY)} µT", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Z-Axis: ${String.format(Locale.US, "%.1f", rawZ)} µT", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                            Text("|B| Total: ${String.format(Locale.US, "%.1f", totalMag)} µT", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    "Typical Earth magnetic field: 25 - 65 µT. Move away from large ferromagnetic metals or electrical transformers if uncalibrated.",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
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
