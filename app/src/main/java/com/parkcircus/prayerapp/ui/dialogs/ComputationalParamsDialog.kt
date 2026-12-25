package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComputationalParamsDialog(
    currentMethodId: Int,
    currentMadhabId: Int,
    currentHighLatRuleId: Int = 0,
    onSaveParameters: (Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMethodId by remember { mutableStateOf(currentMethodId) }
    var selectedMadhabId by remember { mutableStateOf(currentMadhabId) }
    var selectedHighLatRuleId by remember { mutableStateOf(currentHighLatRuleId) }

    val methods = listOf(
        CalculationMethod.UMM_AL_QURA to "Umm Al-Qura (Makkah: Fajr 18.5°, Isha +90m)",
        CalculationMethod.MUSLIM_WORLD_LEAGUE to "Muslim World League (Fajr 18°, Isha 17°)",
        CalculationMethod.ISNA to "Islamic Society of North America (Fajr 15°, Isha 15°)",
        CalculationMethod.EGYPTIAN to "Egyptian General Survey (Fajr 19.5°, Isha 17.5°)",
        CalculationMethod.KARACHI to "Univ. of Islamic Sciences Karachi (Fajr 18°, Isha 18°)",
        CalculationMethod.UOIF to "Union of Islamic Org. of France (Fajr 12°, Isha 12°)",
        CalculationMethod.KUWAIT to "Kuwait Ministry of Awqaf (Fajr 18°, Isha 17.5°)",
        CalculationMethod.QATAR to "Qatar Ministry of Endowments (Fajr 18°, Isha +90m)",
        CalculationMethod.TEHRAN to "Institute of Geophysics, University of Tehran (Fajr 17.7°, Isha 14°)",
        CalculationMethod.JAFARI to "Shia Ithna Ashari / Jafari (Fajr 16°, Isha 14°)"
    )

    val madhabs = listOf(
        Madhab.SHAFI to "Standard / Shafi'i, Maliki, Hanbali (Shadow 1x)",
        Madhab.HANAFI to "Hanafi Juristic School (Shadow 2x)"
    )

    val highLatRules = listOf(
        HighLatitudeRule.MIDDLE_OF_NIGHT to "Middle of the Night (Max twilight 1/2 of night)",
        HighLatitudeRule.SEVENTH_OF_NIGHT to "One-Seventh of the Night",
        HighLatitudeRule.ANGLE_BASED to "Angle-Based Ratio Approximation",
        HighLatitudeRule.NONE to "None (Strict Astronomical Horizon)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Tune,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Astronomical Calculation Engine",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Calculation Method Section
                Text(
                    "TWILIGHT CALCULATION AUTHORITY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399),
                    letterSpacing = 1.sp
                )

                methods.forEach { (method, description) ->
                    val isSelected = selectedMethodId == method.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMethodId = method.id },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF064E3B) else Color(0xFF0F172A)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = method.displayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color(0xFF6EE7B7) else Color.White
                                )
                                Text(
                                    text = description,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color(0xFFA7F3D0) else Color.Gray
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0x2234D399), thickness = 1.dp)

                // Madhab Section
                Text(
                    "ASR JURISTIC SHADOW MULTIPLIER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399),
                    letterSpacing = 1.sp
                )

                madhabs.forEach { (madhab, description) ->
                    val isSelected = selectedMadhabId == madhab.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMadhabId = madhab.id },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF064E3B) else Color(0xFF0F172A)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = madhab.displayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color(0xFF6EE7B7) else Color.White
                                )
                                Text(
                                    text = description,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color(0xFFA7F3D0) else Color.Gray
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0x2234D399), thickness = 1.dp)

                // High Latitude Adjustment Rule Section
                Text(
                    "HIGH LATITUDE TWILIGHT RULE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399),
                    letterSpacing = 1.sp
                )

                highLatRules.forEach { (rule, description) ->
                    val isSelected = selectedHighLatRuleId == rule.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedHighLatRuleId = rule.id },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF064E3B) else Color(0xFF0F172A)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.displayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color(0xFF6EE7B7) else Color.White
                                )
                                Text(
                                    text = description,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color(0xFFA7F3D0) else Color.Gray
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveParameters(selectedMethodId, selectedMadhabId, selectedHighLatRuleId)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("Apply & Recalculate", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}