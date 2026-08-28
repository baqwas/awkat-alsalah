package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationParametersDialog(
    currentMethod: Int,
    currentMadhab: Int,
    onSaveParameters: (method: Int, madhab: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf(currentMethod) }
    var selectedMadhab by remember { mutableStateOf(currentMadhab) }
    var activeTab by remember { mutableStateOf(0) } // 0: Method, 1: Asr Madhab

    val methods = listOf(
        0 to ("Umm Al-Qura University (Makkah)" to "Fajr: 18.5°, Isha: +90 min (Ramadan: +120 min)"),
        1 to ("Muslim World League (MWL)" to "Fajr: 18°, Isha: 17°"),
        2 to ("Islamic Society of North America (ISNA)" to "Fajr: 15°, Isha: 15°"),
        3 to ("Egyptian General Authority of Survey" to "Fajr: 19.5°, Isha: 17.5°"),
        4 to ("University of Islamic Sciences, Karachi" to "Fajr: 18°, Isha: 18°"),
        5 to ("Union of Islamic Organisations of France (UOIF)" to "Fajr: 12°, Isha: 12°"),
        6 to ("Kuwait Ministry of Awqaf" to "Fajr: 18°, Isha: 17.5°"),
        7 to ("Qatar Ministry of Endowments" to "Fajr: 18°, Isha: +90 min")
    )

    val madhabs = listOf(
        1 to ("Standard (Shafi'i, Maliki, Hanbali)" to "Asr begins when shadow of an object equals its length (1x Shadow)"),
        2 to ("Hanafi" to "Asr begins when shadow of an object equals twice its length (2x Shadow)")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        "Calculation & Asr Parameters",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Text(
                        "Configure Authority & Asr Jurisprudence",
                        fontSize = 10.sp,
                        color = Color(0xFFA7F3D0)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
            ) {
                // Dual Tab Header (Authority vs Asr Madhab)
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color(0xFF0F172A),
                    contentColor = Color(0xFF34D399),
                    divider = {}
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = {
                            Text(
                                "1. Method Authority",
                                fontSize = 11.sp,
                                fontWeight = if (activeTab == 0) FontWeight.Black else FontWeight.Normal,
                                color = if (activeTab == 0) Color(0xFF34D399) else Color.Gray
                            )
                        }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Text(
                                "2. Asr Madhab",
                                fontSize = 11.sp,
                                fontWeight = if (activeTab == 1) FontWeight.Black else FontWeight.Normal,
                                color = if (activeTab == 1) Color(0xFF34D399) else Color.Gray
                            )
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activeTab == 0) {
                        Text(
                            "Select calculation authority for twilight solar depression angles (Fajr/Isha):",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF020617), RoundedCornerShape(8.dp))
                                .padding(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            methods.forEach { (id, pair) ->
                                val (title, detail) = pair
                                val isSelected = selectedMethod == id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedMethod = id },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) Color(0x2234D399) else Color.Transparent,
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399)) else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedMethod = id },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = Color(0xFF34D399),
                                                unselectedColor = Color.Gray
                                            ),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                title,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 11.sp,
                                                color = if (isSelected) Color.White else Color.LightGray
                                            )
                                            Text(detail, fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            "Select Asr shadow jurisprudence. Hanafi calculation starts later when shadow length equals twice the object's height:",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF020617), RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            madhabs.forEach { (id, pair) ->
                                val (title, detail) = pair
                                val isSelected = selectedMadhab == id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedMadhab = id },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color(0x2234D399) else Color.Transparent,
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399)) else androidx.compose.foundation.BorderStroke(1.dp, Color(0x22FFFFFF))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedMadhab = id },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = Color(0xFF34D399),
                                                unselectedColor = Color.Gray
                                            ),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (isSelected) Color(0xFF34D399) else Color.White
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(detail, fontSize = 10.sp, color = Color.LightGray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveParameters(selectedMethod, selectedMadhab)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("APPLY & RECALCULATE", color = Color(0xFF020617), fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray, fontSize = 12.sp)
            }
        }
    )
}
