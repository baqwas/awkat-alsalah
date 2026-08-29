package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserGuideDialog(onDismiss: () -> Unit) {
    var selectedSection by remember { mutableIntStateOf(0) }

    val sections = listOf(
        "Overview" to "📖",
        "Qibla & Haptics" to "🕋",
        "Location & Map" to "🗺️",
        "Alerts & Audio" to "🔔",
        "Calculation Rules" to "⚙️"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📖", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "User Guide & Manual",
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Section Tabs
                PrimaryTabRow(
                    selectedTabIndex = selectedSection,
                    containerColor = Color(0xFF091024),
                    contentColor = Color(0xFF10B981)
                ) {
                    sections.forEachIndexed { index, (title, icon) ->
                        Tab(
                            selected = selectedSection == index,
                            onClick = { selectedSection = index },
                            text = { Text("$icon $title", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedSection) {
                        0 -> {
                            item {
                                GuideCard(
                                    title = "🕌 Awkat Alsalah Overview",
                                    body = "Awkat Alsalah computes high-precision Islamic prayer times using official NOAA solar ephemeris algorithms and atomic SNTP synchronization.\n\n" +
                                            "• Active Prayer: Highlights the current prayer window in emerald green.\n" +
                                            "• Upcoming Prayer: Highlighted in blue with a live countdown timer.\n" +
                                            "• Shuruq (Sunrise): Marked as an astronomical boundary terminating Fajr; it is not an obligatory prayer window."
                                )
                            }
                            item {
                                GuideCard(
                                    title = "⏱️ NTP Live Sync & Atomic Clocks",
                                    body = "The top banner constantly validates your device time against NIST/pool.ntp.org atomic time servers. The RTT (Round Trip Time) indicator reflects server latency."
                                )
                            }
                        }
                        1 -> {
                            item {
                                GuideCard(
                                    title = "🧭 Qibla Compass & Haptic Alignment",
                                    body = "The Great-Circle compass calculates the shortest geodesic trajectory to the Kaaba in Mecca (21.4225° N, 39.8262° E).\n\n" +
                                            "1. Hold your device flat horizontally.\n" +
                                            "2. Slowly rotate your body until the needle points straight up.\n" +
                                            "3. When within ±3.5° of Mecca, your phone will trigger a physical haptic vibration pulse, and the outer perimeter circle will illuminate emerald green with the 'ALIGNED' badge."
                                )
                            }
                            item {
                                GuideCard(
                                    title = "🔄 Sensor Calibration",
                                    body = "If the heading appears jittery, tap 'CALIBRATE' and wave your phone in a figure-8 motion away from metal objects or magnetic cases to recalibrate the magnetometer."
                                )
                            }
                        }
                        2 -> {
                            item {
                                GuideCard(
                                    title = "🗺️ 4 Ways to Select Location",
                                    body = "Tap 'Open Map / GPS / City Selector' or the 'MAP' bottom tab:\n\n" +
                                            "1. Search Place: Type any city name (e.g. 'Dallas, TX', 'Kolkata', 'London') and tap Search.\n" +
                                            "2. Coordinates: Enter exact Latitude (-90° to +90°) and Longitude (-180° to +180°).\n" +
                                            "3. Interactive Map: Pan and zoom on OpenStreetMap; the center pin updates coordinates in real-time.\n" +
                                            "4. GPS / Presets: One-touch live GPS detection or select from historic Islamic sanctuary cities."
                                )
                            }
                        }
                        3 -> {
                            item {
                                GuideCard(
                                    title = "🔔 Adhan Audio & Notifications",
                                    body = "Tap the bell icon on the top bar or 'ALERTS' at the bottom to configure notifications:\n\n" +
                                            "• Individual Adhan: Toggle sound on/off for Fajr, Dhuhr, Asr, Maghrib, and Isha.\n" +
                                            "• Audio Tracks: Choose between Makkah, Madinah, Al-Aqsa, or gentle Takbeer tones.\n" +
                                            "• Pre-Adhan Reminder: Receive a soft preparatory chime 5, 10, or 15 minutes before prayer.\n" +
                                            "• Imsak (Suhoor Cutoff): An automatic 10-minute warning before Fajr for fasting."
                                )
                            }
                        }
                        4 -> {
                            item {
                                GuideCard(
                                    title = "⚙️ Calculation Conventions & Madhab",
                                    body = "Tap 'PARAMS' on the bottom bar to switch calculation authorities:\n\n" +
                                            "• ISNA: 15° Fajr / 15° Isha (North America)\n" +
                                            "• Muslim World League (MWL): 18° Fajr / 17° Isha\n" +
                                            "• Umm al-Qura (Makkah): 18.5° Fajr / +90 min Isha\n" +
                                            "• Univ. of Islamic Sciences Karachi: 18° Fajr / 18° Isha\n" +
                                            "• Egyptian General Authority: 19.5° Fajr / 17.5° Isha\n\n" +
                                            "Asr Juristic Madhab:\n" +
                                            "• Standard (Shafi'i, Maliki, Hanbali): Shadow length = object height (1x).\n" +
                                            "• Hanafi: Shadow length = twice object height (2x)."
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Got It", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun GuideCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF34D399)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                fontSize = 11.5.sp,
                color = Color(0xFFE2E8F0),
                lineHeight = 17.sp
            )
        }
    }
}