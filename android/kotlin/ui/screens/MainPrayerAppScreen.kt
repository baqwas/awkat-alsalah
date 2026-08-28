package com.parkcircus.prayerapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.ui.components.*
import com.parkcircus.prayerapp.ui.dialogs.*
import java.util.Locale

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

    // Magnetometer diagnostic values
    val rawMagX by viewModel.rawMagX.collectAsState()
    val rawMagY by viewModel.rawMagY.collectAsState()
    val rawMagZ by viewModel.rawMagZ.collectAsState()
    val magAccuracy by viewModel.magAccuracy.collectAsState()

    val dates = viewModel.getDualCalendarDates(currentTime)
    val prayers = viewModel.calculatePrayerSchedule(lat, lng, currentTime, method, madhab)
    val qibla = viewModel.calculateQiblaCompass(lat, lng)

    // Check & Request Runtime Notification permission (Android 13+)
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
        onResult = { isGranted ->
            hasNotificationPermission = isGranted
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Modal dialog states
    var showLocationDialog by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }
    var showParametersDialog by remember { mutableStateOf(false) }

    // Bottom Navigation Bar Selected Tab state: 0: Hub (Main), 1: Alerts, 2: Map, 3: Range, 4: Parameters
    var currentTab by remember { mutableStateOf(0) }

    val prayerAlerts by viewModel.prayerAlerts.collectAsState()

    // Automatically reschedule exact system alarms whenever compiled prayer listings or alert preferences update
    LaunchedEffect(prayers, prayerAlerts) {
        if (hasNotificationPermission) {
            viewModel.scheduleNotifications(context, prayers)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Awkat AlSalah",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Islamic Prayer Times • Meeus Engine",
                            fontSize = 11.sp,
                            color = Color(0xFFA7F3D0)
                        )
                    }
                },
                actions = {
                    // Quick Action Buttons
                    IconButton(onClick = { showParametersDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Active Computational Parameters",
                            tint = Color(0xFF34D399)
                        )
                    }
                    IconButton(onClick = { showRangeDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Astronomical Date Range",
                            tint = Color(0xFFA7F3D0)
                        )
                    }
                    IconButton(onClick = { showAlertsDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Prayer Alerts",
                            tint = Color(0xFFFBBF24)
                        )
                    }
                    IconButton(onClick = { showGuideDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "User Guide & Methods",
                            tint = Color(0xFF34D399)
                        )
                    }
                    IconButton(onClick = { showAboutDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "About Awkat AlSalah",
                            tint = Color.LightGray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF020617),
                tonalElevation = 8.dp
            ) {
                // Tab 1: Hub (Main Dashboard)
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Text("🕌", fontSize = 16.sp) },
                    label = { Text("Hub", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF34D399),
                        selectedTextColor = Color(0xFF34D399),
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                // Tab 2: Alerts
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { showAlertsDialog = true },
                    icon = { Text("🔔", fontSize = 16.sp) },
                    label = { Text("Alerts", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFBBF24),
                        selectedTextColor = Color(0xFFFBBF24),
                        indicatorColor = Color(0x22FBBF24),
                        unselectedTextColor = Color.Gray
                    )
                )

                // Tab 3: Map / Location
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { showLocationDialog = true },
                    icon = { Text("🗺️", fontSize = 16.sp) },
                    label = { Text("Map", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF34D399),
                        selectedTextColor = Color(0xFF34D399),
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                // Tab 4: Range Tabulation
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { showRangeDialog = true },
                    icon = { Text("📅", fontSize = 16.sp) },
                    label = { Text("Range", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF34D399),
                        selectedTextColor = Color(0xFF34D399),
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )

                // Tab 5: Active Parameters
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { showParametersDialog = true },
                    icon = { Text("⚙️", fontSize = 16.sp) },
                    label = { Text("Params", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF34D399),
                        selectedTextColor = Color(0xFF34D399),
                        indicatorColor = Color(0x2234D399),
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { paddingValues ->
        // Dialogs
        if (showGuideDialog) {
            UserGuideDialog(
                onDismiss = { showGuideDialog = false },
                onOpenParameters = {
                    showGuideDialog = false
                    showParametersDialog = true
                },
                onOpenLocation = {
                    showGuideDialog = false
                    showLocationDialog = true
                },
                onOpenAlerts = {
                    showGuideDialog = false
                    showAlertsDialog = true
                }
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
                onLocationSelected = { pLat, pLng, name ->
                    viewModel.updateLocation(pLat, pLng, name)
                },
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
                onSaveParameters = { newMethod, newMadhab ->
                    viewModel.updateCalculationParameters(newMethod, newMadhab)
                },
                onDismiss = { showParametersDialog = false }
            )
        }
        if (showCalibrationDialog) {
            DisposableEffect(Unit) {
                viewModel.startMagnetometerCalibration()
                onDispose {
                    viewModel.stopMagnetometerCalibration()
                }
            }
            CompassCalibrationDialog(
                rawX = rawMagX,
                rawY = rawMagY,
                rawZ = rawMagZ,
                accuracy = magAccuracy,
                onDismiss = { showCalibrationDialog = false }
            )
        }

        // Main Screen Body
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. NTP Synchronization & Date/Time Header Block
            item {
                NtpSyncHeaderCard(ntpStatus, currentTime, dates, ntpOffset)
            }

            // 2. Active Computational Parameters Banner Card
            val methodNames = listOf(
                "Umm Al-Qura (Makkah)",
                "Muslim World League (MWL)",
                "ISNA (North America)",
                "Egyptian Survey Authority",
                "Karachi (Univ. Islamic Sciences)",
                "UOIF (France)",
                "Kuwait Awqaf",
                "Qatar Endowments"
            )
            val methodName = methodNames.getOrElse(method) { "Umm Al-Qura" }
            val madhabName = if (madhab == 2) "Hanafi (2x Shadow)" else "Standard (Shafi'i 1x Shadow)"

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B132B)),
                    onClick = { showParametersDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "ACTIVE COMPUTATIONAL PARAMETERS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFA7F3D0)
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "$methodName • $madhabName",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            "Configure →",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF34D399)
                        )
                    }
                }
            }

            // 3. Upcoming Obligatory Timer Card
            val upcomingPrayer = prayers.firstOrNull { it.timeMs > currentTime && it.name != "Sunrise" }
                ?: prayers.firstOrNull { it.name != "Sunrise" }

            if (upcomingPrayer != null) {
                val diffMs = (upcomingPrayer.timeMs - currentTime).coerceAtLeast(0)
                val hours = diffMs / 3600000
                val mins = (diffMs % 3600000) / 60000
                val secs = (diffMs % 60000) / 1000
                val countdownFormatted = String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "UPCOMING OBLIGATORY TIMER",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFA7F3D0)
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0x2234D399)
                                ) {
                                    Text(
                                        text = "ASTRONOMICAL",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF34D399),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${upcomingPrayer.icon} ${upcomingPrayer.name}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "in $countdownFormatted",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF34D399)
                            )
                        }
                    }
                }
            }

            // 4. Tabulated Prayer Times Header & Schedule Items
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Today's Tabulated Hours",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    TextButton(onClick = { showRangeDialog = true }) {
                        Text(
                            "View Date Range →",
                            color = Color(0xFF34D399),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Tabulated prayer rows
            items(prayers) { prayer ->
                PrayerRowItem(prayer, currentTime)
            }

            // 5. Qibla Compass Card (Placed below tabulated prayer times)
            item {
                QiblaCompassCard(
                    qibla = qibla,
                    lat = lat,
                    lng = lng,
                    onCalibrateClick = { showCalibrationDialog = true }
                )
            }

            // 6. Location Card Interactions (Basis coordinates & Change Location)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.LocationOn, "Location", tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(placeName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0x2234D399),
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                Text(
                                    "SAVED ON EXIT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF34D399),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Coordinates: ${String.format(Locale.US, "%.4f", lat)}°N, ${String.format(Locale.US, "%.4f", lng)}°E",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Starting basis for all solar transit & Qibla equations (auto-restored).",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { showLocationDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Change Location (Map / Search / GPS)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                        }
                    }
                }
            }

            // 7. Prayer Alerts & Notification Audio Quick Card
            item {
                PrayerAlertsSummaryCard(
                    alerts = prayerAlerts,
                    onConfigureClick = { showAlertsDialog = true }
                )
            }
        }
    }
}
