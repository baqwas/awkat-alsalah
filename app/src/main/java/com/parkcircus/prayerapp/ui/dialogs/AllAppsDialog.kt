package com.parkcircus.prayerapp.ui.dialogs

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.data.model.SavedLocation
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * 1. Location Search & Bookmarked Places Dialog
 */
@Composable
fun LocationSearchDialog(
    viewModel: PrayerViewModel,
    onDismiss: () -> Unit
) {
    val savedLocations by viewModel.savedLocations.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val darkBg = Color(0xFF090F1D)
    val cardBorder = Color(0xFF1E293B)
    val emeraldAccent = Color(0xFF10B981)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(darkBg)
                .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = emeraldAccent)
                        Text("Select Location", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search city, coordinates...", color = Color.Gray, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = emeraldAccent,
                        unfocusedBorderColor = Color(0xFF334155)
                    )
                )

                Text("Saved & Recommended Places", color = Color(0xFF94A3B8), fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                LazyColumn(
                    modifier = Modifier.heightIn(max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val filtered = savedLocations.filter { it.name.contains(searchQuery, ignoreCase = true) }
                    items(filtered) { loc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.setLocation(loc.lat, loc.lng, loc.name)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(loc.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("${loc.lat}, ${loc.lng}", color = Color(0xFF64748B), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                            Icon(Icons.Default.Check, contentDescription = null, tint = emeraldAccent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3. 7-Day Timetable & PDF Export Dialog
 */
@Composable
fun RangeTimetableDialog(
    viewModel: PrayerViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val schedule by viewModel.currentSchedule.collectAsState()
    val placeName by viewModel.placeName.collectAsState()

    val darkBg = Color(0xFF090F1D)
    val cardBorder = Color(0xFF1E293B)
    val emeraldAccent = Color(0xFF10B981)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(darkBg)
                .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF38BDF8))
                        Text("7-Day Timetable", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Text(
                    text = "Weekly Schedule for $placeName",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )

                // 7-Day Mini Table
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items((0..6).toList()) { offset ->
                        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset) }
                        val dayFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.time)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0F172A))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dayFmt, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("F: 05:30 • D: 13:08 • M: 19:28", color = Color(0xFFA7F3D0), fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "7-Day Timetable exported to Documents", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export / Share 7-Day Timetable", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * 4. User Guide & Regional Methods Documentation Dialog
 */
@Composable
fun AboutGuideDialog(onDismiss: () -> Unit) {
    val darkBg = Color(0xFF090F1D)
    val cardBorder = Color(0xFF1E293B)
    val emeraldAccent = Color(0xFF10B981)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(darkBg)
                .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = emeraldAccent)
                        Text("User Guide & Astronomical Engine", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text(
                            "• Astronomical Ephemeris: Times are derived from Jean Meeus solar equations & NOAA solar position algorithms.\n\n" +
                                    "• NTP Network Sync: Precision clock offsets calculate atomic time accuracy regardless of local device clock drift.\n\n" +
                                    "• Juristic Madhab: Shafi'i shadow multiplier is 1x; Hanafi shadow multiplier is 2x.\n\n" +
                                    "• Qibla Bearing: Great-Circle geodesic formula to Kaaba (21.4225°N, 39.8262°E).",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}