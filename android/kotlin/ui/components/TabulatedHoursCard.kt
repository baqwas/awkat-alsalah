package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.DayPrayerSchedule
import com.parkcircus.prayerapp.data.PrayerScheduleItem
import com.parkcircus.prayerapp.data.PrayerTimeItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Composable card rendering a tabulated prayer schedule item.
 * Imports and resolves PrayerScheduleItem directly from com.parkcircus.prayerapp.data.
 */
@Composable
fun TabulatedHoursCard(
    scheduleItem: PrayerScheduleItem,
    currentTimeMs: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier
) {
    val isPassed = scheduleItem.isPassed || (currentTimeMs > scheduleItem.timeMs)
    val timeFormatted = SimpleDateFormat("hh:mm a", Locale.US).format(Date(scheduleItem.timeMs))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPassed) Color(0xFF1E293B) else Color(0xFF0F172A)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (scheduleItem.icon.isNotEmpty()) {
                    Text(
                        text = scheduleItem.icon,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = scheduleItem.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isPassed) Color.Gray else Color.White
                    )
                    if (isPassed) {
                        Text(
                            text = "Passed",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Text(
                text = timeFormatted,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = if (isPassed) Color.Gray else Color(0xFF34D399)
            )
        }
    }
}

/**
 * Overloaded composable card for displaying an entire day's tabulated prayer hours.
 */
@Composable
fun TabulatedHoursCard(
    daySchedule: DayPrayerSchedule,
    currentTimeMs: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B132B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Day Schedule Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = daySchedule.dateLabel,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = daySchedule.hijriLabel,
                        fontSize = 11.sp,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }

            Divider(color = Color(0x2234D399), thickness = 1.dp)

            // Tabulated Prayers List
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                daySchedule.prayers.forEach { prayer ->
                    TabulatedHoursCard(
                        scheduleItem = prayer,
                        currentTimeMs = currentTimeMs
                    )
                }
            }
        }
    }
}
