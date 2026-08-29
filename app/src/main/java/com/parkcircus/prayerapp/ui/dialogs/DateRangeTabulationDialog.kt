package com.parkcircus.prayerapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.core.HijriCalendarEngine
import com.parkcircus.prayerapp.core.MeeusSolarEphemeris
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DateRangeTabulationDialog(
    viewModel: PrayerViewModel,
    lat: Double,
    lng: Double,
    method: Int,
    madhab: Int,
    onDismiss: () -> Unit
) {
    var rangeDays by remember { mutableIntStateOf(7) } // 7, 14, 30 days

    val timetableData = remember(rangeDays, lat, lng, method, madhab) {
        val list = mutableListOf<DayTimetable>()
        val cal = Calendar.getInstance()
        for (i in 0 until rangeDays) {
            val epoch = cal.timeInMillis
            val dateLabel = SimpleDateFormat("EEE, MMM d", Locale.US).format(cal.time)
            val hijri = HijriCalendarEngine.getDualCalendarDates(epoch).second
            val prayers = MeeusSolarEphemeris.calculate(lat, lng, epoch, method, madhab)
            list.add(DayTimetable(dateLabel, hijri, prayers.associate { it.name.displayName to it.timeFormatted }))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Astronomical Range Timetable",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Range Selector (7 Days / 14 Days / 30 Days)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7 to "7 Days", 14 to "14 Days", 30 to "30 Days (Ramadan)").forEach { (days, label) ->
                        val isSelected = rangeDays == days
                        Button(
                            onClick = { rangeDays = days },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) Color(0xFF10B981) else Color(0xFF1E293B)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(timetableData) { day ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(day.dateLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                    Text(day.hijriDate, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = Color(0xFFFBBF24))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha").forEach { pName ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(pName, fontSize = 9.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                            Text(
                                                day.prayerTimes[pName] ?: "-",
                                                fontSize = 9.5.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}

data class DayTimetable(
    val dateLabel: String,
    val hijriDate: String,
    val prayerTimes: Map<String, String>
)