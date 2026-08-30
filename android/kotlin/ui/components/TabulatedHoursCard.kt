package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.R
import com.parkcircus.prayerapp.data.DayPrayerSchedule
import com.parkcircus.prayerapp.data.PrayerScheduleItem
import com.parkcircus.prayerapp.data.TabulatedPrayerItemData
import com.parkcircus.prayerapp.ui.screens.getLocalizedPrayerName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TabulatedHoursCard(
    item: TabulatedPrayerItemData,
    onToggleAlert: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val emeraldNeon = Color(0xFF34D399)
    val emeraldAccent = Color(0xFF10B981)
    val amberGold = Color(0xFFFBBF24)

    val containerBg = when {
        item.isActive -> Color(0xFF04201A)
        else -> Color(0xFF0D1424)
    }

    val borderStroke = when {
        item.isActive -> emeraldAccent
        else -> Color(0xFF1E293B)
    }

    val time24 = SimpleDateFormat("HH:mm", Locale.US).format(Date(item.timeMs))
    val localizedName = getLocalizedPrayerName(item.name)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        border = androidx.compose.foundation.BorderStroke(if (item.isActive) 1.5.dp else 1.dp, borderStroke)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Icon + Name + ACTIVE badge + Duration pill | Bell icon + Time (24h)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left group
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = item.icon, fontSize = 18.sp)
                    Text(
                        text = localizedName,
                        fontSize = 15.sp,
                        fontWeight = if (item.isActive) FontWeight.Black else FontWeight.Bold,
                        color = if (item.isActive) emeraldNeon else Color.White
                    )

                    if (item.isActive) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF064E3B), RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0xFF10B981), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "ACTIVE",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = emeraldNeon
                            )
                        }
                    }

                    // Duration pill: ⏱ 1h 11m
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1E293B), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("⏱", fontSize = 9.sp)
                            Text(
                                text = item.windowDurationStr,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                // Right group: Bell + Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (item.alertEnabled) Icons.Default.Notifications else Icons.Outlined.NotificationsNone,
                        contentDescription = "Alert",
                        tint = if (item.alertEnabled) amberGold else Color(0xFF475569),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onToggleAlert(!item.alertEnabled) }
                    )

                    Text(
                        text = time24,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = if (item.isActive) emeraldNeon else Color.White
                    )
                }
            }

            // If Active: Show dynamic window progress bar & elapsed %
            if (item.isActive) {
                LinearProgressIndicator(
                    progress = { item.elapsedPercent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = emeraldNeon,
                    trackColor = Color(0xFF064E3B)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${String.format(Locale.US, "%.1f", item.elapsedPercent * 100f)}% elapsed",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = emeraldNeon
                    )
                    Text(
                        text = "${item.remainingStr} left",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF94A3B8)
                    )
                }
            } else {
                // Inactive / Passed / Upcoming row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.isPassed) "Passed" else "upcoming",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "Window Length: ${item.windowDurationStr}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF64748B)
                    )
                }

                HorizontalDivider(
                    color = Color(0xFF064E3B).copy(alpha = 0.4f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

/**
 * Overload for Date Range Dialog and other multi-day timetable displays.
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

            HorizontalDivider(color = Color(0x2234D399), thickness = 1.dp)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val timeFmt = SimpleDateFormat("HH:mm", Locale.US)
                daySchedule.prayers.forEach { prayer ->
                    val isPassed = prayer.isPassed || (currentTimeMs > prayer.timeMs)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPassed) Color(0xFF1E293B) else Color(0xFF0F172A)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(prayer.icon, fontSize = 16.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    getLocalizedPrayerName(prayer.name),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isPassed) Color.Gray else Color.White
                                )
                            }
                            Text(
                                timeFmt.format(Date(prayer.timeMs)),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isPassed) Color.Gray else Color(0xFF34D399)
                            )
                        }
                    }
                }
            }
        }
    }
}
