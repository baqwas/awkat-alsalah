package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.data.PrayerScheduleItem
import com.parkcircus.prayerapp.data.PrayerTimeItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrayerRowItem(prayer: PrayerTimeItem, currentTime: Long) {
    val prayerTimeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date(prayer.timeMs))
    val isPassed = currentTime > prayer.timeMs

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPassed) Color(0xFF1E293B) else Color(0xFF0F172A)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(prayer.icon, fontSize = 18.sp)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = prayer.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isPassed) Color.Gray else Color.White
                )
            }
            Text(
                text = prayerTimeStr,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = if (isPassed) Color.Gray else Color(0xFF34D399)
            )
        }
    }
}
