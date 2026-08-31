package com.parkcircus.prayerapp.ui.dialogs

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.DayPrayerSchedule
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.ui.components.TabulatedHoursCard
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeTabulationDialog(
    viewModel: PrayerViewModel,
    lat: Double,
    lng: Double,
    method: Any,
    madhab: Any,
    onDismiss: () -> Unit
) {
    var rangeDaysCount by remember { mutableStateOf(7) }

    val calcMethodInt = when (method) {
        is CalculationMethod -> method.id
        is Int -> method
        else -> 0
    }

    val madhabInt = when (madhab) {
        is Madhab -> madhab.id
        is Int -> madhab
        else -> 1
    }

    val rangeSchedules = remember(lat, lng, calcMethodInt, madhabInt, rangeDaysCount) {
        val list = mutableListOf<DayPrayerSchedule>()
        val startCal = Calendar.getInstance()

        for (i in 0 until rangeDaysCount) {
            val curCal = Calendar.getInstance().apply {
                timeInMillis = startCal.timeInMillis
                add(Calendar.DAY_OF_YEAR, i)
            }
            val epochMs = curCal.timeInMillis
            val (gregStr, hijriStr) = viewModel.getDualCalendarDates(epochMs)
            val dayPrayers = viewModel.calculatePrayerSchedule(lat, lng, epochMs, calcMethodInt, madhabInt)

            val shortDateLabel = SimpleDateFormat("EEE, MMM d", Locale.US).format(Date(epochMs))
            list.add(DayPrayerSchedule(dateLabel = shortDateLabel, hijriLabel = hijriStr, prayers = dayPrayers, epochMs = epochMs))
        }
        list
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Multi-Day Schedule Tabulation", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Text("Continuous Astrological Ephemeris", fontSize = 10.sp, color = Color(0xFFA7F3D0))
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Time Horizon:", fontSize = 11.sp, color = Color.LightGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(7, 14, 30).forEach { days ->
                            FilterChip(
                                selected = rangeDaysCount == days,
                                onClick = { rangeDaysCount = days },
                                label = { Text("${days}d", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF10B981),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0x2234D399), thickness = 1.dp)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rangeSchedules) { daySchedule ->
                        TabulatedHoursCard(
                            daySchedule = daySchedule,
                            currentTimeMs = System.currentTimeMillis()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("Close Tabulation", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0D1424),
        shape = RoundedCornerShape(16.dp)
    )
}