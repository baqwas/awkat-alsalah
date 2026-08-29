package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.PrayerName
import com.parkcircus.prayerapp.data.model.PrayerTimeItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrayerRowItem(
    prayer: PrayerTimeItem,
    nowMs: Long
) {
    val isSunrise = prayer.name == PrayerName.SUNRISE
    val isPassed = nowMs > prayer.timeMs

    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.US) }
    val formattedTime = remember(prayer.timeMs) {
        timeFormatter.format(Date(prayer.timeMs))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSunrise -> Color(0xFF0A101D)
                isPassed -> Color(0xFF080D1A)
                else -> Color(0xFF0F172A)
            }
        ),
        border = if (!isPassed && !isSunrise) {
            androidx.compose.foundation.BorderStroke(1.dp, Color(0x3334D399))
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = prayer.icon,
                    fontSize = 18.sp
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = prayer.name.displayName,
                        fontSize = 14.sp,
                        fontWeight = if (!isPassed && !isSunrise) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isSunrise -> Color(0xFF94A3B8)
                            isPassed -> Color.Gray
                            else -> Color.White
                        }
                    )
                    if (isSunrise) {
                        Text(
                            text = "Shuruq (Astronomical Sunrise)",
                            fontSize = 9.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }

            Text(
                text = formattedTime,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = if (!isPassed && !isSunrise) FontWeight.Black else FontWeight.Bold,
                color = when {
                    isSunrise -> Color(0xFF94A3B8)
                    isPassed -> Color.Gray
                    else -> Color(0xFFA7F3D0)
                }
            )
        }
    }
}