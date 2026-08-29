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
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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

                // Section 1: All 10 Calculation Conventions
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "CALCULATION CONVENTION",
                        color = Color(0xFF64748B),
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
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isSelected) {
                                        Text(
                                            text = "✓ Active",
                                            color = emeraldNeon,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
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

                // Section 2: Asr Juristic Madhab
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ASR JURISTIC MADHAB",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Madhab.entries.forEach { madhab ->
                            val isSelected = currentMadhab == madhab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF04281E) else Color(0xFF0F172A))
                                    .border(
                                        1.dp,
                                        if (isSelected) emeraldAccent else Color(0xFF1E293B),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setMadhab(madhab) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (madhab == Madhab.HANAFI) "Hanafi (2x)" else "Standard (1x)",
                                    color = if (isSelected) emeraldNeon else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Section 3: High-Latitude Rule
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "HIGH-LATITUDE RULE",
                        color = Color(0xFF64748B),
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
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (rule) {
                                        HighLatitudeRule.ANGLE_BASED -> "Angle-Based"
                                        HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> "1/2 Night"
                                        HighLatitudeRule.ONE_SEVENTH -> "1/7th Night"
                                        else -> rule.name
                                    },
                                    color = if (isSelected) amberGold else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}