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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF070E1C)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: [MOON PHASE badge] [Phase Name + Arabic] | [Hijri Pill + Lunar Cycle >]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF78350F).copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "MOON PHASE",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFDE68A)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = moonData.phaseName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = moonData.arabicName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFBBF24)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF171717), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFFB45309).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "🌙 $hijriDateStr",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFBBF24)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Lunar Cycle",
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = "›",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Middle Visual Row: Realistic Moon Graphic + Age and Illumination Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Realistic 3D Glowing Moon Sphere Canvas
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f

                        // Outer Glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x66FDE047), Color(0x22FBBF24), Color.Transparent),
                                center = center,
                                radius = radius * 1.35f
                            ),
                            radius = radius * 1.35f,
                            center = center
                        )

                        // Moon Base Surface Gradient
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFFBEB),
                                    Color(0xFFFDE047),
                                    Color(0xFFEAB308),
                                    Color(0xFFCA8A04)
                                ),
                                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                                radius = radius * 1.1f
                            ),
                            radius = radius,
                            center = center
                        )

                        // Lunar Crater Accents
                        drawCircle(
                            color = Color(0x33A16207),
                            radius = radius * 0.18f,
                            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.15f)
                        )
                        drawCircle(
                            color = Color(0x28A16207),
                            radius = radius * 0.12f,
                            center = Offset(center.x + radius * 0.3f, center.y + radius * 0.2f)
                        )
                        drawCircle(
                            color = Color(0x22A16207),
                            radius = radius * 0.15f,
                            center = Offset(center.x + radius * 0.1f, center.y - radius * 0.35f)
                        )
                    }

                    // Mini Phase Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFFFBBF24), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(moonData.icon, fontSize = 10.sp)
                    }
                }

                // Middle Stats Column: Lunar Age
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Lunar Age:",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF94A3B8)
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.1f", moonData.ageDays)}d",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                        Text(
                            text = "/ 29.5d",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                }

                // Right Stats Column: Illumination %
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF34D399))
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f", moonData.illumination)}%",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFDE68A)
                        )
                    }
                    Text(
                        text = "Illuminated",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFFBBF24)
                    )
                }
            }

            // Bottom Progress Bar & Phase Milestones
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Gradient progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    val progressFraction = (moonData.ageDays / 29.53).toFloat().coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFF59E0B),
                                        Color(0xFFFBBF24),
                                        Color(0xFF34D399)
                                    )
                                )
                            )
                    )
                }

                // 3 Milestone Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("🌑", fontSize = 9.sp)
                        Text(
                            text = "New Moon (0d)",
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF64748B)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("🌕", fontSize = 9.sp)
                        Text(
                            text = "Full Moon (~14.8d)",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFDE68A)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("🌘", fontSize = 9.sp)
                        Text(
                            text = "29.5d",
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}
