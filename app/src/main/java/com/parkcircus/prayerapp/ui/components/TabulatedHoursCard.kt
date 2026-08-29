package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.PrayerName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TabulatedPrayerItemData(
    val name: PrayerName,
    val time: Date,
    val nextPrayerTime: Date?,
    val isActive: Boolean,
    val isPassed: Boolean,
    val alertEnabled: Boolean,
    val windowDurationStr: String,
    val elapsedPercent: Float,
    val remainingStr: String
)

@Composable
fun TabulatedHoursCard(
    item: TabulatedPrayerItemData,
    onToggleAlert: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSunrise = item.name == PrayerName.SUNRISE
    val showActive = item.isActive && !isSunrise

    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.US) }
    val formattedTime = remember(item.time) {
        timeFormatter.format(item.time)
    }

    val iconEmoji = when (item.name) {
        PrayerName.FAJR -> "🌅"
        PrayerName.SUNRISE -> "☀️"
        PrayerName.DHUHR -> "🕌"
        PrayerName.ASR -> "⌛"
        PrayerName.MAGHRIB -> "🌆"
        PrayerName.ISHA -> "🌌"
        else -> "✨"
    }

    val cardBg = when {
        showActive -> Color(0xFF032820)
        isSunrise -> Color(0xFF090E1A)
        else -> Color(0xFF090F1D)
    }
    val cardBorder = when {
        showActive -> Color(0xFF10B981)
        isSunrise -> Color(0xFF1E293B)
        else -> Color(0xFF1E293B)
    }
    val emeraldNeon = Color(0xFF34D399)
    val cyanAccent = Color(0xFF38BDF8)
    val amberGold = Color(0xFFFBBF24)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cardBg)
            .border(if (showActive) 1.5.dp else 1.dp, cardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Main Top Row: Icon + Title + Status Badges + Time + Alert Bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side: Icon + Title + Status Pill + Duration Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = iconEmoji, fontSize = 16.sp)

                    Text(
                        text = item.name.displayName,
                        color = when {
                            showActive -> emeraldNeon
                            isSunrise -> Color(0xFF94A3B8)
                            else -> Color.White
                        },
                        fontSize = 15.sp,
                        fontWeight = if (showActive) FontWeight.Black else FontWeight.Bold
                    )

                    if (showActive) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF064E3B), RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = "ACTIVE",
                                color = emeraldNeon,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    } else if (isSunrise) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF1E293B), RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = "SHURUQ",
                                color = amberGold,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Window duration pill
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1E293B).copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .border(0.5.dp, Color(0xFF334155), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 1.5.dp)
                    ) {
                        Text(
                            text = "⏱ ${item.windowDurationStr}",
                            color = Color(0xFF94A3B8),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Right side: Bell icon + Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isSunrise) {
                        IconButton(
                            onClick = { onToggleAlert(!item.alertEnabled) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (item.alertEnabled) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                                contentDescription = "Alert",
                                tint = if (item.alertEnabled) amberGold else Color(0xFF475569),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Text(
                        text = formattedTime,
                        color = if (showActive) Color.White else Color(0xFFE2E8F0),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Bottom Progress Bar & Time Metrics
            if (showActive) {
                // Active glowing multi-step progress bar
                LinearProgressIndicator(
                    progress = { item.elapsedPercent.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.5.dp)),
                    color = emeraldNeon,
                    trackColor = Color(0xFF064E3B)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f%% elapsed", item.elapsedPercent * 100f),
                        color = emeraldNeon,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "${item.remainingStr} left",
                        color = Color(0xFF6EE7B7),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                // Passed indicator thin progress line
                if (item.isPassed) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color(0xFF064E3B).copy(alpha = 0.5f), RoundedCornerShape(1.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSunrise) "Astronomical Limit (End of Fajr)" else if (item.isPassed) "Passed" else "Upcoming",
                        color = if (item.isPassed || isSunrise) Color(0xFF64748B) else cyanAccent,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Window Length: ${item.windowDurationStr}",
                        color = Color(0xFF64748B),
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}