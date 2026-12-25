package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import java.util.Date
import java.time.Instant
import java.time.ZoneId
import java.text.SimpleDateFormat
import kotlin.math.absoluteValue
import com.parkcircus.prayerapp.ui.theme.AwkatVisualTokens
import com.parkcircus.prayerapp.R
import androidx.compose.ui.res.stringResource

data class MoonPhaseData(
    val phaseName: String,
    val arabicName: String,
    val illumination: Float,
    val icon: String,
    val ageDays: Double,
    val isWhiteDay: Boolean
)

data class MoonRiseSet(
    val riseMs: Long?,
    val setMs: Long?,
    val riseAzimuth: Double?,
    val setAzimuth: Double?
)

data class MoonPositionSnapshot(
    val azimuth: Double,
    val altitude: Double,
    val declination: Double
)

fun calculateMoonPhase(epochMs: Long): MoonPhaseData {
    val daysSinceRef = (epochMs - 947182440000L) / 86400000.0
    val synodicMonth = 29.530588853
    val cycleProgress = ((daysSinceRef % synodicMonth) + synodicMonth) % synodicMonth
    val phaseRatio = cycleProgress / synodicMonth
    val illumination = ((1 - Math.cos(phaseRatio * 2 * Math.PI)) / 2 * 100).toFloat()

    val (name, arabic, icon) = when {
        cycleProgress < 1.84566 -> Triple("New Moon", "المحاق", "🌑")
        cycleProgress < 5.53699 -> Triple("Waxing Crescent", "الهلال", "🌒")
        cycleProgress < 9.22831 -> Triple("First Quarter", "التربيع الأول", "🌓")
        cycleProgress < 12.9196 -> Triple("Waxing Gibbous", "الأحدب", "🌔")
        cycleProgress < 16.6110 -> Triple("Full Moon", "البدر", "🌕")
        cycleProgress < 20.3023 -> Triple("Waning Gibbous", "الأحدب", "🌖")
        cycleProgress < 23.9936 -> Triple("Last Quarter", "التربيع الثاني", "🌗")
        cycleProgress < 27.6849 -> Triple("Waning Crescent", "الهلال", "🌘")
        else -> Triple("New Moon", "المحاق", "🌑")
    }

    val isWhiteDay = cycleProgress in 12.5..16.5

    return MoonPhaseData(
        phaseName = name,
        arabicName = arabic,
        illumination = illumination,
        icon = icon,
        ageDays = cycleProgress,
        isWhiteDay = isWhiteDay
    )
}

private data class MoonHorizontalPosition(
    val altitude: Double,
    val azimuth: Double,
    val declination: Double
)

private fun calculateMoonPosition(epochMs: Long, latitude: Double, longitude: Double): MoonHorizontalPosition {
        val d = (epochMs - 946684800000L) / 86400000.0
        val n = Math.toRadians(125.1228 - 0.0529538083 * d)
        val i = Math.toRadians(5.1454)
        val w = Math.toRadians(318.0634 + 0.1643573223 * d)
        val m = Math.toRadians((115.3654 + 13.0649929509 * d).mod(360.0))
        var eccentricAnomaly = m
        repeat(5) {
            eccentricAnomaly -= (eccentricAnomaly - 0.0549 * kotlin.math.sin(eccentricAnomaly) - m) /
                (1.0 - 0.0549 * kotlin.math.cos(eccentricAnomaly))
        }
        val xv = 60.2666 * (kotlin.math.cos(eccentricAnomaly) - 0.0549)
        val yv = 60.2666 * kotlin.math.sqrt(1.0 - 0.0549 * 0.0549) * kotlin.math.sin(eccentricAnomaly)
        val v = kotlin.math.atan2(yv, xv)
        val r = kotlin.math.sqrt(xv * xv + yv * yv)
        val lon = v + w
        val xh = r * (kotlin.math.cos(n) * kotlin.math.cos(lon) - kotlin.math.sin(n) * kotlin.math.sin(lon) * kotlin.math.cos(i))
        val yh = r * (kotlin.math.sin(n) * kotlin.math.cos(lon) + kotlin.math.cos(n) * kotlin.math.sin(lon) * kotlin.math.cos(i))
        val zh = r * kotlin.math.sin(lon) * kotlin.math.sin(i)
        val ecl = Math.toRadians(23.4393 - 3.563E-7 * d)
        val xe = xh
        val ye = yh * kotlin.math.cos(ecl) - zh * kotlin.math.sin(ecl)
        val ze = yh * kotlin.math.sin(ecl) + zh * kotlin.math.cos(ecl)
        val ra = kotlin.math.atan2(ye, xe)
        val dec = kotlin.math.atan2(ze, kotlin.math.sqrt(xe * xe + ye * ye))
        val siderealHours = (18.697374558 + 24.06570982441908 * d + longitude / 15.0).mod(24.0)
        val hourAngle = Math.toRadians((siderealHours - Math.toDegrees(ra) / 15.0) * 15.0)
        val lat = Math.toRadians(latitude)
        val altitude = Math.toDegrees(
            kotlin.math.asin(
                kotlin.math.sin(lat) * kotlin.math.sin(dec) +
                    kotlin.math.cos(lat) * kotlin.math.cos(dec) * kotlin.math.cos(hourAngle)
            )
        )
        val azimuth = ((Math.toDegrees(
            kotlin.math.atan2(
                kotlin.math.sin(hourAngle),
                kotlin.math.cos(hourAngle) * kotlin.math.sin(lat) -
                    kotlin.math.tan(dec) * kotlin.math.cos(lat)
            )
        ) + 180.0) % 360.0 + 360.0) % 360.0
        return MoonHorizontalPosition(altitude, azimuth, Math.toDegrees(dec))
    }

    fun calculateCurrentMoonPosition(epochMs: Long, latitude: Double, longitude: Double): MoonPositionSnapshot {
        val position = calculateMoonPosition(epochMs, latitude, longitude)
        return MoonPositionSnapshot(position.azimuth, position.altitude, position.declination)
    }

