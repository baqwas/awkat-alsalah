package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.data.DayPrayerSchedule
import com.parkcircus.prayerapp.data.PrayerScheduleItem
import com.parkcircus.prayerapp.data.PrayerTimeItem
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeTabulationDialog(
    viewModel: PrayerViewModel,
    lat: Double,
    lng: Double,
    method: Int,
    madhab: Int,
    onDismiss: () -> Unit
) {
    var rangeDaysCount by remember { mutableStateOf(7) } // 7, 14, or 30 days

    // Generate tabulated range dates
    val rangeSchedules = remember(lat, lng, method, madhab, rangeDaysCount) {
        val list = mutableListOf<DayPrayerSchedule>()
        val startCal = Calendar.getInstance()

        for (i in 0 until rangeDaysCount) {
            val curCal = Calendar.getInstance().apply {
                timeInMillis = startCal.timeInMillis
                add(Calendar.DAY_OF_YEAR, i)
            }
            val epochMs = curCal.timeInMillis
            val (gregStr, hijriStr) = viewModel.getDualCalendarDates(epochMs)
            val dayPrayers = viewModel.calculatePrayerSchedule(lat, lng, epochMs, method, madhab)
            
            val shortDateLabel = SimpleDateFormat("EEE, MMM d", Locale.US).format(Date(epochMs))
            list.add(DayPrayerSchedule(shortDateLabel, hijriStr, epochMs, dayPrayers))
        }
        list
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Astronomical Range Tabulation",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Tabulated prayer schedules across consecutive dates using active Jean Meeus solar transit equations.",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )

                // Period Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7 to "7 Days", 14 to "14 Days", 30 to "30 Days (Month)").forEach { (days, label) ->
                        val isSelected = rangeDaysCount == days
                        OutlinedButton(
                            onClick = { rangeDaysCount = days },
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) Color(0x3334D399) else Color.Transparent,
                                contentColor = if (isSelected) Color(0xFF34D399) else Color.Gray
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF34D399) else Color(0x33FFFFFF)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                        ) {
                            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = Color(0x1FFFFFFF), thickness = 1.dp)

                // Tabulated Schedule List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(rangeSchedules) { day ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        day.dateLabel,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        "🌙 ${day.hijriLabel.split(" ").take(2).joinToString(" ")}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFBBF24)
                                    )
                                }

                                Spacer(Modifier.height(6.dp))

                                val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
                                val fajr = day.prayers.find { it.name == "Fajr" }?.timeMs?.let { timeFormat.format(Date(it)) } ?: "--"
                                val dhuhr = day.prayers.find { it.name == "Dhuhr" }?.timeMs?.let { timeFormat.format(Date(it)) } ?: "--"
                                val asr = day.prayers.find { it.name == "Asr" }?.timeMs?.let { timeFormat.format(Date(it)) } ?: "--"
                                val maghrib = day.prayers.find { it.name == "Maghrib" }?.timeMs?.let { timeFormat.format(Date(it)) } ?: "--"
                                val isha = day.prayers.find { it.name == "Isha" }?.timeMs?.let { timeFormat.format(Date(it)) } ?: "--"

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF040814), RoundedCornerShape(4.dp))
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Fajr", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text(fajr, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFA7F3D0), fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Dhuhr", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text(dhuhr, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Asr", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text(asr, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFA7F3D0), fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Maghrib", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text(maghrib, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Isha", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text(isha, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFA7F3D0), fontWeight = FontWeight.Bold)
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
                Text("CLOSE", color = Color(0xFF020617), fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        }
    )
}
