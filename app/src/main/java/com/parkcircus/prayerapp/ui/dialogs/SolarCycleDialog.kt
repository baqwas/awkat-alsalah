package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.core.SolarPhaseSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SolarCycleDialog(
    snapshot: SolarPhaseSnapshot,
    onRasadClick: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.WbTwilight, contentDescription = null) },
        title = { Text("Solar cycle", fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(snapshot.phase.label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Solar altitude: ${"%.1f".format(Locale.US, snapshot.solarAltitude)}°")
                Text("Daylight cycle: ${(snapshot.cycleProgress * 100).toInt()}%")
                HorizontalDivider()
                Text("TODAY'S SOLAR MILESTONES", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                snapshot.milestones.forEach { milestone ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(milestone.label, modifier = Modifier.weight(1f), fontSize = 12.sp)
                        Text(
                            "${timeFormat.format(Date(milestone.timeMs))}  ${"%.1f".format(Locale.US, milestone.solarAltitude)}°",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onRasadClick) { Text("Rasad al-Qibla") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}
