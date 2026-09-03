package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.power.BatterySnapshot
import kotlin.math.max

@Composable
fun PowerIntelligenceDialog(
    snapshot: BatterySnapshot,
    lowPowerEnabled: Boolean,
    autoDisableOnCharging: Boolean,
    onLowPowerChanged: (Boolean) -> Unit,
    onAutoDisableChanged: (Boolean) -> Unit,
    onCalculationParameters: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Power & Battery Intelligence", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Estimated remaining: ${formatMinutes(if (lowPowerEnabled) snapshot.lowPowerMinutes else snapshot.standardMinutes)}",
                    fontWeight = FontWeight.Bold
                )
                Text("+${formatMinutes(snapshot.extensionMinutes)} extended in Low Power Mode", color = Color(0xFF059669))
                Text("Battery: ${snapshot.percent}%${if (snapshot.isCharging) " • Charging" else ""}", fontSize = 12.sp)
                HorizontalDivider()
                Text("Task guidance", fontWeight = FontWeight.Bold)
                Guidance("🟢", "Safe / Recommended", "Prayer schedules, Hijri calendar, offline Qibla, Quran reading")
                Guidance("🟡", "Caution", "Live GPS, animated solar curves, audio Adhan previews")
                Guidance("🔴", "Recommend Deferring", "City database downloads, 30-day exports, continuous audio")
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Low Power Mode")
                    Switch(checked = lowPowerEnabled, onCheckedChange = onLowPowerChanged)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Auto-disable on charging")
                    Switch(checked = autoDisableOnCharging, onCheckedChange = onAutoDisableChanged)
                }
                TextButton(onClick = onCalculationParameters) { Text("Calculation parameters") }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun Guidance(icon: String, title: String, details: String) {
    Column {
        Text("$icon $title", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(details, fontSize = 11.sp, color = Color.Gray)
    }
}

private fun formatMinutes(minutes: Int): String {
    val safe = max(0, minutes)
    return "~${safe / 60}h ${safe % 60}m"
}
