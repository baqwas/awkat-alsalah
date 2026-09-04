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
import com.parkcircus.prayerapp.data.model.PrayerAlertSetting
import com.parkcircus.prayerapp.R
import androidx.compose.ui.res.stringResource
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UNUSED_PARAMETER")
@Composable
fun PrayerAlertsDialog(
    alerts: Map<String, PrayerAlertSetting>,
    onToggle: (String, Boolean) -> Unit,
    onSoundChange: (String, String) -> Unit,
    onToggleAll: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    alertsMutedForToday: Boolean = false,
    onMuteAllForToday: () -> Unit = {},
    onUnmuteAllForToday: () -> Unit = {},
    preAdhanMinutes: Int = 15,
    imsakEnabled: Boolean = false,
    onPreAdhanChange: ((Int) -> Unit)? = null,
    onImsakToggle: ((Boolean) -> Unit)? = null
) {
    val soundOptions = listOf(
        "makkah_adhan" to "Makkah Al-Mukarramah Adhan",
        "madinah_adhan" to "Madinah Al-Munawwarah Adhan",
        "alaqsa_adhan" to "Al-Aqsa Mosque Adhan",
        "gentle_takbeer" to "Gentle Takbeer (Allahu Akbar)",
        "subtle_chime" to "Subtle Crystal Chime",
        "soft_beep" to "Classic Azan Watch Beep",
        "standard_ping" to "Android Heads-Up Tone"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.alerts_title), fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (alertsMutedForToday) {
                    Surface(
                        color = Color(0xFF4C1D2D),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "🔇 ${stringResource(R.string.alerts_muted_until_midnight)}",
                                fontSize = 10.sp,
                                color = Color(0xFFFBCFE8),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onUnmuteAllForToday) {
                                Text(stringResource(R.string.unmute), color = Color(0xFFF9A8D4), fontSize = 10.sp)
                            }
                        }
                    }
                }
                Text(
                    stringResource(R.string.alerts_description),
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
                        Text(stringResource(R.string.enable_all), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onMuteAllForToday,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(stringResource(R.string.mute_all), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                    }
                }

                HorizontalDivider(color = Color(0x1FFFFFFF), thickness = 1.dp)

                listOf("fajr", "dhuhr", "asr", "maghrib", "isha").forEach { prayerId ->
                    val setting = alerts[prayerId] ?: PrayerAlertSetting(
                        prayerId,
                        prayerId.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() },
                        "🕌",
                        true,
                        "makkah_adhan"
                    )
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
                                    Text(setting.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                }
                                Switch(
                                    checked = setting.enabled,
                                    onCheckedChange = { onToggle(prayerId, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF10B981),
                                        checkedTrackColor = Color(0xFF064E3B)
                                    )
                                )
                            }

                            if (setting.enabled) {
                                Spacer(Modifier.height(6.dp))
                                Box {
                                    OutlinedButton(
                                        onClick = { expandedDropdown = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                soundOptions.firstOrNull { it.first == setting.sound || it.first == setting.soundKey }?.second ?: "Default Tone",
                                                fontSize = 11.sp,
                                                color = Color(0xFFA7F3D0)
                                            )
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = expandedDropdown,
                                        onDismissRequest = { expandedDropdown = false }
                                    ) {
                                        soundOptions.forEach { (key, label) ->
                                            DropdownMenuItem(
                                                text = { Text(label, fontSize = 12.sp) },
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text(stringResource(R.string.done), color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}