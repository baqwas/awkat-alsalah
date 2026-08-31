package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem

/**
 * Makruh (Prohibited / Disliked) prayer timing detection badge:
 * 1. During Sunrise (from sunrise until sun rises the height of a spear, ~15-20 min)
 * 2. Solar Zenith / Istiwa (Zawal: ~5-10 min before Dhuhr)
 * 3. During Sunset (from when sun turns pale yellow until complete sunset / Maghrib)
 */
@Composable
fun MakruhStatusBadge(
    prayers: List<PrayerScheduleItem>,
    currentTimeMs: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier
) {
    val sunriseTime = prayers.firstOrNull { it.name.equals("Sunrise", ignoreCase = true) }?.timeMs
    val dhuhrTime = prayers.firstOrNull { it.name.equals("Dhuhr", ignoreCase = true) }?.timeMs
    val maghribTime = prayers.firstOrNull { it.name.equals("Maghrib", ignoreCase = true) }?.timeMs

    // Evaluation of the 3 Makruh / Tahrim windows
    val isPostSunriseMakruh = sunriseTime != null && currentTimeMs >= sunriseTime && currentTimeMs <= (sunriseTime + 15 * 60 * 1000L)
    val isZenithMakruh = dhuhrTime != null && currentTimeMs >= (dhuhrTime - 10 * 60 * 1000L) && currentTimeMs < dhuhrTime
    val isPreSunsetMakruh = maghribTime != null && currentTimeMs >= (maghribTime - 15 * 60 * 1000L) && currentTimeMs <= maghribTime

    val isMakruhActive = isPostSunriseMakruh || isZenithMakruh || isPreSunsetMakruh

    val (badgeBg, badgeText, badgeIcon, description) = when {
        isPostSunriseMakruh -> Quadruple(
            Color(0x33EF4444),
            Color(0xFFFCA5A5),
            Icons.Default.Warning,
            "Makruh Tahrim: Sunrise in progress. Prohibited to pray voluntary (Nafl) prayers."
        )
        isZenithMakruh -> Quadruple(
            Color(0x33F59E0B),
            Color(0xFFFDE68A),
            Icons.Default.Warning,
            "Makruh Tahrim: Solar Zenith (Istiwa). Wait until Dhuhr adhan before praying."
        )
        isPreSunsetMakruh -> Quadruple(
            Color(0x33EF4444),
            Color(0xFFFCA5A5),
            Icons.Default.Warning,
            "Makruh Tahrim: Sunset approaching. Only today's obligatory Asr allowed if delayed."
        )
        else -> Quadruple(
            Color(0x2210B981),
            Color(0xFF6EE7B7),
            Icons.Default.Info,
            "Permissible prayer time window. Voluntary prayers are allowed."
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(badgeBg, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = badgeIcon,
            contentDescription = null,
            tint = badgeText,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = description,
            color = badgeText,
            fontSize = 11.sp,
            fontWeight = if (isMakruhActive) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)