fun calculateMoonRiseSet(epochMs: Long, latitude: Double, longitude: Double): MoonRiseSet {
        val zone = ZoneId.systemDefault()
        val start = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate().atStartOfDay(zone)
        val end = start.plusDays(1)
        val threshold = -0.3
        var previousTime = start.toInstant().toEpochMilli()
        var previousAltitude = calculateMoonPosition(previousTime, latitude, longitude).altitude
        var rise: Long? = null
        var set: Long? = null
        var riseAzimuth: Double? = null
        var setAzimuth: Double? = null
        var time = previousTime + 10 * 60_000L
        while (time <= end.toInstant().toEpochMilli()) {
            val altitude = calculateMoonPosition(time, latitude, longitude).altitude
            if (rise == null && previousAltitude < threshold && altitude >= threshold) {
                rise = previousTime + ((threshold - previousAltitude) / (altitude - previousAltitude) * (time - previousTime)).toLong()
                riseAzimuth = calculateMoonPosition(rise, latitude, longitude).azimuth
            } else if (set == null && previousAltitude >= threshold && altitude < threshold) {
                set = previousTime + ((threshold - previousAltitude) / (altitude - previousAltitude) * (time - previousTime)).toLong()
                setAzimuth = calculateMoonPosition(set, latitude, longitude).azimuth
            }
            previousTime = time
            previousAltitude = altitude
            time += 10 * 60_000L
        }
        return MoonRiseSet(rise, set, riseAzimuth, setAzimuth)
    }

