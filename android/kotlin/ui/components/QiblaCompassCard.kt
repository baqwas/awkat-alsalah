package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.parkcircus.prayerapp.data.QiblaInfo

@Composable
fun QiblaCompassCard(
    qibla: QiblaInfo,
    lat: Double,
    lng: Double,
    onCalibrateClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "QIBLA BEARING",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = Color.Gray
                )
                OutlinedButton(
                    onClick = onCalibrateClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF34D399))
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Calibrate", modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Calibrate", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${qibla.bearing}°",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFBBF24)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "to Mecca",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Text(
                "Direct distance: ${qibla.distanceKm.toInt()} km",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(16.dp))

            // Compass visualization needle
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(Color(0xFF0F172A), CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw outer border/ring of compass
                    drawCircle(
                        color = Color(0x3334D399),
                        radius = size.minDimension / 2,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Rotating dial representation pointing to bearing
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(qibla.bearing.toFloat()),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width / 2
                        val centerY = size.height / 2
                        // Compass needle pointing UP towards the bearing direction
                        drawLine(
                            color = Color(0xFFEF4444),
                            start = androidx.compose.ui.geometry.Offset(centerX, centerY),
                            end = androidx.compose.ui.geometry.Offset(centerX, 15.dp.toPx()),
                            strokeWidth = 4.dp.toPx()
                        )
                        drawLine(
                            color = Color(0xFF34D399),
                            start = androidx.compose.ui.geometry.Offset(centerX, centerY),
                            end = androidx.compose.ui.geometry.Offset(centerX, size.height - 15.dp.toPx()),
                            strokeWidth = 4.dp.toPx()
                        )
                    }
                    Text("🕋", fontSize = 18.sp, modifier = Modifier.padding(bottom = 60.dp))
                }
                Text("N", modifier = Modifier.padding(bottom = 100.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
