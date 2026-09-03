package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*
import com.parkcircus.prayerapp.ui.theme.AwkatVisualTokens
import com.parkcircus.prayerapp.R
import androidx.compose.ui.res.stringResource
import com.parkcircus.prayerapp.power.BatterySnapshot

@Composable
fun NtpSyncHeaderCard(
    modifier: Modifier = Modifier,
    currentTimeMs: Long = System.currentTimeMillis(),
    gregorianDate: String = "",
    hijriDate: String = "",
    battery: BatterySnapshot = BatterySnapshot(),
    lowPowerEnabled: Boolean = false,
    onBatteryClick: () -> Unit = {}
) {
    val timeFormatted = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(currentTimeMs))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AwkatVisualTokens.shape(14.dp),
        colors = AwkatVisualTokens.cardColors(),
        border = AwkatVisualTokens.cardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = timeFormatted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = if (gregorianDate.isNotEmpty()) "$gregorianDate | $hijriDate"
                        else stringResource(R.string.label_astronomical_time),
                        fontSize = 11.sp,
                        color = Color(0xFFA7F3D0)
                    )
                }

                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = stringResource(R.string.label_sync_ntp),
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(20.dp)
                )
            }
            Surface(
                onClick = onBatteryClick,
                color = when {
                    battery.isCharging -> Color(0xFF164E63)
                    battery.isLow -> Color(0xFF7F1D1D)
                    lowPowerEnabled -> Color(0xFF064E3B)
                    else -> Color(0xFF172033)
                },
                shape = AwkatVisualTokens.shape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.BatterySaver,
                        contentDescription = null,
                        tint = if (battery.isLow) Color(0xFFFCA5A5) else Color(0xFF6EE7B7),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            battery.isCharging -> "⚡ Charging • ${battery.percent}%"
                            battery.isLow -> "⚠ ${battery.percent}% • Low battery"
                            lowPowerEnabled -> "🍃 Low Power • ${formatBatteryMinutes(battery.lowPowerMinutes)}"
                            else -> "${battery.percent}% • ${formatBatteryMinutes(battery.remainingMinutes)}"
                        },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
    }
}

private fun formatBatteryMinutes(minutes: Int): String = "~${minutes / 60}h ${minutes % 60}m"
