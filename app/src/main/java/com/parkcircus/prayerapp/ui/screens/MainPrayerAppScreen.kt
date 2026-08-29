package com.parkcircus.prayerapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.parkcircus.prayerapp.data.model.PrayerName
import com.parkcircus.prayerapp.ui.components.DistanceUnit
import com.parkcircus.prayerapp.ui.components.MoonPhaseCard
import com.parkcircus.prayerapp.ui.components.QiblaCompassCard
import com.parkcircus.prayerapp.ui.components.TabulatedHoursCard
import com.parkcircus.prayerapp.ui.components.TabulatedPrayerItemData
import com.parkcircus.prayerapp.ui.dialogs.*
import java.text.SimpleDateFormat
import java.util.*

enum class AppNavTab(val key: String, val title: String, val icon: String) {
    HUB("hub", "HUB", "🕌"),
    ALERTS("alerts", "ALERTS", "🔔"),
    MAP("map", "MAP", "🗺️"),
    RANGE("range", "RANGE", "📅"),
    PARAMS("params", "PARAMS", "⚙️"),
    ABOUT("about", "ABOUT", "ℹ️"),
    JNI("jni", "JNI", "💻")
}

@Composable
fun MainPrayerAppScreen(
    viewModel: PrayerViewModel,
    onOpenCalibrationDialog: () -> Unit = {}
) {
    val currentTime by viewModel.currentTime.collectAsState()
    val ntpOffset by viewModel.ntpOffset.collectAsState()
    val latitude by viewModel.latitude.collectAsState()
    val longitude by viewModel.longitude.collectAsState()
    val placeName by viewModel.placeName.collectAsState()
    val schedule by viewModel.currentSchedule.collectAsState()
    val prayerAlerts by viewModel.prayerAlerts.collectAsState()
    val moonPhase by viewModel.moonPhase.collectAsState()
    val qiblaInfo by viewModel.qiblaInfo.collectAsState()
    val calcMethod by viewModel.calcMethod.collectAsState()
    val asrMadhab by viewModel.asrMadhab.collectAsState()

    var distanceUnit by remember { mutableStateOf(DistanceUnit.KM) }

    val now = remember(currentTime, ntpOffset) { Date(currentTime + ntpOffset) }
    val gregorianDayOfWeek = remember(now) { SimpleDateFormat("EEEE", Locale.US).format(now) }
    val gregorianDateOnly = remember(now) { SimpleDateFormat("d MMMM yyyy", Locale.US).format(now) }
    val hijriDate = "29 Rabiʻ I 1448 AH"

    var activeTab by remember { mutableStateOf(AppNavTab.HUB) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showParamsDialog by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val darkBg = Color(0xFF030712)
    val cardBg = Color(0xFF090F1D)
    val emeraldAccent = Color(0xFF10B981)
    val emeraldNeon = Color(0xFF34D399)
    val amberGold = Color(0xFFFBBF24)

    // Dialog Overlays
    if (showLocationDialog) LocationSearchDialog(viewModel = viewModel, onDismiss = { showLocationDialog = false })
    if (showParamsDialog) ComputationalParamsDialog(viewModel = viewModel, onDismiss = { showParamsDialog = false })
    if (showRangeDialog) RangeTimetableDialog(viewModel = viewModel, onDismiss = { showRangeDialog = false })
    if (showAboutDialog) AboutGuideDialog(onDismiss = { showAboutDialog = false })

    Scaffold(
        containerColor = darkBg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(darkBg)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                // Top Micro-Bar: NTP live status & Time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(emeraldNeon, CircleShape)
                        )
                        Text(
                            text = "NTP Live Sync",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(emeraldNeon, CircleShape)
                        )
                        Text(
                            text = timeFmt.format(now),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // App Brand Title and Top Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "🕌", fontSize = 18.sp)
                            Text(
                                text = "AWKAT ALSALAH",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Text(
                            text = "ISLAMIC PRAYER TIMES",
                            color = emeraldAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { showAboutDialog = true },
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(0xFF1E293B).copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.Info, contentDescription = "Info", tint = emeraldAccent, modifier = Modifier.size(17.dp))
                        }

                        IconButton(
                            onClick = { showParamsDialog = true },
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(0xFF1E293B).copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = amberGold, modifier = Modifier.size(17.dp))
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "RTT: 184ms",
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF070D18))
                    .border(1.dp, Color(0xFF1E293B))
                    .navigationBarsPadding()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppNavTab.entries.forEach { tab ->
                        val isSelected = activeTab == tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    activeTab = tab
                                    when (tab) {
                                        AppNavTab.RANGE -> showRangeDialog = true
                                        AppNavTab.PARAMS -> showParamsDialog = true
                                        AppNavTab.ABOUT -> showAboutDialog = true
                                        AppNavTab.ALERTS -> showParamsDialog = true
                                        AppNavTab.HUB -> {}
                                        AppNavTab.MAP -> {}
                                        AppNavTab.JNI -> {}
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = tab.icon, fontSize = 16.sp)
                            Text(
                                text = tab.title,
                                color = if (isSelected) emeraldNeon else Color(0xFF64748B),
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (activeTab == AppNavTab.MAP) {
            MapScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // =========================================================================
                // 1. NETWORK ALIGNED WATCH (Split Gregorian + Single-line Hijri AH)
                // =========================================================================
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(cardBg)
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Column: Split 2-line Gregorian date
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "NETWORK ALIGNED WATCH",
                                    color = Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.5.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(text = "⌚", fontSize = 14.sp)
                                    Text(
                                        text = gregorianDayOfWeek,
                                        color = Color(0xFFE2E8F0),
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = gregorianDateOnly,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            // Right Column: Single-line Hijri date with AH adjacent
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "🌙 $hijriDate",
                                        color = Color(0xFFFDE68A),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = moonPhase.icon, fontSize = 11.sp)
                                    Text(
                                        text = "${moonPhase.phaseName} (${moonPhase.illumination.toInt()}%)",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.5.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 2. UPCOMING OBLIGATORY TIMER HERO CARD
                // =========================================================================
                schedule?.nextPrayer?.let { next ->
                    item {
                        val nextIcon = when (next.name) {
                            PrayerName.FAJR -> "🌅"
                            PrayerName.SUNRISE -> "☀️"
                            PrayerName.DHUHR -> "🕌"
                            PrayerName.ASR -> "⌛"
                            PrayerName.MAGHRIB -> "🌆"
                            PrayerName.ISHA -> "🌌"
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF041814))
                                .border(1.dp, Color(0xFF065F46), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(modifier = Modifier.width(60.dp))
                                    Text(
                                        text = "UPCOMING OBLIGATORY TIMER",
                                        color = emeraldAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF064E3B), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "NOAA ENGINE",
                                            color = Color(0xFF6EE7B7),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = nextIcon, fontSize = 22.sp)
                                    Text(
                                        text = next.name.displayName,
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                val nowMs = currentTime + ntpOffset
                                val diff = maxOf(0L, next.time.time - nowMs)
                                val totalSec = diff / 1000
                                val hrs = totalSec / 3600
                                val mins = (totalSec % 3600) / 60
                                val secs = totalSec % 60

                                val timerFormatted = if (hrs > 0) {
                                    "in ${hrs}h ${mins}m ${secs}s"
                                } else {
                                    "in ${mins}m ${secs}s"
                                }

                                Text(
                                    text = timerFormatted,
                                    color = emeraldNeon,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // =========================================================================
                // 3. TODAY'S TABULATED HOURS HEADER
                // =========================================================================
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TODAY'S TABULATED HOURS",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "WINDOW DURATION",
                            color = Color(0xFF64748B),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // =========================================================================
                // 4. TABULATED HOURS LIST
                // =========================================================================
                val itemsList = schedule?.items ?: emptyList()
                itemsList.forEachIndexed { index, item ->
                    item {
                        val nextItem = itemsList.getOrNull(index + 1)
                        val nowTime = currentTime + ntpOffset
                        val isPassed = nowTime > (nextItem?.time?.time ?: (item.time.time + 2 * 3600 * 1000))
                        val isActive = nowTime >= item.time.time && (nextItem == null || nowTime < nextItem.time.time)

                        val windowDurationMillis = if (nextItem != null) {
                            nextItem.time.time - item.time.time
                        } else {
                            2 * 3600 * 1000L
                        }
                        val windowHrs = windowDurationMillis / 3600000
                        val windowMins = (windowDurationMillis % 3600000) / 60000
                        val durationStr = "${windowHrs}h ${windowMins}m"

                        val elapsedPercent = if (isActive) {
                            ((nowTime - item.time.time).toFloat() / windowDurationMillis.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        val remainingMillis = maxOf(0L, (nextItem?.time?.time ?: (item.time.time + windowDurationMillis)) - nowTime)
                        val remHrs = remainingMillis / 3600000
                        val remMins = (remainingMillis % 3600000) / 60000
                        val remainingStr = if (remHrs > 0) "${remHrs}h ${remMins}m" else "${remMins}m"

                        val alertSetting = prayerAlerts[item.name.key.lowercase()]
                        val alertEnabled = alertSetting?.enabled ?: true

                        val data = TabulatedPrayerItemData(
                            name = item.name,
                            time = item.time,
                            nextPrayerTime = nextItem?.time,
                            isActive = isActive,
                            isPassed = isPassed,
                            alertEnabled = alertEnabled,
                            windowDurationStr = durationStr,
                            elapsedPercent = elapsedPercent,
                            remainingStr = remainingStr
                        )

                        TabulatedHoursCard(
                            item = data,
                            onToggleAlert = { isEnabled ->
                                viewModel.togglePrayerAlert(item.name.key.lowercase(), enabled = isEnabled)
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // =========================================================================
                // 5. QIBLA PRECISION COMPASS (With True North & Kaaba Needles + KM/MI Toggle)
                // =========================================================================
                item {
                    QiblaCompassCard(
                        qibla = qiblaInfo,
                        distanceUnit = distanceUnit,
                        onUnitToggle = {
                            distanceUnit = if (distanceUnit == DistanceUnit.KM) DistanceUnit.MI else DistanceUnit.KM
                        },
                        onCalibrateClick = onOpenCalibrationDialog
                    )
                }

                // =========================================================================
                // 6. DETAILED MOON PHASE CARD (Fixed Single-Line Layout)
                // =========================================================================
                item {
                    MoonPhaseCard(
                        moonPhase = moonPhase,
                        hijriDate = hijriDate,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // =========================================================================
                // 7. LOCATION BANNER
                // =========================================================================
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .clickable { activeTab = AppNavTab.MAP }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = emeraldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = placeName,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(text = "Change", color = Color(0xFF38BDF8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // =========================================================================
                // 8. ACTIVE STARTING BASIS CARD
                // =========================================================================
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF061120))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .clickable { showParamsDialog = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ACTIVE STARTING BASIS",
                                    color = Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "${calcMethod.displayName} • ${if (asrMadhab == com.parkcircus.prayerapp.data.model.Madhab.STANDARD) "Shafiʻi" else "Hanafi"}",
                                    color = emeraldNeon,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = "Customize", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}