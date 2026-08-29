package com.parkcircus.prayerapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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

data class MakruhWindow(
    val title: String,
    val description: String,
    val endsAtMs: Long,
    val remainingMinutes: Long
)

/**
 * Evaluates whether the current moment falls into one of the 3 Classical Forbidden (Makruh Tahrimi)
 * prayer intervals where voluntary (Nafal) prayers are prohibited:
 * 1. Post-Sunrise (from sunrise until sun rises ~1 spear height / ~15-20 min).
 * 2. Solar Zenith (Istiwa / Zawal: ~8-10 min before Dhuhr until Dhuhr begins).
 * 3. Pre-Sunset (Ghurub: ~15 min before Maghrib until Maghrib).
 */
fun evaluateMakruhWindow(prayers: List<PrayerTimeItem>, nowMs: Long): MakruhWindow? {
    val sunrise = prayers.find { it.name == PrayerName.SUNRISE }?.timeMs ?: return null
    val dhuhr = prayers.find { it.name == PrayerName.DHUHR }?.timeMs ?: return null
    val maghrib = prayers.find { it.name == PrayerName.MAGHRIB }?.timeMs ?: return null

    // 1. Post-Sunrise Window (+18 mins after sunrise)
    val sunriseEnd = sunrise + (18 * 60 * 1000)
    if (nowMs in sunrise until sunriseEnd) {
        val remainingMin = ((sunriseEnd - nowMs) / 60000).coerceAtLeast(1)
        return MakruhWindow(
            title = "POST-SUNRISE MAKRUH WINDOW",
            description = "Avoid voluntary (Nafal) prayers until the sun rises a spear height.",
            endsAtMs = sunriseEnd,
            remainingMinutes = remainingMin
        )
    }

    // 2. Solar Zenith / Istiwa Window (-8 mins before Dhuhr)
    val istiwaStart = dhuhr - (8 * 60 * 1000)
    if (nowMs in istiwaStart until dhuhr) {
        val remainingMin = ((dhuhr - nowMs) / 60000).coerceAtLeast(1)
        return MakruhWindow(
            title = "SOLAR ZENITH (ISTIWA) MAKRUH WINDOW",
            description = "Avoid voluntary prayers while the sun is at its astronomical zenith.",
            endsAtMs = dhuhr,
            remainingMinutes = remainingMin
        )
    }

    // 3. Pre-Sunset / Ghurub Window (-15 mins before Maghrib)
    val ghurubStart = maghrib - (15 * 60 * 1000)
    if (nowMs in ghurubStart until maghrib) {
        val remainingMin = ((maghrib - nowMs) / 60000).coerceAtLeast(1)
        return MakruhWindow(
            title = "PRE-SUNSET (GHURUB) MAKRUH WINDOW",
            description = "Avoid voluntary prayers as the sun disk sets until Maghrib starts.",
            endsAtMs = maghrib,
            remainingMinutes = remainingMin
        )
    }

    return null
}

@Composable
fun MakruhStatusBadge(prayers: List<PrayerTimeItem>, nowMs: Long) {
    val activeMakruh = remember(prayers, nowMs / 10000) {
        evaluateMakruhWindow(prayers, nowMs)
    }

    AnimatedVisibility(
        visible = activeMakruh != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        if (activeMakruh != null) {
            val endTimeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date(activeMakruh.endsAtMs))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF200B0B), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Makruh Prayer Window Active",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeMakruh.title,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFCA5A5),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "${activeMakruh.remainingMinutes}m left (until $endTimeStr)",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF4444)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = activeMakruh.description,
                            fontSize = 10.sp,
                            color = Color(0xFFF87171).copy(alpha = 0.85f),
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }
    }
}