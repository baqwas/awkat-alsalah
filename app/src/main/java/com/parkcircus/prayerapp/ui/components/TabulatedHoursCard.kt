package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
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

private val PassedTimetableColor = Color(0xFFB0B8C4)
private val CurrentTimetableColor = Color(0xFF34D399)
private val FutureTimetableColor = Color(0xFF60A5FA)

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
                val currentCalendar = Calendar.getInstance().apply { timeInMillis = currentTimeMs }
                val firstPrayerCalendar = Calendar.getInstance().apply {
                    timeInMillis = daySchedule.prayers.firstOrNull()?.timeMs ?: 0L
                }
                val isCurrentDay = daySchedule.prayers.isNotEmpty() &&
                    currentCalendar.get(Calendar.ERA) == firstPrayerCalendar.get(Calendar.ERA) &&
                    currentCalendar.get(Calendar.YEAR) == firstPrayerCalendar.get(Calendar.YEAR) &&
                    currentCalendar.get(Calendar.DAY_OF_YEAR) == firstPrayerCalendar.get(Calendar.DAY_OF_YEAR)
                val currentPrayerIndex = if (isCurrentDay) {
                    daySchedule.prayers.indexOfLast { it.timeMs <= currentTimeMs }
                } else {
                    -1
                }

                daySchedule.prayers.forEach { prayer ->
                    val prayerIndex = daySchedule.prayers.indexOf(prayer)
                    val isCurrent = prayerIndex == currentPrayerIndex
                    val isPast = !isCurrent && (
                        prayer.timeMs < currentTimeMs ||
                            (!isCurrentDay && firstPrayerCalendar.timeInMillis < currentTimeMs)
                        )
                    val stateColor = when {
                        isCurrent -> CurrentTimetableColor
                        isPast -> PassedTimetableColor
                        else -> FutureTimetableColor
                    }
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
                            color = stateColor.copy(alpha = if (isCurrent) 1f else 0.86f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            color = stateColor.copy(alpha = if (isCurrent) 0.16f else 0.08f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = stateColor.copy(alpha = if (isCurrent) 0.9f else 0.52f)
                            )
                        ) {
                            Text(
                                text = timeFormatted,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = stateColor,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = amPm,
                            fontSize = 9.sp,
                            color = stateColor.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}