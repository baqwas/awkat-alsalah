package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.PrayerAlertSetting
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerAlertsDialog(
    alerts: Map<String, PrayerAlertSetting>,
    onToggle: (String, Boolean) -> Unit,
    onSoundChange: (String, String) -> Unit,
    onToggleAll: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val soundOptions = listOf(
        "makkah_adhan" to "Makkah Al-Mukarramah Adhan",
        "madinah_adhan" to "Madinah Al-Munawwarah Adhan",
        "alaqsa_adhan" to "Al-Aqsa Mosque Adhan",
        "gentle_takbeer" to "Gentle Takbeer (Allahu Akbar)",
        "subtle_chime" to "Subtle Crystal Chime",
        "soft_beep" to "Classic Azan Watch Beep",
        "standard_ping" to "Android 14 Heads-Up Tone"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Prayer Alerts & Sounds", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Customize notification triggers, adhan recitations, and quiet tones for daily prayer alarms.",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { onToggleAll(true) },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Enable All", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onToggleAll(false) },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Mute All", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                    }
                }

                HorizontalDivider(color = Color(0x1FFFFFFF), thickness = 1.dp)

                listOf("fajr", "dhuhr", "asr", "maghrib", "isha").forEach { prayerId ->
                    val setting = alerts[prayerId] ?: PrayerAlertSetting(prayerId, prayerId.capitalize(Locale.US), "🕌", true, "makkah_adhan")
                    var expandedDropdown by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (setting.enabled) Color(0xFF0F172A) else Color(0xFF080C16)
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(setting.icon, fontSize = 16.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(setting.prayerName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                        Text(
                                            if (setting.enabled) "Alarm Active" else "Muted",
                                            fontSize = 9.sp,
                                            color = if (setting.enabled) Color(0xFF34D399) else Color.Gray
                                        )
                                    }
                                }

                                Switch(
                                    checked = setting.enabled,
                                    onCheckedChange = { onToggle(prayerId, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF020617),
                                        checkedTrackColor = Color(0xFF34D399),
                                        uncheckedThumbColor = Color.LightGray,
                                        uncheckedTrackColor = Color(0xFF1E293B)
                                    ),
                                    modifier = Modifier.height(24.dp)
                                )
                            }

                            if (setting.enabled) {
                                Spacer(Modifier.height(8.dp))
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { expandedDropdown = true },
                                        modifier = Modifier.fillMaxWidth().height(32.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        val selectedLabel = soundOptions.find { it.first == setting.soundKey }?.second ?: "Makkah Adhan"
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(selectedLabel, fontSize = 10.sp, maxLines = 1, color = Color.White)
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = expandedDropdown,
                                        onDismissRequest = { expandedDropdown = false }
                                    ) {
                                        soundOptions.forEach { (key, label) ->
                                            DropdownMenuItem(
                                                text = { Text(label, fontSize = 11.sp) },
                                                onClick = {
                                                    onSoundChange(prayerId, key)
                                                    expandedDropdown = false
                                                }
                                            )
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
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("SAVE & CLOSE", color = Color(0xFF020617), fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        }
    )
}
