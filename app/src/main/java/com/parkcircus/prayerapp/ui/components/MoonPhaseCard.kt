package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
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

@Composable
fun MoonPhaseCard(
    epochMs: Long,
    hijriDateStr: String,
    modifier: Modifier = Modifier,
    onCardClick: (() -> Unit)? = null
) {
    val moonData = calculateMoonPhase(epochMs)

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                Surface(
                    color = Color(0xFFB7791F).copy(alpha = 0.18f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${String.format(Locale.US, "%.0f", moonData.illumination)}% Illumination",
                        color = Color(0xFFFDE68A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Text(
                text = stringResource(R.string.label_lunar_cycle),
                color = Color(0xFF9AA9BA),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f
                        val phaseRatio = moonData.ageDays / 29.530588853
                        val phaseAngle = phaseRatio * 2.0 * Math.PI
                        drawCircle(
                            color = Color(0xFF111827),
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
                        drawPath(litPath, color = Color(0xFFF8D76A))

                        drawCircle(
                            color = Color(0xFFFFE7A3).copy(alpha = 0.18f),
                            radius = radius * 0.9f,
                            center = Offset(center.x - radius * 0.18f, center.y - radius * 0.2f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = moonData.phaseName,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 30.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "◐",
                            color = Color(0xFFB8C4D8),
                            fontSize = 16.sp
                        )
                        Text(
                            text = stringResource(R.string.label_lunar_age, moonData.ageDays.toInt()),
                            color = Color(0xFF9AA9BA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f", moonData.ageDays)} days",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "☾",
                            color = Color(0xFFB8C4D8),
                            fontSize = 15.sp
                        )
                        Text(
                            text = stringResource(R.string.label_hijri_day, hijriDateStr),
                            color = Color(0xFF9AA9BA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = hijriDateStr,
                            color = Color(0xFFF6C76E),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}