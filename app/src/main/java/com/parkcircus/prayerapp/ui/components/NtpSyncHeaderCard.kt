package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.core.IslamicGreeting
import com.parkcircus.prayerapp.power.BatterySnapshot
import com.parkcircus.prayerapp.ui.theme.AwkatVisualTokens
import com.parkcircus.prayerapp.ui.theme.AwkatTooltip
import com.parkcircus.prayerapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun NtpSyncHeaderCard(
    modifier: Modifier = Modifier,
    currentTimeMs: Long = System.currentTimeMillis(),
    gregorianDate: String = "",
    hijriDate: String = "",
    ntpStatus: String = "Synced",
    ntpOffsetMs: Long = 0L,
    greeting: IslamicGreeting? = null,
    onGreetingClick: () -> Unit = {},
    alertsMutedForToday: Boolean = false,
    onMuteAllClick: () -> Unit = {},
    battery: BatterySnapshot = BatterySnapshot(),
    lowPowerEnabled: Boolean = false,
    onBatteryClick: () -> Unit = {}
) {
    val appLocale = LocalConfiguration.current.locales[0]
    val timeFormatted = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(currentTimeMs))
    val moon = calculateMoonPhase(currentTimeMs)
    val moonName = when (appLocale.language.lowercase(Locale.ROOT)) {
        "ar" -> moon.arabicName
        "de" -> when (moon.phaseName) {
            "New Moon" -> "Neumond"
            "Waxing Crescent" -> "Zunehmende Sichel"
            "First Quarter" -> "Erstes Viertel"
            "Waxing Gibbous" -> "Zunehmender Mond"
            "Full Moon" -> "Vollmond"
            "Waning Gibbous" -> "Abnehmender Mond"
            "Last Quarter" -> "Letztes Viertel"
            else -> "Abnehmende Sichel"
        }
        "es" -> when (moon.phaseName) {
            "New Moon" -> "Luna nueva"
            "Waxing Crescent" -> "Creciente"
            "First Quarter" -> "Cuarto creciente"
            "Waxing Gibbous" -> "Gibosa creciente"
            "Full Moon" -> "Luna llena"
            "Waning Gibbous" -> "Gibosa menguante"
            "Last Quarter" -> "Cuarto menguante"
            else -> "Menguante"
        }
        else -> moon.phaseName
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (greeting != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AwkatTooltip(stringResource(R.string.tooltip_greeting)) {
                    Surface(
                        modifier = Modifier.weight(1f).clickable(onClick = onGreetingClick),
                        color = Color(0xFF123B3B),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${greeting.icon} ${greeting.localized(appLocale)}",
                            color = Color(0xFFD1FAE5),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
                AwkatTooltip(
                    if (alertsMutedForToday) stringResource(R.string.tooltip_unmute_alerts)
                    else stringResource(R.string.tooltip_mute_alerts)
                ) {
                    Surface(
                        modifier = Modifier.clickable(onClick = onMuteAllClick),
                        color = if (alertsMutedForToday) Color(0xFF7F1D1D) else Color(0xFF172235),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (alertsMutedForToday) {
                                "🔇 ${stringResource(R.string.muted_today)}"
                            } else {
                                "🔔 ${stringResource(R.string.mute_all)}"
                            },
                            color = if (alertsMutedForToday) Color(0xFFFECACA) else Color(0xFFFCA5A5),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                        )
                    }
                }
                val powerTint = when {
                    lowPowerEnabled -> Color(0xFF34D399)
                    battery.isLow -> Color(0xFFF87171)
                    battery.isCharging -> Color(0xFFFBBF24)
                    else -> Color(0xFF6EE7B7)
                }
                AwkatTooltip(stringResource(R.string.tooltip_battery_status)) {
                    Surface(
                        modifier = Modifier.size(34.dp).clickable(onClick = onBatteryClick),
                        color = powerTint.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BatterySaver,
                            contentDescription = stringResource(R.string.battery_saver),
                            tint = powerTint,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = AwkatVisualTokens.shape(14.dp),
            colors = AwkatVisualTokens.cardColors(),
            border = AwkatVisualTokens.cardBorder()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(8.dp).background(Color(0xFF34D399), CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.label_network_clock), color = Color(0xFFB7D1E7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$ntpStatus ${if (ntpOffsetMs != 0L) "(${if (ntpOffsetMs > 0) "+" else ""}$ntpOffsetMs ms)" else ""}",
                            color = Color(0xFF6EE7B7),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(timeFormatted, color = Color(0xFF8FA9C6), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    }
                }

                Surface(color = Color(0xFF0B132B), shape = RoundedCornerShape(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("NETWORK ALIGNED WATCH", color = Color(0xFF71869F), fontSize = 9.sp, fontWeight = FontWeight.Black)
                            Text(gregorianDate, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(hijriDate, color = Color(0xFFFFC857), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = stringResource(
                                    R.string.moon_summary,
                                    moon.icon,
                                    moonName,
                                    moon.illumination.roundToInt()
                                ),
                                color = Color(0xFFB8C4D8),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

            }
        }
    }
}
