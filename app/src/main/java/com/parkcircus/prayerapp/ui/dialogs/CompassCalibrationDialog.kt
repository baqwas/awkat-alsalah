package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.PrayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompassCalibrationDialog(
    viewModel: PrayerViewModel,
    onDismiss: () -> Unit
) {
    val rawX by viewModel.rawMagX.collectAsState()
    val rawY by viewModel.rawMagY.collectAsState()
    val rawZ by viewModel.rawMagZ.collectAsState()
    val accuracy by viewModel.magAccuracy.collectAsState()

    DisposableEffect(Unit) {
        viewModel.startMagnetometerCalibration()
        onDispose {
            viewModel.stopMagnetometerCalibration()
        }
    }

    val accuracyLabel = when (accuracy) {
        3 -> "High Precision (Calibrated)"
        2 -> "Medium Precision"
        1 -> "Low Precision (Wave device in Figure 8)"
        else -> "Uncalibrated / Searching sensor..."
    }

    val accuracyColor = when (accuracy) {
        3 -> Color(0xFF10B981)
        2 -> Color(0xFFFBBF24)
        else -> Color(0xFFEF4444)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Explore,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Magnetometer & Qibla Sensor",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Wave your device in a Figure-8 motion in the air to calibrate the magnetic compass.",
                    fontSize = 12.sp,
                    color = Color.LightGray
                )

                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Sensor Accuracy:", fontSize = 11.sp, color = Color.Gray)
                            Text(accuracyLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accuracyColor)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Magnetic X:", fontSize = 11.sp, color = Color.Gray)
                            Text(String.format(java.util.Locale.US, "%.2f µT", rawX), fontSize = 11.sp, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Magnetic Y:", fontSize = 11.sp, color = Color.Gray)
                            Text(String.format(java.util.Locale.US, "%.2f µT", rawY), fontSize = 11.sp, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Magnetic Z:", fontSize = 11.sp, color = Color.Gray)
                            Text(String.format(java.util.Locale.US, "%.2f µT", rawZ), fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}