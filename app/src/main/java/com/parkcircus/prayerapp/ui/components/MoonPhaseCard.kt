package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.parkcircus.prayerapp.data.model.MoonPhaseInfo
import java.util.Locale

@Composable
fun MoonPhaseCard(
    moonPhase: MoonPhaseInfo,
    hijriDate: String,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit = {}
) {
    val darkBg = Color(0xFF090F1D)
    val goldAccent = Color(0xFFFBBF24)
    val amberNeon = Color(0xFFFDE68A)
    val emeraldAccent = Color(0xFF34D399)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = darkBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar: MOON PHASE Chip + Hijri Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF1E293B).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .border(0.5.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "MOON PHASE",
                        color = goldAccent,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "🌙 $hijriDate",
                        color = amberNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Lunar Cycle",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Phase Title & Arabic Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = moonPhase.phaseName,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = moonPhase.arabicName,
                    color = goldAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Main Content: Moon Graphic on Left, Details & Illumination on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Lunar Visual Graphic
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticMoonGraphic(
                        illumination = moonPhase.illumination,
                        isWaxing = moonPhase.isWaxing
                    )
                }

                // 2. Lunar Age & Significance
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val formattedAge = String.format(Locale.US, "%.1f", moonPhase.ageInDays)
                    Text(
                        text = "Lunar Age: ${formattedAge}d / 29.5d",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )

                    if (moonPhase.isWhiteDay) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = goldAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "White Day (Ayyam al-Beed)",
                                color = goldAccent,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (moonPhase.islamicSignificance != null) {
                        Text(
                            text = moonPhase.islamicSignificance,
                            color = emeraldAccent,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // 3. Illumination Percentage Badge (Fixed Width, No Line Breaking)
                Box(
                    modifier = Modifier
                        .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${moonPhase.illumination.toInt()}%",
                            color = goldAccent,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Illuminated",
                            color = Color(0xFF94A3B8),
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Synodic Cycle Progress Track Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val progress = (moonPhase.ageInDays / 29.53).toFloat().coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = goldAccent,
                    trackColor = Color(0xFF1E293B)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("🌑 New Moon (0d)", color = Color(0xFF64748B), fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
                    Text("🌕 Full Moon (~14.8d)", color = amberNeon, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text("🌘 29.5d", color = Color(0xFF64748B), fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
private fun RealisticMoonGraphic(
    illumination: Double,
    isWaxing: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Dark sky disc
        drawCircle(
            color = Color(0xFF0F172A),
            radius = radius,
            center = center
        )

        // Illuminated golden fraction
        val illumFrac = (illumination / 100.0).toFloat().coerceIn(0.15f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFBBF24), Color(0xFFD97706)),
                center = center,
                radius = radius
            ),
            radius = radius * illumFrac,
            center = center
        )
    }
}