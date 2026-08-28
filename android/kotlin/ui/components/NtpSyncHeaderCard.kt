package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NtpSyncHeaderCard(status: String, epoch: Long, dates: Pair<String, String>, offset: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF020617)) // Deep dark space theme
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .background(
                        color = when (status) {
                            "synced" -> Color(0x1F10B981)
                            "syncing" -> Color(0x1FF59E0B)
                            else -> Color(0x1FEF4444)
                        },
                        shape = CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            color = when (status) {
                                "synced" -> Color(0xFF10B981)
                                "syncing" -> Color(0xFFF59E0B)
                                else -> Color(0xFFEF4444)
                            }
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when (status) {
                        "synced" -> "NTP Time Synced"
                        "syncing" -> "Syncing High-Precision Clock..."
                        else -> "Local Time Fallback"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            // Large digital clock
            val timeStr = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(epoch))
            Text(
                text = timeStr,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            // Dual Gregorian and Hijri calendar representation
            Text(
                text = dates.first,
                fontSize = 13.sp,
                color = Color.LightGray,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = dates.second,
                fontSize = 14.sp,
                color = Color(0xFFFBBF24), // Gold for Hijri
                fontWeight = FontWeight.ExtraBold
            )

            if (status == "synced") {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "SNTP Network Offset: ${if (offset >= 0) "+" else ""}${offset}ms",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray
                )
            }
        }
    }
}
