package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.parkcircus.prayerapp.R
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Composable
fun ObligatoryCountdownCard(
    prayers: List<PrayerScheduleItem>,
    currentTimeMs: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier
) {
    // Exclude Sunrise from obligatory prayers for next prayer determination if desired, or include it as transitional
    val upcomingPrayers = remember(prayers, currentTimeMs) {
        prayers.filter { it.timeMs > currentTimeMs }
    }

    val nextPrayer = upcomingPrayers.firstOrNull() ?: prayers.firstOrNull()
    val prevPrayer = remember(prayers, currentTimeMs) {
        prayers.lastOrNull { it.timeMs <= currentTimeMs } ?: prayers.lastOrNull()
    }

    val timeRemainingMs = if (nextPrayer != null) {
        if (nextPrayer.timeMs >= currentTimeMs) nextPrayer.timeMs - currentTimeMs
        else (nextPrayer.timeMs + 24 * 3600 * 1000L) - currentTimeMs
    } else 0L

    val hours = TimeUnit.MILLISECONDS.toHours(timeRemainingMs)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(timeRemainingMs) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(timeRemainingMs) % 60
    val formattedCountdown = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

    val progress = remember(prevPrayer, nextPrayer, currentTimeMs) {
        if (prevPrayer != null && nextPrayer != null && nextPrayer.timeMs > prevPrayer.timeMs) {
            val totalSpan = (nextPrayer.timeMs - prevPrayer.timeMs).toFloat()
            val elapsed = (currentTimeMs - prevPrayer.timeMs).toFloat()
            (elapsed / totalSpan).coerceIn(0f, 1f)
        } else 0.5f
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF064E3B).copy(alpha = 0.6f), Color(0xFF0F172A))
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_next_prayer),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF34D399),
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = nextPrayer?.name ?: "Fajr",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    if (nextPrayer != null) {
                        val prayerTimeFormatted = SimpleDateFormat("hh:mm a", Locale.US).format(Date(nextPrayer.timeMs))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.label_adhan_at),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = prayerTimeFormatted,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Digital Countdown Display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "-$formattedCountdown",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFDE68A)
                    )
                }

                Spacer(Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = Color(0xFF10B981),
                    trackColor = Color(0x3310B981)
                )
            }
        }
    }
}