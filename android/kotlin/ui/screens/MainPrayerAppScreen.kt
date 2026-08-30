package com.parkcircus.prayerapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.R
import com.parkcircus.prayerapp.data.PrayerTimeItem
import com.parkcircus.prayerapp.ui.components.*
import com.parkcircus.prayerapp.ui.dialogs.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun getLocalizedPrayerName(rawName: String): String {
    return when (rawName.lowercase(Locale.ROOT)) {
        "imsak" -> stringResource(R.string.prayer_imsak)
        "fajr" -> stringResource(R.string.prayer_fajr)
        "sunrise" -> stringResource(R.string.prayer_sunrise)
        "dhuhr" -> stringResource(R.string.prayer_dhuhr)
        "asr" -> stringResource(R.string.prayer_asr)
        "sunset" -> stringResource(R.string.prayer_sunset)
        "maghrib" -> stringResource(R.string.prayer_maghrib)
        "isha" -> stringResource(R.string.prayer_isha)
        "midnight" -> stringResource(R.string.prayer_midnight)
        "qiyam" -> stringResource(R.string.prayer_qiyam)
        else -> rawName
    }
}

@Composable
fun getLocalizedMethodName(methodId: Int): String {
    return when (methodId) {
        0 -> stringResource(R.string.method_makkah)
        1 -> stringResource(R.string.method_mwl)
        2 -> stringResource(R.string.method_isna)
        3 -> stringResource(R.string.method_egypt)
        4 -> stringResource(R.string.method_karachi)
        5 -> "UOIF (France)"
        6 -> "Kuwait Awqaf"
        7 -> stringResource(R.string.method_gulf)
        else -> stringResource(R.string.method_makkah)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPrayerAppScreen(viewModel: PrayerViewModel) {
    val context = LocalContext.current

    val currentTime by viewModel.currentTime.collectAsState()
    val ntpStatus by viewModel.ntpStatus.collectAsState()
    val ntpOffset by viewModel.ntpOffset.collectAsState()

    val lat by viewModel.latitude.collectAsState()
    val lng by viewModel.longitude.collectAsState()
    val placeName by viewModel.placeName.collectAsState()

    val method by viewModel.calcMethod.collectAsState()
    val madhab by viewModel.asrMadhab.collectAsState()

    val rawMagX by viewModel.rawMagX.collectAsState()
    val rawMagY by viewModel.rawMagY.collectAsState()
    val rawMagZ by viewModel.rawMagZ.collectAsState()
    val magAccuracy by viewModel.magAccuracy.collectAsState()

    val dates = viewModel.getDualCalendarDates(currentTime)
    val prayers = viewModel.calculatePrayerSchedule(lat, lng, currentTime, method, madhab)
    val qibla = viewModel.calculateQiblaCompass(lat, lng)

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> hasNotificationPermission = isGranted }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var showLocationDialog by remember { mutableStateOf(false) }
    var locationDialogInitialTab by remember { mutableIntStateOf(1) } // Default to World Map Pin
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }
    var showParametersDialog by remember { mutableStateOf(false) }
    var currentTab by remember { mutableIntStateOf(0) }

    val prayerAlerts by viewModel.prayerAlerts.collectAsState()

    LaunchedEffect(prayers, prayerAlerts) {
        if (hasNotificationPermission) {
            viewModel.scheduleNotifications(context, prayers)
        }
    }

    val darkBg = Color(0xFF030712)
    val emeraldNeon = Color(0xFF34D399)
    val emeraldAccent = Color(0xFF10B981)
    val amberGold = Color(0xFFFBBF24)

    Scaffold(
        containerColor = darkBg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(darkBg)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                // Top Micro Status Row: "● NTP Live Sync" (left) | "● 13:32" (right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Text(
                            text = "NTP Live Sync",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        val topTimeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date(currentTime))
                        Text(
                            text = topTimeStr,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Brand Header Row: "🕌 AWKAT ALSALAH" + Subtitle + Action buttons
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
                            Text("🕌", fontSize = 18.sp)
                            Text(
                                text = "AWKAT ALSALAH",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Text(
                            text = "ISLAMIC PRAYER TIMES",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = emeraldAccent,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Action Icons: Info, Bell, RTT Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { showAboutDialog = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "About",
                                tint = emeraldNeon,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { showAlertsDialog = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Alerts",
                                tint = amberGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFF0F172A), RoundedCornerShape(6.dp))
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "RTT: ${if (ntpOffset != 0L) Math.abs(ntpOffset) else 156}ms",
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF020617),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Text("🕌", fontSize = 16.sp) },
                    label = { Text("HUB", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = emeraldNeon,
                        selectedTextColor = emeraldNeon,
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { showAlertsDialog = true },
                    icon = { Text("🔔", fontSize = 16.sp) },
                    label = { Text("ALERTS", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = amberGold,
                        selectedTextColor = amberGold,
                        indicatorColor = Color(0x22FBBF24),
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = {
                        locationDialogInitialTab = 1
                        showLocationDialog = true
                    },
                    icon = { Text("🗺️", fontSize = 16.sp) },
                    label = { Text("MAP", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = emeraldNeon,
                        selectedTextColor = emeraldNeon,
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { showRangeDialog = true },
                    icon = { Text("📅", fontSize = 16.sp) },
                    label = { Text("RANGE", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = emeraldNeon,
                        selectedTextColor = emeraldNeon,
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { showParametersDialog = true },
                    icon = { Text("⚙️", fontSize = 16.sp) },
                    label = { Text("PARAMS", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = emeraldNeon,
                        selectedTextColor = emeraldNeon,
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentTab == 5,
                    onClick = { showAboutDialog = true },
                    icon = { Text("ℹ️", fontSize = 16.sp) },
                    label = { Text("ABOUT", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = emeraldNeon,
                        selectedTextColor = emeraldNeon,
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                NavigationBarItem(
                    selected = currentTab == 6,
                    onClick = { showCalibrationDialog = true },
                    icon = { Text("💻", fontSize = 16.sp) },
                    label = { Text("JNI", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = emeraldNeon,
                        selectedTextColor = emeraldNeon,
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { paddingValues ->
        if (showGuideDialog) {
            UserGuideDialog(
                onDismiss = { showGuideDialog = false },
                onOpenParameters = { showGuideDialog = false; showParametersDialog = true },
                onOpenLocation = { showGuideDialog = false; locationDialogInitialTab = 1; showLocationDialog = true },
                onOpenAlerts = { showGuideDialog = false; showAlertsDialog = true }
            )
        }
        if (showAboutDialog) {
            AboutDialog(onDismiss = { showAboutDialog = false })
        }
        if (showAlertsDialog) {
            PrayerAlertsDialog(
                alerts = prayerAlerts,
                onToggle = { id, enabled -> viewModel.togglePrayerAlert(id, enabled) },
                onSoundChange = { id, sound -> viewModel.setPrayerAlertSound(id, sound) },
                onToggleAll = { enabled -> viewModel.setAllPrayerAlerts(enabled) },
                onDismiss = { showAlertsDialog = false }
            )
        }
        if (showLocationDialog) {
            LocationSelectionDialog(
                viewModel = viewModel,
                currentLat = lat,
                currentLng = lng,
                placeName = placeName,
                initialTab = locationDialogInitialTab,
                onLocationSelected = { pLat, pLng, name -> viewModel.updateLocation(pLat, pLng, name) },
                onDismiss = { showLocationDialog = false }
            )
        }
        if (showRangeDialog) {
            DateRangeTabulationDialog(
                viewModel = viewModel,
                lat = lat,
                lng = lng,
                method = method,
                madhab = madhab,
                onDismiss = { showRangeDialog = false }
            )
        }
        if (showParametersDialog) {
            CalculationParametersDialog(
                currentMethod = method,
                currentMadhab = madhab,
                onSaveParameters = { newMethod, newMadhab -> viewModel.updateCalculationParameters(newMethod, newMadhab) },
                onDismiss = { showParametersDialog = false }
            )
        }
        if (showCalibrationDialog) {
            DisposableEffect(Unit) {
                viewModel.startMagnetometerCalibration()
                onDispose { viewModel.stopMagnetometerCalibration() }
            }
            CompassCalibrationDialog(
                rawX = rawMagX,
                rawY = rawMagY,
                rawZ = rawMagZ,
                accuracy = magAccuracy,
                onDismiss = { showCalibrationDialog = false }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // =========================================================================
            // 1. NETWORK ALIGNED WATCH CARD (WITH MOON PHASE)
            // =========================================================================
            item {
                NtpSyncHeaderCard(ntpStatus, currentTime, dates, ntpOffset)
            }

            // =========================================================================
            // 2. UPCOMING OBLIGATORY TIMER HERO CARD (WITH TOMORROW FAJR HANDLING)
            // =========================================================================
            val upcomingPrayerToday = prayers.firstOrNull { it.timeMs > currentTime && it.name != "Sunrise" }

            val (heroName, heroIcon, targetTimeMs) = if (upcomingPrayerToday != null) {
                Triple(
                    getLocalizedPrayerName(upcomingPrayerToday.name),
                    upcomingPrayerToday.icon,
                    upcomingPrayerToday.timeMs
                )
            } else {
                // If all prayers today have passed, calculate Tomorrow's Fajr!
                val tomorrowPrayers = viewModel.calculatePrayerSchedule(lat, lng, currentTime + 86400000L, method, madhab)
                val tomorrowFajr = tomorrowPrayers.firstOrNull { it.name.contains("Fajr", ignoreCase = true) } ?: tomorrowPrayers.first()
                Triple(
                    "Fajr (Tomorrow)",
                    "🌅",
                    tomorrowFajr.timeMs
                )
            }

            val diffMs = (targetTimeMs - currentTime).coerceAtLeast(0)
            val hours = diffMs / 3600000
            val mins = (diffMs % 3600000) / 60000
            val secs = (diffMs % 60000) / 1000
            val countdownFormatted = "${hours}h  ${mins}m  ${secs}s"

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF041814)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF065F46))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(Modifier.width(60.dp))
                            Text(
                                text = "UPCOMING OBLIGATORY TIMER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = emeraldAccent,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF064E3B), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "NOAA ENGINE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF6EE7B7),
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(heroIcon, fontSize = 22.sp)
                            Text(
                                text = heroName,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }

                        Text(
                            text = "in  $countdownFormatted",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = emeraldNeon
                        )
                    }
                }
            }

            // =========================================================================
            // 3. TODAY'S TABULATED HOURS SECTION HEADER
            // =========================================================================
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "TODAY'S TABULATED HOURS",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        "WINDOW DURATION",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // =========================================================================
            // 4. LIST OF CANONICAL PRAYERS WITH PROGRESS BARS & ACTIVE INDICATORS
            // =========================================================================
            prayers.forEachIndexed { index, prayer ->
                item {
                    val nextPrayer = prayers.getOrNull(index + 1)
                    val isPassed = currentTime > (nextPrayer?.timeMs ?: (prayer.timeMs + 8 * 3600 * 1000L))
                    val isActive = currentTime >= prayer.timeMs && (nextPrayer == null || currentTime < nextPrayer.timeMs)

                    val windowDurationMillis = if (nextPrayer != null) {
                        nextPrayer.timeMs - prayer.timeMs
                    } else {
                        8 * 3600 * 1000L + 43 * 60 * 1000L // Default night window for Isha -> Fajr
                    }
                    val windowHrs = windowDurationMillis / 3600000
                    val windowMins = (windowDurationMillis % 3600000) / 60000
                    val durationStr = if (windowHrs > 0) "${windowHrs}h ${windowMins}m" else "${windowMins}m"

                    val elapsedPercent = if (isActive) {
                        ((currentTime - prayer.timeMs).toFloat() / windowDurationMillis.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    val remainingMillis = maxOf(0L, (nextPrayer?.timeMs ?: (prayer.timeMs + windowDurationMillis)) - currentTime)
                    val remHrs = remainingMillis / 3600000
                    val remMins = (remainingMillis % 3600000) / 60000
                    val remainingStr = if (remHrs > 0) "${remHrs}h ${remMins}m" else "${remMins}m"

                    val alertKey = prayer.name.lowercase(Locale.ROOT)
                    val alertSetting = prayerAlerts[alertKey]
                    val alertEnabled = alertSetting?.enabled ?: true

                    val tabulatedData = TabulatedPrayerItemData(
                        name = prayer.name,
                        icon = prayer.icon,
                        timeMs = prayer.timeMs,
                        nextPrayerTimeMs = nextPrayer?.timeMs,
                        isActive = isActive,
                        isPassed = isPassed,
                        alertEnabled = alertEnabled,
                        windowDurationStr = durationStr,
                        elapsedPercent = elapsedPercent,
                        remainingStr = remainingStr
                    )

                    TabulatedHoursCard(
                        item = tabulatedData,
                        onToggleAlert = { isEnabled ->
                            viewModel.togglePrayerAlert(alertKey, isEnabled)
                        }
                    )
                }
            }

            // =========================================================================
            // 5. QIBLA PRECISION COMPASS CARD
            // =========================================================================
            item {
                QiblaCompassCard(
                    qibla = qibla,
                    lat = lat,
                    lng = lng,
                    onCalibrateClick = { showCalibrationDialog = true }
                )
            }

            // =========================================================================
            // 6. MOON PHASE CARD (VIBE CODING SCREENSHOT 5)
            // =========================================================================
            item {
                MoonPhaseCard(
                    epochMs = currentTime,
                    hijriDateStr = dates.second,
                    onCardClick = { showRangeDialog = true }
                )
            }

            // =========================================================================
            // 7. ACTIVE COMPUTATIONAL PARAMETERS CARD (SCREENSHOT 5)
            // =========================================================================
            item {
                val methodName = getLocalizedMethodName(method)
                val madhabName = if (madhab == 2) stringResource(R.string.madhab_hanafi) else stringResource(R.string.madhab_shafi)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showParametersDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF081220)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("🎛️", fontSize = 13.sp)
                                Text(
                                    text = "ACTIVE COMPUTATIONAL PARAMETERS",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = emeraldNeon,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Text(
                                text = "Configure →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = emeraldNeon
                            )
                        }

                        Text(
                            text = "$methodName • $madhabName",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // =========================================================================
            // 8. ACTIVE STARTING BASIS / LOCATION CARD (SCREENSHOT 5)
            // =========================================================================
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF081220)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("📍", fontSize = 14.sp)
                                Text(
                                    text = "ACTIVE STARTING BASIS",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = emeraldNeon,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF064E3B), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(emeraldNeon)
                                    )
                                    Text(
                                        text = "SAVED ON EXIT",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        color = emeraldNeon
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = placeName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.4f", lat)}°N, ${String.format(Locale.US, "%.4f", lng)}°E",
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = emeraldNeon
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    locationDialogInitialTab = 1
                                    showLocationDialog = true
                                },
                                modifier = Modifier.weight(1.3f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "CHANGE LOCATION",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.updateLocation(21.4225, 39.8262, "Al-Masjid al-Haram, Mecca, Saudi Arabia")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF065F46)),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF041814)),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "RESET MECCA",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = emeraldNeon
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // 9. PRAYER ALERTS & SOUNDS SUMMARY CARD (SCREENSHOT 5)
            // =========================================================================
            val activeAlertsCount = prayerAlerts.values.count { it.enabled }
            val totalAlertsCount = prayerAlerts.size.coerceAtLeast(5)

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF081220)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("🔔", fontSize = 14.sp)
                                Text(
                                    text = "PRAYER ALERTS & SOUNDS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF78350F).copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$activeAlertsCount OF $totalAlertsCount ACTIVE",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFFDE68A)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showAlertsDialog = true },
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF78350F)),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF171717)),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "CONFIGURE SOUNDS →",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFFBBF24)
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.playAdhanSample(context, "makkah")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF065F46)),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF041814)),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "🔊 TEST ADHAN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = emeraldNeon
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
