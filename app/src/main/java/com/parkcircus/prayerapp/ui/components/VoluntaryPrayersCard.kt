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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.text.SimpleDateFormat
import java.util.*
import java.time.Instant
import java.time.ZoneId

data class VoluntaryPrayerWindow(
    val name: String,
    val description: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val icon: String
)

@Composable
fun VoluntaryPrayersCard(
    prayers: List<PrayerScheduleItem>,
    currentTimeMs: Long = System.currentTimeMillis(),
    transitionKey: String = "",
    modifier: Modifier = Modifier
) {
    val fajrTime = prayers.firstOrNull { it.name.equals("Fajr", ignoreCase = true) }?.timeMs ?: 0L
    val sunriseTime = prayers.firstOrNull { it.name.equals("Sunrise", ignoreCase = true) }?.timeMs ?: 0L
    val dhuhrTime = prayers.firstOrNull { it.name.equals("Dhuhr", ignoreCase = true) }?.timeMs ?: 0L
    val maghribTime = prayers.firstOrNull { it.name.equals("Maghrib", ignoreCase = true) }?.timeMs ?: 0L
    val ishaTime = prayers.firstOrNull { it.name.equals("Isha", ignoreCase = true) }?.timeMs ?: 0L

    // Duha: 15 min after sunrise to 15 min before Dhuhr
    val duhaStart = if (sunriseTime > 0) sunriseTime + 15 * 60 * 1000L else 0L
    val duhaEnd = if (dhuhrTime > 0) dhuhrTime - 15 * 60 * 1000L else 0L

    // Awwabin: After Maghrib until Isha
    val awwabinStart = maghribTime
    val awwabinEnd = ishaTime

    // Tahajjud: Last third of night between Maghrib and Fajr
    val nightDuration = if (fajrTime > maghribTime) fajrTime - maghribTime else (fajrTime + 24 * 3600 * 1000L) - maghribTime
    val lastThirdStart = fajrTime - (nightDuration / 3)
    val tahajjudEnd = fajrTime

    val voluntaryPrayers = listOf(
        VoluntaryPrayerWindow(
            name = "Salat al-Duha (Ishraq)",
            description = "Mid-morning prayer of forgiveness",
            startTimeMs = duhaStart,
            endTimeMs = duhaEnd,
            icon = "🌤️"
        ),
        VoluntaryPrayerWindow(
            name = "Salat al-Awwabin",
            description = "Post-Maghrib spiritual devotion",
            startTimeMs = awwabinStart,
            endTimeMs = awwabinEnd,
            icon = "🌇"
        ),
        VoluntaryPrayerWindow(
            name = "Tahajjud & Qiyam al-Layl",
            description = "Best in the last third of night",
            startTimeMs = lastThirdStart,
            endTimeMs = tahajjudEnd,
            icon = "🌌"
        )
    )
    val localDay = Instant.ofEpochMilli(currentTimeMs).atZone(ZoneId.systemDefault()).toLocalDate()
    val animationKey = "$transitionKey|$localDay|${prayers.joinToString { it.timeMs.toString() }}"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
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
                Text(
                    text = "Voluntary (Nafl & Sunnah) Windows",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Text(
                    text = "Recommended",
                    fontSize = 10.sp,
                    color = Color(0xFF34D399),
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(color = Color(0x2234D399), thickness = 1.dp)

            voluntaryPrayers.forEachIndexed { index, window ->
                val isActive = currentTimeMs in window.startTimeMs..window.endTimeMs
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
                val startStr = if (window.startTimeMs > 0) timeFormat.format(Date(window.startTimeMs)) else "--:--"
                val endStr = if (window.endTimeMs > 0) timeFormat.format(Date(window.endTimeMs)) else "--:--"

                PrayerTimeFadeIn(
                    transitionKey = animationKey,
                    index = index
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) Color(0xFF064E3B) else Color(0xFF0B132B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(window.icon, fontSize = 16.sp)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = window.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isActive) Color(0xFF6EE7B7) else Color.White
                                    )
                                    Text(
                                        text = window.description,
                                        fontSize = 9.sp,
                                        color = if (isActive) Color(0xFFA7F3D0) else Color.Gray
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$startStr - $endStr",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isActive) Color(0xFFFDE68A) else Color.LightGray
                                )
                                if (isActive) {
                                    Text(
                                        text = "ACTIVE NOW",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF10B981)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}