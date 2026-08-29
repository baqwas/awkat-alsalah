package com.parkcircus.prayerapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.MoonPhaseInfo

@Composable
fun MoonPhaseCard(
    moonPhase: MoonPhaseInfo,
    hijriDate: String = "Rabiʻ I 15, 1448 AH",
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val cardBg = Color(0xFF070D18)
    val cardBorder = Color(0xFFD97706).copy(alpha = 0.25f)
    val amberGold = Color(0xFFFBBF24)
    val emeraldGlow = Color(0xFF10B981)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

            // --- Top Row: Badges and Hijri Tag ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Moon Phase Tag
                    Box(
                        modifier = Modifier
                            .background(amberGold.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(1.dp, amberGold.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "MOON PHASE",
                            color = amberGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Ayyam al-Bid (White Days) Tag
                    if (moonPhase.isWhiteDay) {
                        Box(
                            modifier = Modifier
                                .background(emeraldGlow.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .border(1.dp, emeraldGlow.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = emeraldGlow, modifier = Modifier.size(10.dp))
                                Text(
                                    text = "AYYĀM AL-BĪḌ (WHITE DAYS)",
                                    color = Color(0xFF6EE7B7),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // Hijri tag & expand toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { expanded = !expanded }
                ) {
                    Text(
                        text = "🌙 $hijriDate",
                        color = Color(0xFFFDE68A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (expanded) "Hide" else "Lunar Cycle",
                        color = Color.Gray,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // --- Middle Row: Glowing Disc + Phase Information ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Radial glowing moon sphere
                Box(
                    modifier = Modifier.size(54.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer gold halo glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.4f), Color.Transparent),
                                center = center,
                                radius = radius * 1.3f
                            ),
                            radius = radius * 1.3f,
                            center = center
                        )

                        // Base illuminated disc
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFBBF24), Color(0xFFD97706)),
                                center = center,
                                radius = radius
                            ),
                            radius = radius,
                            center = center,
                            style = Fill
                        )
                    }

                    // Mini phase icon badge in bottom corner
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                            .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = moonPhase.icon, fontSize = 10.sp)
                    }
                }

                // Phase Title and Metrics
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = moonPhase.phaseName,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = moonPhase.arabicName.split(" ").firstOrNull() ?: "",
                            color = amberGold.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lunar Age: ${moonPhase.ageInDays}d / 29.5d",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(text = "•", color = Color(0xFF475569))
                        Text(
                            text = "${moonPhase.illumination.toInt()}% Illuminated",
                            color = amberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // --- Synodic Cycle Progress Bar ---
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { (moonPhase.ageInDays / 29.53).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = amberGold,
                    trackColor = Color(0xFF1E293B)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "🌑 New Moon (0d)", color = Color(0xFF64748B), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "🌕 Full Moon (~14.8d)", color = amberGold, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Text(text = "🌘 29.5d", color = Color(0xFF64748B), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
            }

            // --- Expandable 8-Phase Visual Track ---
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .background(Color(0xFF020617).copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 8-Milestone Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val milestones = listOf(
                            Triple("🌑", "0d", "new_moon"),
                            Triple("🌒", "3.7d", "waxing_crescent"),
                            Triple("🌓", "7.4d", "first_quarter"),
                            Triple("🌔", "11.1d", "waxing_gibbous"),
                            Triple("🌕", "14.8d", "full_moon"),
                            Triple("🌖", "18.5d", "waning_gibbous"),
                            Triple("🌗", "22.1d", "last_quarter"),
                            Triple("🌘", "25.8d", "waning_crescent")
                        )

                        milestones.forEach { (icon, day, key) ->
                            val isCurrent = key == moonPhase.phaseKey
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isCurrent) amberGold.copy(alpha = 0.2f) else Color.Transparent)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(text = icon, fontSize = 12.sp)
                                Text(
                                    text = day,
                                    color = if (isCurrent) amberGold else Color.Gray,
                                    fontSize = 7.5.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Context Note
                    Text(
                        text = if (moonPhase.islamicSignificance != null) {
                            "✨ ${moonPhase.islamicSignificance}. The Islamic Hijri calendar is strictly lunar, synchronized with visual Hilāl sighting."
                        } else {
                            "The Islamic calendar months begin with the physical or astronomical sighting of the crescent moon (Hilāl), completing in 29 or 30 days."
                        },
                        color = Color(0xFFA7F3D0),
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}