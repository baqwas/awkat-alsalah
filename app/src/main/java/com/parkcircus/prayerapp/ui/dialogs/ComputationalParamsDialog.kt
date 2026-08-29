package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab

@Composable
fun ComputationalParamsDialog(
    viewModel: PrayerViewModel,
    onDismiss: () -> Unit
) {
    val currentMethod by viewModel.calcMethod.collectAsState()
    val currentMadhab by viewModel.asrMadhab.collectAsState()
    val currentHighLat by viewModel.highLatRule.collectAsState()

    val darkBg = Color(0xFF090F1D)
    val emeraldNeon = Color(0xFF34D399)
    val emeraldAccent = Color(0xFF10B981)
    val amberGold = Color(0xFFFBBF24)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(darkBg)
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = amberGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Computational Parameters",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // =========================================================================
                // 1. ASR JURISTIC MADHAB (Shafiʻi / Standard vs Hanafi) - PROMINENT AT TOP
                // =========================================================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ASR JURISTIC MADHAB (SCHOOL)",
                            color = emeraldAccent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = if (currentMadhab == Madhab.STANDARD) "Shafi'i (1x shadow)" else "Hanafi (2x shadow)",
                            color = amberGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Standard / Shafi'i Option
                        val isStandard = currentMadhab == Madhab.STANDARD
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isStandard) Color(0xFF04281E) else Color(0xFF0F172A))
                                .border(
                                    if (isStandard) 1.5.dp else 1.dp,
                                    if (isStandard) emeraldAccent else Color(0xFF1E293B),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.setMadhab(Madhab.STANDARD) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Standard / Shafiʻi",
                                    color = if (isStandard) emeraldNeon else Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "1x Shadow (Maliki/Hanbali/Ja'fari)",
                                    color = if (isStandard) Color(0xFF6EE7B7) else Color(0xFF64748B),
                                    fontSize = 8.5.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // Hanafi Option
                        val isHanafi = currentMadhab == Madhab.HANAFI
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isHanafi) Color(0xFF04281E) else Color(0xFF0F172A))
                                .border(
                                    if (isHanafi) 1.5.dp else 1.dp,
                                    if (isHanafi) emeraldAccent else Color(0xFF1E293B),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.setMadhab(Madhab.HANAFI) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Hanafi School",
                                    color = if (isHanafi) emeraldNeon else Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "2x Shadow (Later afternoon)",
                                    color = if (isHanafi) Color(0xFF6EE7B7) else Color(0xFF64748B),
                                    fontSize = 8.5.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF1E293B), thickness = 1.dp)

                // =========================================================================
                // 2. HIGH-LATITUDE RULE
                // =========================================================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "HIGH-LATITUDE RULE",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HighLatitudeRule.entries.forEach { rule ->
                            val isSelected = currentHighLat == rule
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF2A2004) else Color(0xFF0F172A))
                                    .border(
                                        1.dp,
                                        if (isSelected) amberGold else Color(0xFF1E293B),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setHighLatitudeRule(rule) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (rule) {
                                        HighLatitudeRule.ANGLE_BASED -> "Angle-Based"
                                        HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> "1/2 Night"
                                        HighLatitudeRule.ONE_SEVENTH -> "1/7th Night"
                                    },
                                    color = if (isSelected) amberGold else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF1E293B), thickness = 1.dp)

                // =========================================================================
                // 3. CALCULATION CONVENTION (All 10 International Conventions)
                // =========================================================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CALCULATION CONVENTION",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    CalculationMethod.entries.forEach { method ->
                        val isSelected = currentMethod == method
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF04281E) else Color(0xFF0F172A))
                                .border(
                                    1.dp,
                                    if (isSelected) emeraldAccent else Color(0xFF1E293B),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    viewModel.setCalculationMethod(method)
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = method.displayName,
                                        color = if (isSelected) emeraldNeon else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF064E3B), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "✓ ACTIVE",
                                                color = emeraldNeon,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = method.description,
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}