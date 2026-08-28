package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.PrayerAlertSetting
import java.util.Locale

@Composable
fun PrayerAlertsSummaryCard(
    alerts: Map<String, PrayerAlertSetting>,
    onConfigureClick: () -> Unit
) {
    val enabledCount = alerts.values.count { it.enabled }
    val totalCount = alerts.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "PRAYER ALERTS & SOUNDS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
                OutlinedButton(
                    onClick = onConfigureClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFBBF24))
                ) {
                    Text("Configure", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$enabledCount of $totalCount Prayer Reminders Active",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (enabledCount > 0) Color(0x2234D399) else Color(0x22EF4444)
                ) {
                    Text(
                        if (enabledCount > 0) "ENABLED" else "MUTED",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (enabledCount > 0) Color(0xFF34D399) else Color(0xFFEF4444),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("fajr", "dhuhr", "asr", "maghrib", "isha").forEach { id ->
                    val setting = alerts[id]
                    val isEnabled = setting?.enabled ?: true
                    val soundShort = when (setting?.soundKey) {
                        "makkah_adhan" -> "Makkah"
                        "madinah_adhan" -> "Madinah"
                        "alaqsa_adhan" -> "Aqsa"
                        "gentle_takbeer" -> "Takbeer"
                        "subtle_chime" -> "Chime"
                        "soft_beep" -> "Beep"
                        else -> "Alert"
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isEnabled) Color(0xFF1E293B) else Color(0xFF0A0F1D),
                        border = BorderStroke(
                            1.dp,
                            if (isEnabled) Color(0x3334D399) else Color(0x1FFFFFFF)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(setting?.icon ?: "🕌", fontSize = 12.sp)
                            Text(
                                setting?.prayerName ?: id.capitalize(Locale.US),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isEnabled) Color.White else Color.Gray
                            )
                            Text(
                                if (isEnabled) soundShort else "Off",
                                fontSize = 7.5.sp,
                                color = if (isEnabled) Color(0xFFA7F3D0) else Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}
