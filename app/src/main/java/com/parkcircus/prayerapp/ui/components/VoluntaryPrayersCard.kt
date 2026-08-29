package com.parkcircus.prayerapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

data class VoluntaryTiming(
    val name: String,
    val arabicName: String,
    val timeMs: Long,
    val endMs: Long? = null,
    val icon: String,
    val note: String
)

/**
 * Computes voluntary prayer & fasting timings:
 * - Imsak (Suhoor End): Fajr - 10 min
 * - Ishraq: Sunrise + 15 min
 * - Chasht / Duha: Midpoint between Sunrise and Dhuhr
 * - Islamic Midnight (Nisf al-Layl): Midpoint between Maghrib and next Fajr
 * - Tahajjud (Last Third of Night): Maghrib + 2/3 of night duration
 */
fun calculateVoluntaryTimings(prayers: List<PrayerTimeItem>): List<VoluntaryTiming> {
    val fajr = prayers.find { it.name == PrayerName.FAJR }?.timeMs ?: 0L
    val sunrise = prayers.find { it.name == PrayerName.SUNRISE }?.timeMs ?: 0L
    val dhuhr = prayers.find { it.name == PrayerName.DHUHR }?.timeMs ?: 0L
    val maghrib = prayers.find { it.name == PrayerName.MAGHRIB }?.timeMs ?: 0L

    if (fajr == 0L || sunrise == 0L || maghrib == 0L) return emptyList()

    // Estimate next day's Fajr (~24h later)
    val nextFajr = fajr + (24 * 60 * 60 * 1000)
    val nightDuration = nextFajr - maghrib

    val imsakTime = fajr - (10 * 60 * 1000)
    val ishraqTime = sunrise + (15 * 60 * 1000)
    val duhaTime = (sunrise + dhuhr) / 2
    val midnightTime = maghrib + (nightDuration / 2)
    val tahajjudTime = maghrib + ((nightDuration * 2) / 3)

    return listOf(
        VoluntaryTiming(
            name = "Imsak (Suhoor Cutoff)",
            arabicName = "الإمساك",
            timeMs = imsakTime,
            icon = "🥣",
            note = "Precautionary end of Suhoor (10m before Fajr) for Ramadan & fasting."
        ),
        VoluntaryTiming(
            name = "Ishraq",
            arabicName = "الإشراق",
            timeMs = ishraqTime,
            icon = "🌅",
            note = "Sun rises a spear's height (15m after Sunrise). Great virtue after Fajr dhikr."
        ),
        VoluntaryTiming(
            name = "Chasht / Duha",
            arabicName = "صلاة الضحى",
            timeMs = duhaTime,
            icon = "☀️",
            note = "Optimal mid-morning prayer when heat begins (extends until before Zawal)."
        ),
        VoluntaryTiming(
            name = "Islamic Midnight",
            arabicName = "نصف الليل",
            timeMs = midnightTime,
            icon = "⏱️",
            note = "Exact midpoint of night between Maghrib and Fajr (preferred end of Isha)."
        ),
        VoluntaryTiming(
            name = "Tahajjud / Qiyam al-Layl",
            arabicName = "التهجد",
            timeMs = tahajjudTime,
            endMs = nextFajr,
            icon = "🌌",
            note = "Start of the Last Third of the Night; most blessed hours for dua and vigil."
        )
    )
}

@Composable
fun VoluntaryPrayersCard(
    prayers: List<PrayerTimeItem>,
    nowMs: Long
) {
    val items = remember(prayers) { calculateVoluntaryTimings(prayers) }
    var isExpanded by remember { mutableStateOf(false) }

    if (items.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row with Expand/Collapse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌙", fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "VOLUNTARY (NAWAFIL) & FASTING HOURS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFA7F3D0)
                        )
                        Text(
                            "Imsak • Ishraq • Duha • Midnight • Tahajjud",
                            fontSize = 10.sp,
                            color = Color.LightGray
                        )
                    }
                }

                IconButton(onClick = { isExpanded = !isExpanded }, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle Voluntary Times",
                        tint = Color(0xFF34D399)
                    )
                }
            }

            // Expanded Timetable
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = Color(0x1FFFFFFF), thickness = 1.dp)

                    items.forEach { item ->
                        val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date(item.timeMs))
                        val isPassed = nowMs > item.timeMs

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPassed) Color(0xFF070C18) else Color(0xFF1E293B)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.icon, fontSize = 14.sp)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                item.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPassed) Color.Gray else Color.White
                                            )
                                            Text(
                                                item.arabicName,
                                                fontSize = 10.sp,
                                                color = Color(0xFFA7F3D0).copy(alpha = 0.8f)
                                            )
                                        }
                                    }

                                    Text(
                                        timeStr,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isPassed) Color.Gray else Color(0xFFFBBF24)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    item.note,
                                    fontSize = 9.sp,
                                    color = Color.LightGray.copy(alpha = 0.7f),
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}