package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.DayPrayerSchedule
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TabulatedHoursCard(
    daySchedule: DayPrayerSchedule,
    currentTimeMs: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header Row: Gregorian Date & Hijri Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = daySchedule.dateLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399)
                )
                Text(
                    text = daySchedule.hijriLabel,
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }

            HorizontalDivider(color = Color(0x2234D399), thickness = 1.dp)

            // Grid of prayer times for this day
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                daySchedule.prayers.forEach { prayer ->
                    val isPast = prayer.timeMs < currentTimeMs
                    val timeFormatted = SimpleDateFormat("hh:mm", Locale.US).format(Date(prayer.timeMs))
                    val amPm = SimpleDateFormat("a", Locale.US).format(Date(prayer.timeMs)).lowercase(Locale.US)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = prayer.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isPast) Color.Gray else Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = timeFormatted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPast) Color.DarkGray else Color(0xFFA7F3D0),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = amPm,
                            fontSize = 9.sp,
                            color = if (isPast) Color(0xFF4B5563) else Color(0xFF6EE7B7),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}