@Composable
fun MoonPhaseCard(
    epochMs: Long,
    hijriDateStr: String,
    modifier: Modifier = Modifier,
    latitude: Double = 0.0,
    longitude: Double = 0.0,
    onCardClick: (() -> Unit)? = null
) {
    val moonData = calculateMoonPhase(epochMs)
    val moonRiseSet = calculateMoonRiseSet(epochMs, latitude, longitude)
    var positionRequestEpoch by remember { mutableStateOf<Long?>(null) }
    val currentPosition = remember(positionRequestEpoch, latitude, longitude) {
        positionRequestEpoch?.let { calculateCurrentMoonPosition(it, latitude, longitude) }
    }
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
    fun formatTime(value: Long?): String = value?.let { timeFormat.format(Date(it)) } ?: "--:--"
    @Composable
    fun formatAzimuth(value: Double?): String = value?.let {
        stringResource(R.string.moon_azimuth, it)
    } ?: stringResource(R.string.moon_azimuth_unavailable)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier),
        shape = AwkatVisualTokens.shape(20.dp),
        colors = AwkatVisualTokens.cardColors(),
        border = AwkatVisualTokens.cardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "☾",
                        color = Color(0xFFE5C16B),
                        fontSize = 20.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_moon_phase),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { positionRequestEpoch = epochMs },
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(9.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.65f)),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Azimuth", color = Color(0xFFFDE68A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        color = Color(0xFFB7791F).copy(alpha = 0.18f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(
                                R.string.moon_illumination,
                                moonData.illumination.toInt()
                            ),
                            color = Color(0xFFFDE68A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f
                        val phaseRatio = moonData.ageDays / 29.530588853
                        val phaseAngle = phaseRatio * 2.0 * Math.PI
                        drawCircle(
                            color = Color(0xFF171A1F),
                            radius = radius,
                            center = center
                        )

                        val litPath = androidx.compose.ui.graphics.Path()
                        val samples = 48
                        val waxing = phaseRatio <= 0.5
                        for (index in 0..samples) {
                            val y = -radius + (2f * radius * index / samples)
                            val normalizedY = (y / radius).coerceIn(-1f, 1f)
                            val edge = kotlin.math.sqrt((1f - normalizedY * normalizedY).coerceAtLeast(0f)) * radius
                            val terminator = edge * kotlin.math.cos(phaseAngle).toFloat()
                            val x = if (waxing) terminator else -terminator
                            if (index == 0) {
                                litPath.moveTo(center.x + x, center.y + y)
                            } else {
                                litPath.lineTo(center.x + x, center.y + y)
                            }
                        }
                        for (index in samples downTo 0) {
                            val y = -radius + (2f * radius * index / samples)
                            val normalizedY = (y / radius).coerceIn(-1f, 1f)
                            val edge = kotlin.math.sqrt((1f - normalizedY * normalizedY).coerceAtLeast(0f)) * radius
                            val x = if (waxing) edge else -edge
                            litPath.lineTo(center.x + x, center.y + y)
                        }
                        litPath.close()
                        drawPath(litPath, color = Color(0xFFADB2B0))

                        drawCircle(
                            color = Color(0xFFE1E3DE).copy(alpha = 0.07f),
                            radius = radius * 0.88f,
                            center = Offset(center.x - radius * 0.16f, center.y - radius * 0.18f)
                        )

                        val craters = listOf(
                            Triple(-0.34f, -0.38f, 0.12f),
                            Triple(0.18f, -0.28f, 0.09f),
                            Triple(0.36f, 0.04f, 0.13f),
                            Triple(-0.18f, 0.16f, 0.08f),
                            Triple(0.08f, 0.38f, 0.11f),
                            Triple(-0.42f, 0.34f, 0.06f)
                        )
                        craters.forEach { (x, y, craterRadius) ->
                            val craterCenter = Offset(
                                center.x + x * radius,
                                center.y + y * radius
                            )
                            val phaseLightSide = if (waxing) {
                                craterCenter.x >= center.x + (craterCenter.y - center.y).absoluteValue * kotlin.math.cos(phaseAngle).toFloat() * 0.1f
                            } else {
                                craterCenter.x <= center.x - (craterCenter.y - center.y).absoluteValue * kotlin.math.cos(phaseAngle).toFloat() * 0.1f
                            }
                            if (phaseLightSide) {
                                drawCircle(
                                    color = Color(0xFF7D8382).copy(alpha = 0.22f),
                                    radius = craterRadius * radius,
                                    center = craterCenter
                                )
                                drawCircle(
                                    color = Color(0xFFE4E6E1).copy(alpha = 0.09f),
                                    radius = craterRadius * radius * 0.68f,
                                    center = Offset(
                                        craterCenter.x - craterRadius * radius * 0.18f,
                                        craterCenter.y - craterRadius * radius * 0.18f
                                    )
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = moonData.phaseName,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 25.sp
                    )
                    Text(
                        text = stringResource(R.string.moon_age, moonData.ageDays),
                        color = Color(0xFFB8C4D8),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Surface(
                color = Color(0xFF0B132B),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.moon_today),
                        color = Color(0xFF9AA9BA),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(stringResource(R.string.moonrise), color = Color(0xFF9BE7D6), fontSize = 10.sp)
                            Text(formatTime(moonRiseSet.riseMs), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(formatAzimuth(moonRiseSet.riseAzimuth), color = Color(0xFF8FA9C6), fontSize = 9.sp)
                        }
                        if (currentPosition != null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.moon_position), color = Color(0xFFB8C4D8), fontSize = 9.sp)
                                Text(
                                    stringResource(R.string.moon_azimuth_short, currentPosition.azimuth),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    stringResource(R.string.moon_declination_short, currentPosition.declination),
                                    color = Color(0xFFB8C4D8),
                                    fontSize = 9.sp
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(stringResource(R.string.moonset), color = Color(0xFFF9C74F), fontSize = 10.sp)
                            Text(formatTime(moonRiseSet.setMs), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(formatAzimuth(moonRiseSet.setAzimuth), color = Color(0xFF8FA9C6), fontSize = 9.sp)
                        }
                    }
                    if (currentPosition != null) {
                        Surface(
                            color = Color(0xFF1F1707),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFB7791F))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    "LIVE LUNAR TELEMETRY",
                                    color = Color(0xFFFFC857),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MoonTelemetryCell(Modifier.weight(1f), "AZIMUTH", "%.1f°".format(Locale.US, currentPosition.azimuth))
                                    MoonTelemetryCell(Modifier.weight(1f), "ALTITUDE", "%.1f°".format(Locale.US, currentPosition.altitude))
                                    MoonTelemetryCell(Modifier.weight(1f), "DECLINATION", "%+.1f°".format(Locale.US, currentPosition.declination))
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { positionRequestEpoch = epochMs },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (currentPosition == null) {
                                stringResource(R.string.show_moon_position)
                            } else {
                                "Refresh Azimuth"
                            },
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = "${stringResource(R.string.moon_hijri_date)}: $hijriDateStr",
                        color = Color(0xFF9AA9BA),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
            }

        }
    }
}

@Composable
private fun MoonTelemetryCell(modifier: Modifier, label: String, value: String) {
    Surface(
        modifier = modifier,
        color = Color(0xFF191919),
        shape = RoundedCornerShape(7.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)) {
            Text(label, color = Color(0xFF9AA9BA), fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}