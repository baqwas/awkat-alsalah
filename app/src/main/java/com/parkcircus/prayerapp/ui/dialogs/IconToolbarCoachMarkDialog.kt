package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.R
import androidx.compose.ui.res.stringResource

@Composable
fun IconToolbarCoachMarkDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.coachmark_title),
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(
                    text = stringResource(R.string.coachmark_intro),
                    color = Color(0xFFB8C4D8),
                    fontSize = 12.sp
                )
                CoachMarkItem("⌂", stringResource(R.string.tooltip_dashboard))
                CoachMarkItem("▣", stringResource(R.string.tooltip_fiqh_guide))
                CoachMarkItem("⌖", stringResource(R.string.tooltip_map_location))
                CoachMarkItem("↻", stringResource(R.string.tooltip_sync_clock))
                CoachMarkItem("☼", stringResource(R.string.tooltip_solar_cycle))
                CoachMarkItem("⚙", stringResource(R.string.tooltip_calculation_parameters))
                CoachMarkItem("ⓘ", stringResource(R.string.tooltip_app_information))
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.coachmark_hint),
                    color = Color(0xFF8FA9C6),
                    fontSize = 10.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.coachmark_got_it), color = Color(0xFF34D399))
            }
        }
    )
}

@Composable
private fun CoachMarkItem(icon: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, color = Color(0xFF67E8F9), fontSize = 18.sp)
        Spacer(Modifier.width(10.dp))
        Text(description, color = Color.White, fontSize = 11.sp)
    }
}
