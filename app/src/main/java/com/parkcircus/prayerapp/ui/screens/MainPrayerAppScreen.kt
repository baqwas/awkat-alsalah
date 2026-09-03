package com.parkcircus.prayerapp.ui.screens

import android.app.Activity
import android.app.LocaleManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.LocaleList
import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.R
import com.parkcircus.prayerapp.core.SolarPhaseEngine
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.ui.components.ActiveParametersCard
import com.parkcircus.prayerapp.ui.components.LocationBasisCard
import com.parkcircus.prayerapp.ui.components.MoonPhaseCard
import com.parkcircus.prayerapp.ui.components.NtpSyncHeaderCard
import com.parkcircus.prayerapp.ui.dialogs.*
import com.parkcircus.prayerapp.ui.theme.AppThemeOption
import com.parkcircus.prayerapp.ui.theme.AwkatTooltip
import com.parkcircus.prayerapp.ui.theme.solarGradientPalette
import com.parkcircus.prayerapp.feedback.HapticFeedback
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

private fun applySelectedLanguage(context: Context, tag: String) {
    context.getSharedPreferences("awkat_alsalah_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("selected_language_tag", tag)
        .apply()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.getSystemService(LocaleManager::class.java)?.applicationLocales =
            LocaleList.forLanguageTags(tag)
    } else if (tag.isNotBlank()) {
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        @Suppress("DEPRECATION")
        context.resources.updateConfiguration(configuration, context.resources.displayMetrics)
    }
    (context as? Activity)?.recreate()
}

private data class BottomNavItem(
    val key: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tint: Color = Color(0xFF8FB5FF)
)

private fun prayerEventIcon(name: String): androidx.compose.ui.graphics.vector.ImageVector = when (name.lowercase()) {
    "fajr" -> Icons.Default.WbTwilight
    "sunrise" -> Icons.Default.WbSunny
    "dhuhr" -> Icons.Default.AccessTime
    "asr" -> Icons.Default.FlashOn
    "maghrib" -> Icons.Default.WbIncandescent
    "isha" -> Icons.Default.NightsStay
    else -> Icons.Default.Circle
}

private fun prayerEventColor(name: String): Color = when (name.lowercase()) {
    "fajr" -> Color(0xFF9BE7D6)
    "sunrise" -> Color(0xFFF9C74F)
    "dhuhr" -> Color(0xFF7CCBFF)
    "asr" -> Color(0xFFBBA9FF)
    "maghrib" -> Color(0xFFFF9F6E)
    "isha" -> Color(0xFF9AA7FF)
    else -> Color(0xFF8FB5FF)
}

private fun isSunriseMarker(name: String): Boolean = name.equals("Sunrise", ignoreCase = true)

private fun formatPrayerTime(epochMs: Long, use24Hour: Boolean): String {
    val pattern = if (use24Hour) "HH:mm" else "hh:mm a"
    return SimpleDateFormat(pattern, Locale.US).format(Date(epochMs))
}

private fun formatCountdownDuration(totalMinutes: Long): String {
    if (totalMinutes <= 0L) return "Now"
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return if (hours > 0L) "${hours}h ${minutes}m" else "${minutes}m"
}

@Composable
private fun RowScope.ToolbarActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    AwkatTooltip(label.replace('\n', ' '), modifier = Modifier.weight(1f)) {
        Surface(
            modifier = Modifier
                .height(42.dp)
                .clickable(onClick = onClick),
            color = tint.copy(alpha = 0.12f),
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.dp, tint.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
                Text(
                    text = label,
                    color = Color(0xFFDCEBFA),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 9.sp
                )
            }
        }
    }
}

private fun getPrayerTimelineItems(prayers: List<com.parkcircus.prayerapp.data.model.PrayerScheduleItem>): List<com.parkcircus.prayerapp.data.model.PrayerScheduleItem> =
    prayers.filterNot { isSunriseMarker(it.name) }

private fun getCurrentPrayerEvent(
    prayers: List<com.parkcircus.prayerapp.data.model.PrayerScheduleItem>,
    now: Long
): com.parkcircus.prayerapp.data.model.PrayerScheduleItem? {
    if (prayers.isEmpty()) return null

    val sunrise = prayers.firstOrNull { isSunriseMarker(it.name) }
    val prayerEvents = getPrayerTimelineItems(prayers)
    val candidate = prayerEvents.lastOrNull { it.timeMs <= now }

    if (candidate == null) return null
    if (sunrise != null && now >= sunrise.timeMs && candidate.timeMs < sunrise.timeMs) {
        return null
    }
    return candidate
}

private fun getActivePrayerProgress(
    prayers: List<com.parkcircus.prayerapp.data.model.PrayerScheduleItem>,
    now: Long
): Pair<com.parkcircus.prayerapp.data.model.PrayerScheduleItem?, Float> {
    if (prayers.isEmpty()) return null to 0f
    val first = prayers.first()
    if (now < first.timeMs) return null to 0f

    for (index in prayers.indices) {
        val current = prayers[index]
        val next = prayers.getOrNull(index + 1)
        if (now >= current.timeMs && (next == null || now < next.timeMs)) {
            val range = if (next == null) 1L else (next.timeMs - current.timeMs).coerceAtLeast(1L)
            val progress = ((now - current.timeMs).toFloat() / range.toFloat()).coerceIn(0f, 1f)
            return current to progress
        }
    }

    val last = prayers.last()
    return last to 1f
}

private fun normalizedQiblaAngleDelta(bearing: Double): Double {
    val normalized = ((bearing % 360.0) + 360.0) % 360.0
    return kotlin.math.min(normalized, 360.0 - normalized)
}

@Composable
private fun HomeCompassDial(
    bearing: Double,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    val ringColor = if (isAligned) Color(0xFF79F7D5) else Color(0xFF2C3F5A)
    val glowColor = if (isAligned) Color(0xFF6EE7B7) else Color(0xFF4DE1C5)
    val labelColor = if (isAligned) Color(0xFFD9FFF5) else Color(0xFFB5C7DA)
    val activeGlow = if (isAligned) Color(0xFF7AF7C3).copy(alpha = 0.18f) else Color(0xFF30B7A5).copy(alpha = 0.08f)

    Box(
        modifier = modifier
            .size(240.dp)
            .background(Color(0xFF071C2C), CircleShape)
            .border(2.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(activeGlow, CircleShape)
                .border(if (isAligned) 1.5.dp else 1.dp, glowColor.copy(alpha = if (isAligned) 0.45f else 0.15f), CircleShape)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 18.dp.toPx()

            if (isAligned) {
                drawCircle(
                    color = Color(0xFF6EE7B7).copy(alpha = 0.28f),
                    radius = radius + 18.dp.toPx(),
                    center = center,
                    style = Stroke(width = 8.dp.toPx())
                )
            }

            drawCircle(
                color = Color(0xFF10253A),
                radius = radius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF1A3550),
                radius = radius - 10.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF168B7A).copy(alpha = 0.35f),
                radius = radius - 25.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            for (i in 0 until 72) {
                val angleDegrees = i * 5
                val angle = Math.toRadians(angleDegrees.toDouble()).toFloat()
                val outer = radius
                val isCardinal = angleDegrees % 90 == 0
                val isFortyFive = angleDegrees % 45 == 0
                val isThirty = angleDegrees % 30 == 0
                val inner = when {
                    isCardinal -> radius - 17.dp.toPx()
                    isFortyFive -> radius - 14.dp.toPx()
                    isThirty -> radius - 11.dp.toPx()
                    else -> radius - 7.dp.toPx()
                }
                val start = center + Offset(
                    x = inner * kotlin.math.cos(angle),
                    y = inner * kotlin.math.sin(angle)
                )
                val end = center + Offset(
                    x = outer * kotlin.math.cos(angle),
                    y = outer * kotlin.math.sin(angle)
                )
                drawLine(
                    color = when {
                        isCardinal -> Color(0xFF4DD4FF)
                        isFortyFive -> Color(0xFFE0B75C)
                        isThirty -> Color(0xFF67C9C2)
                        isAligned -> Color(0xFFDFFFEF)
                        else -> Color(0xFFB3C4D3)
                    },
                    start = start,
                    end = end,
                    strokeWidth = when {
                        isCardinal -> 2.4.dp.toPx()
                        isFortyFive -> 2.dp.toPx()
                        isThirty -> 1.6.dp.toPx()
                        else -> 0.8.dp.toPx()
                    },
                    cap = StrokeCap.Round
                )
            }

            val roseRadius = radius - 42.dp.toPx()
            val petalBase = 24.dp.toPx()
            for (i in 0 until 8) {
                val angle = Math.toRadians((-90.0 + i * 45.0)).toFloat()
                val leftAngle = angle - Math.toRadians(13.0).toFloat()
                val rightAngle = angle + Math.toRadians(13.0).toFloat()
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(
                        center.x + roseRadius * kotlin.math.cos(angle),
                        center.y + roseRadius * kotlin.math.sin(angle)
                    )
                    lineTo(
                        center.x + petalBase * kotlin.math.cos(rightAngle),
                        center.y + petalBase * kotlin.math.sin(rightAngle)
                    )
                    close()
                }
                drawPath(
                    path = path,
                    color = if (i % 2 == 0) Color(0xFF123B5D) else Color(0xFF0B273F)
                )
                drawPath(
                    path = path,
                    color = if (i % 2 == 0) Color(0xFF4BA9B2) else Color(0xFF294D70),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            drawCircle(
                color = Color(0xFF35B7A5).copy(alpha = 0.35f),
                radius = roseRadius * 0.58f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            for (i in 0 until 16) {
                val angle = Math.toRadians(i * 22.5).toFloat()
                val diamondRadius = radius - 31.dp.toPx()
                val diamondCenter = center + Offset(
                    diamondRadius * kotlin.math.cos(angle),
                    diamondRadius * kotlin.math.sin(angle)
                )
                drawCircle(
                    color = if (i % 2 == 0) Color(0xFFE0B75C) else Color(0xFF3E8C9C),
                    radius = if (i % 2 == 0) 2.2.dp.toPx() else 1.4.dp.toPx(),
                    center = diamondCenter
                )
            }
        }

        val cardinalStyle = listOf(
            "N" to Offset(0f, -136f),
            "E" to Offset(136f, 0f),
            "S" to Offset(0f, 136f),
            "W" to Offset(-136f, 0f)
        )
        cardinalStyle.forEach { (label, offset) ->
            Text(
                text = label,
                color = labelColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.offset(x = offset.x.dp, y = offset.y.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(94.dp)
                .background(Color(0xFF091A2D), CircleShape)
                .border(1.8.dp, glowColor.copy(alpha = if (isAligned) 1f else 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {}

        Canvas(
            modifier = Modifier
                .size(200.dp)
                .rotate(-bearing.toFloat())
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val arrowHeight = 84f
            val arrowWidth = 18f
            val tail = 32f
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(cx, cy - arrowHeight)
                lineTo(cx + arrowWidth, cy - tail)
                lineTo(cx + 6f, cy - tail)
                lineTo(cx + 6f, cy + 36f)
                lineTo(cx - 6f, cy + 36f)
                lineTo(cx - 6f, cy - tail)
                lineTo(cx - arrowWidth, cy - tail)
                close()
            }
            drawPath(path = path, color = if (isAligned) Color(0xFF7AF7C3) else Color(0xFFE74C3C))
            drawCircle(
                color = if (isAligned) Color(0xFFBAFCE6) else Color(0xFFEE7668),
                radius = 8.dp.toPx(),
                center = Offset(cx, cy - arrowHeight + 8f)
            )
        }

        Box(
            modifier = Modifier
                .size(18.dp)
                .background(Color(0xFF0C1F2E), CircleShape)
                .border(2.dp, glowColor, CircleShape)
        )
    }
}

@Composable
private fun HomePrayerRow(
    prayerName: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    time: String,
    active: Boolean,
    status: String,
    accent: Color = Color(0xFF34D399),
    tint: Color = Color(0xFF34D399)
) {
    val stateColor = when {
        active -> Color(0xFF34D399)
        status.equals(stringResource(R.string.passed), ignoreCase = true) -> Color(0xFFB0B8C4)
        else -> Color(0xFF60A5FA)
    }
    val stateAlpha = if (active) 1f else 0.84f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        stateColor.copy(alpha = if (active) 0.22f else 0.10f),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = prayerName,
                    tint = stateColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = prayerName,
                    color = stateColor.copy(alpha = stateAlpha),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = status,
                    color = stateColor.copy(alpha = 0.76f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Surface(
            color = stateColor.copy(alpha = if (active) 0.18f else 0.08f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(
                if (active) 1.5.dp else 1.dp,
                stateColor.copy(alpha = if (active) 0.9f else 0.56f)
            ),
            modifier = Modifier
                .width(110.dp)
                .height(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = time,
                    color = stateColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPrayerAppScreen(
    viewModel: PrayerViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val currentTime by viewModel.currentTime.collectAsState()
    val ntpOffset by viewModel.ntpOffset.collectAsState()
    val ntpStatus by viewModel.ntpStatus.collectAsState()
    val localizedNtpStatus = if (ntpStatus.equals("Synced", ignoreCase = true)) {
        stringResource(R.string.synced)
    } else {
        ntpStatus
    }
    val lat by viewModel.latitude.collectAsState()
    val lng by viewModel.longitude.collectAsState()
    val placeName by viewModel.placeName.collectAsState()
    val calcMethod by viewModel.calcMethod.collectAsState()
    val asrMadhab by viewModel.asrMadhab.collectAsState()
    val prayerAlerts by viewModel.prayerAlerts.collectAsState()
    val batterySaver by viewModel.batterySaver.collectAsState()
    val batterySnapshot by viewModel.batterySnapshot.collectAsState()
    val autoDisableBatterySaver by viewModel.autoDisableBatterySaverOnCharging.collectAsState()
    val appTheme by viewModel.appTheme.collectAsState()

    var selectedNav by remember { mutableStateOf("Hub") }
    var showCalculationDialog by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showTabulationDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var showUserGuideDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showMapScreen by remember { mutableStateOf(false) }
    var showTravelScreen by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showSolarDialog by remember { mutableStateOf(false) }
    var showPowerDialog by remember { mutableStateOf(false) }
    var use24Hour by remember { mutableStateOf(true) }
    var useMiles by remember { mutableStateOf(false) }
    var selectedLanguageTag by remember {
        mutableStateOf(
            context.getSharedPreferences("awkat_alsalah_prefs", Context.MODE_PRIVATE)
                .getString("selected_language_tag", "")
                .orEmpty()
        )
    }

    val appLocale = LocalConfiguration.current.locales[0]
    val (gregorianDate, hijriDate) = remember(currentTime, appLocale) {
        viewModel.getDualCalendarDates(
            currentTime,
            appLocale
        )
    }
    val prayers = remember(lat, lng, currentTime, calcMethod, asrMadhab) {
        viewModel.calculatePrayerSchedule(lat, lng, currentTime, calcMethod, asrMadhab)
    }
    val sunriseTime = prayers.firstOrNull { isSunriseMarker(it.name) }?.timeMs
    val sunsetTime = prayers.firstOrNull { it.name.equals("Maghrib", ignoreCase = true) }?.timeMs
    val daylightProgress = remember(currentTime, sunriseTime, sunsetTime) {
        if (sunriseTime == null || sunsetTime == null || sunsetTime <= sunriseTime) {
            0f
        } else {
            ((currentTime - sunriseTime).toFloat() / (sunsetTime - sunriseTime).toFloat()).coerceIn(0f, 1f)
        }
    }
    val gradientPalette = remember(appTheme) { solarGradientPalette(appTheme) }
    val dayGradient = remember(daylightProgress, gradientPalette) {
        Brush.verticalGradient(
            colors = listOf(
                lerp(gradientPalette.dawn, gradientPalette.zenith, daylightProgress),
                lerp(gradientPalette.zenith, gradientPalette.sunset, daylightProgress)
            )
        )
    }
    val solarSnapshot = remember(lat, lng, currentTime, prayers) {
        SolarPhaseEngine.calculate(lat, lng, currentTime, prayers)
    }
    val qiblaInfo = remember(lat, lng) {
        viewModel.calculateQiblaCompass(lat, lng)
    }
    val compassReading by viewModel.compassReading.collectAsState()
    val qiblaOffset = remember(qiblaInfo.bearing, compassReading?.trueAzimuth) {
        ((qiblaInfo.bearing - (compassReading?.trueAzimuth ?: 0f) + 540.0) % 360.0) - 180.0
    }
    val qiblaDelta = remember(qiblaOffset) {
        kotlin.math.abs(qiblaOffset)
    }
    val qiblaAligned = remember(qiblaDelta) {
        qiblaDelta <= 5.0
    }
    val nextPrayerInfo = remember(prayers, currentTime) {
        getPrayerTimelineItems(prayers).firstOrNull { it.timeMs > currentTime } ?: getPrayerTimelineItems(prayers).lastOrNull()
    }
    val activePrayerItem = remember(prayers, currentTime) {
        getCurrentPrayerEvent(prayers, currentTime)
    }
    val nextPrayerCountdown = remember(nextPrayerInfo, currentTime) {
        val target = nextPrayerInfo?.timeMs ?: currentTime
        val diff = (target - currentTime).coerceAtLeast(0L)
        formatCountdownDuration(diff / 60000L)
    }
    var wasAligned by remember { mutableStateOf(false) }

    LaunchedEffect(batterySnapshot.isCharging, autoDisableBatterySaver) {
        if (batterySnapshot.isCharging && autoDisableBatterySaver && batterySaver) {
            viewModel.setBatterySaver(false)
        }
    }

    LaunchedEffect(qiblaAligned) {
        if (qiblaAligned && !wasAligned) {
            HapticFeedback.click(context)
        }
        wasAligned = qiblaAligned
    }

    val navItems = listOf(
        BottomNavItem("Hub", stringResource(R.string.nav_hub), Icons.Default.Home),
        BottomNavItem("Travel", stringResource(R.string.nav_travel), Icons.Default.Flight),
        BottomNavItem("Alerts", stringResource(R.string.nav_alerts), Icons.Default.Notifications),
        BottomNavItem("Map", stringResource(R.string.nav_map), Icons.Default.Map),
        BottomNavItem("Range", stringResource(R.string.nav_range), Icons.Default.DateRange),
        BottomNavItem("Params", stringResource(R.string.nav_params), Icons.Default.Settings),
        BottomNavItem("About", stringResource(R.string.nav_about), Icons.Default.Info),
        BottomNavItem("JNI", stringResource(R.string.nav_jni), Icons.Default.Code)
    )

    fun selectNavigation(key: String) {
        selectedNav = key
        when (key) {
            "Travel" -> {
                showTravelScreen = true
            }
            "Alerts" -> {
                showAlertsDialog = true
                selectedNav = "Hub"
            }
            "Map" -> {
                showMapScreen = true
                selectedNav = "Hub"
            }
            "Range" -> {
                showTabulationDialog = true
                selectedNav = "Hub"
            }
            "Params" -> {
                showCalculationDialog = true
                selectedNav = "Hub"
            }
            "About" -> {
                showAboutDialog = true
                selectedNav = "Hub"
            }
            "JNI" -> {
                showUserGuideDialog = true
            }
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(Color(0xFF063B35), CircleShape)
                                    .border(1.dp, Color(0xFF00D6A3), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.NightsStay,
                                    contentDescription = "Moon phase",
                                    tint = Color(0xFF7AF7C3),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "AwkatAlsalah",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Color(0xFFEEFBFF),
                                fontFamily = FontFamily.Monospace
                            )
                            Surface(
                                modifier = Modifier.clickable { showSolarDialog = true },
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "${solarSnapshot.phase.icon} ${solarSnapshot.phase.shortLabel}",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ToolbarActionButton(
                            label = stringResource(R.string.toolbar_audio_dnd),
                            icon = Icons.Default.NotificationsActive,
                            tint = Color(0xFFFFC857),
                            onClick = { showAlertsDialog = true }
                        )
                        ToolbarActionButton(
                            label = stringResource(R.string.toolbar_travel_intelligence),
                            icon = Icons.Default.Flight,
                            tint = Color(0xFF67E8F9),
                            onClick = {
                                showTravelScreen = true
                                selectedNav = "Travel"
                            }
                        )
                        ToolbarActionButton(
                            label = stringResource(R.string.toolbar_widgets),
                            icon = Icons.Default.Widgets,
                            tint = Color(0xFF7DD3FC),
                            onClick = { showTabulationDialog = true }
                        )
                        ToolbarActionButton(
                            label = stringResource(R.string.language),
                            icon = Icons.Default.Language,
                            tint = Color(0xFFE9D5FF),
                            onClick = { showLanguageDialog = true }
                        )
                    }
                }
            }
        },
        bottomBar = {
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentPadding = PaddingValues(0.dp),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEach { item ->
                        val selected = item.key == selectedNav
                        AwkatTooltip(item.label, modifier = Modifier.weight(1f)) {
                            Column(
                                modifier = Modifier
                                    .clickable { selectNavigation(item.key) }
                                    .padding(top = 2.dp, bottom = 0.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(
                                            if (selected) Color(0xFF0D3B32) else Color.Transparent,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = if (selected) Color.White else Color(0xFF8FB5FF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = item.label.uppercase(),
                                    color = if (selected) Color.White else Color(0xFF9FB4D0),
                                    fontSize = 8.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    letterSpacing = 0.4.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val homeContentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .drawBehind {
                drawRect(dayGradient)
                drawCircle(
                    color = gradientPalette.horizonGlow.copy(alpha = 0.12f),
                    radius = size.maxDimension * 0.75f,
                    center = Offset(size.width / 2f, size.height)
                )
            }
            .verticalScroll(rememberScrollState())

        if (showTravelScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFF020B16))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "TRAVEL & LOCATION",
                        color = Color(0xFF8FA9C6),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Calculation Basis",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Set the place and calculation settings used for every prayer time.",
                        color = Color(0xFF9CB0C9),
                        fontSize = 12.sp
                    )
                    LocationBasisCard(
                        placeName = placeName,
                        lat = lat,
                        lng = lng,
                        onClick = { showLocationDialog = true }
                    )
                    ActiveParametersCard(
                        methodName = CalculationMethod.fromId(calcMethod).displayName,
                        madhabName = Madhab.fromId(asrMadhab).displayName,
                        onClick = { showCalculationDialog = true }
                    )
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B162C)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.BatterySaver,
                                    contentDescription = null,
                                    tint = Color(0xFF67E8F9),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Battery saver",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (batterySaver) "Clock refreshes every minute" else "Live second-by-second clock",
                                        color = Color(0xFF9CB0C9),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Switch(
                                checked = batterySaver,
                                onCheckedChange = viewModel::setBatterySaver,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF062E2A),
                                    checkedTrackColor = Color(0xFF34D399),
                                    uncheckedThumbColor = Color(0xFFB7C8DB),
                                    uncheckedTrackColor = Color(0xFF26384D)
                                )
                            )
                        }
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B162C)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Travel mode",
                                color = Color(0xFF67E8F9),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Changing location recalculates prayer times, Qibla bearing, twilight rules, and the local calendar.",
                                color = Color(0xFFB7C8DB),
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                            AwkatTooltip("Choose a location and recalculate prayer times") {
                                Button(
                                    onClick = { showLocationDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF087EA4)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Choose location", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                AwkatTooltip("Close travel settings") {
                    IconButton(
                        onClick = {
                            showTravelScreen = false
                            selectedNav = "Hub"
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(Color(0xFF0B132B), CircleShape)
                            .border(1.dp, Color(0xFF2DD4BF), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close travel", tint = Color.White)
                    }
                }
            }
        } else if (showMapScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFF031220))
            ) {
                MapScreen(viewModel = viewModel, modifier = Modifier.fillMaxSize())
                AwkatTooltip("Close map") {
                    IconButton(
                        onClick = { showMapScreen = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(Color(0xFF0B132B), CircleShape)
                            .border(1.dp, Color(0xFF2DD4BF), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close map", tint = Color.White)
                    }
                }
            }
        } else {
            Column(
                modifier = homeContentModifier,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NtpSyncHeaderCard(
                    currentTimeMs = currentTime,
                    gregorianDate = gregorianDate,
                    hijriDate = hijriDate,
                    battery = batterySnapshot,
                    lowPowerEnabled = batterySaver,
                    onBatteryClick = { showPowerDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = Color(0xFF071B2E),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.today),
                                color = Color(0xFFB9D5FF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(Color(0xFF1B2C42), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "☾", fontSize = 15.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Awkat AlSalah",
                                        color = Color(0xFF2DD4BF),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 22.sp
                                    )
                                }
                            }

                            if (nextPrayerInfo != null) {
                                Surface(
                                    color = Color(0xFF0E3A33),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2DD4BF).copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = nextPrayerInfo.name,
                                            color = Color(0xFFB7F7D7),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "•",
                                            color = Color(0xFF8EE7D5),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = nextPrayerCountdown,
                                            color = Color(0xFFB7F7D7),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.label_islamic_prayer_times),
                            color = Color(0xFFAFBCD4),
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1E2D)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF34D399), CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.label_ntp_live_sync),
                                color = Color(0xFFB7D1E7),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.label_atomic_ntp,
                                "$localizedNtpStatus${if (ntpOffset != 0L) " (${if (ntpOffset > 0) "+" else ""}$ntpOffset)" else ""}"
                            ),
                            color = Color(0xFF6EE7B7),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B162A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFF34D399), CircleShape)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.label_upcoming_event),
                                    color = Color(0xFFB8D2F8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = "${CalculationMethod.fromId(calcMethod).displayName}",
                                color = Color(0xFF7EE7D1),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clickable { showSolarDialog = true }
                                .fillMaxWidth(),
                            color = gradientPalette.horizonGlow.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${solarSnapshot.phase.icon} ${solarSnapshot.phase.label}",
                                    color = gradientPalette.horizonGlow,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${"%.1f".format(Locale.US, solarSnapshot.solarAltitude)}° · ${(solarSnapshot.cycleProgress * 100).toInt()}%",
                                    color = Color(0xFFB8D2F8),
                                    fontSize = 10.sp
                                )
                            }
                        }

                        val activeEvent = remember(prayers, currentTime) {
                            val currentPrayer = getCurrentPrayerEvent(prayers, currentTime)
                            if (currentPrayer != null) {
                                val nextOriginal = getPrayerTimelineItems(prayers).firstOrNull { it.timeMs > currentPrayer.timeMs }
                                val nextBoundary = nextOriginal?.timeMs ?: currentPrayer.timeMs
                                val duration = (nextBoundary - currentPrayer.timeMs).coerceAtLeast(1L)
                                val progress = ((currentTime - currentPrayer.timeMs).toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                                currentPrayer to progress
                            } else {
                                null to 0f
                            }
                        }
                        val (activePrayerItem, activeProgress) = activeEvent
                        val prayerTimeline = remember(prayers, currentTime) { getPrayerTimelineItems(prayers) }
                        val displayPrayerRows = remember(prayers) { prayers }
                        val nextPrayer = prayerTimeline.firstOrNull { it.timeMs > currentTime } ?: prayerTimeline.lastOrNull()
                        val currentWindowPrayer = remember(prayerTimeline, nextPrayer, currentTime) {
                            prayerTimeline.lastOrNull { it.timeMs < (nextPrayer?.timeMs ?: currentTime) }
                        }
                        val countdownMinutes = remember(nextPrayer, currentTime) {
                            if (nextPrayer == null) 0L else ((nextPrayer.timeMs - currentTime) / 60000L).coerceAtLeast(0L)
                        }
                        val countdownLabel = remember(countdownMinutes, nextPrayer) {
                            if (nextPrayer == null) "Now" else formatCountdownDuration(countdownMinutes)
                        }
                        val intervalProgress = remember(currentWindowPrayer, nextPrayer, currentTime) {
                            if (currentWindowPrayer == null || nextPrayer == null) 0f
                            else {
                                val windowLength = (nextPrayer.timeMs - currentWindowPrayer.timeMs).coerceAtLeast(1L)
                                ((currentTime - currentWindowPrayer.timeMs).toFloat() / windowLength.toFloat()).coerceIn(0f, 1f)
                            }
                        }
                        val activePrayerName = activePrayerItem?.name ?: nextPrayer?.name ?: "Fajr"
                        val activePrayerTime = (activePrayerItem ?: nextPrayer)?.let { formatPrayerTime(it.timeMs, use24Hour) } ?: "--:--"
                        val eventProgress = if (activePrayerItem != null) activeProgress else if (nextPrayer != null) intervalProgress else 0f

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(prayerEventColor(activePrayerName).copy(alpha = 0.18f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = prayerEventIcon(activePrayerName.lowercase()),
                                        contentDescription = activePrayerName,
                                        tint = prayerEventColor(activePrayerName),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = activePrayerName,
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${solarSnapshot.phase.shortLabel} · " +
                                            if (activePrayerItem != null) {
                                                stringResource(R.string.label_in_progress)
                                            } else {
                                                stringResource(R.string.label_next_up)
                                            },
                                        color = Color(0xFF9CB0C9),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                            AwkatTooltip("Switch between 12-hour and 24-hour time") {
                                Button(
                                    onClick = { use24Hour = !use24Hour },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = prayerEventColor(activePrayerName).copy(alpha = 0.18f)),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, prayerEventColor(activePrayerName).copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = activePrayerTime,
                                        color = prayerEventColor(activePrayerName),
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Calculation location",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.label_calculated_for, placeName),
                                color = Color(0xFFB8D2F8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (nextPrayer == null) {
                                    stringResource(R.string.label_in_progress)
                                } else {
                                    stringResource(R.string.label_next, nextPrayer.name)
                                },
                                color = Color(0xFFBFEAFF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (use24Hour) "24H" else "12H",
                                color = Color(0xFF8EE7D5),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(Color(0xFF0E2C3A), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(Color(0xFF162A3B), RoundedCornerShape(999.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(eventProgress.coerceIn(0f, 1f))
                                    .background(Color(0xFF34D399), RoundedCornerShape(999.dp))
                            )
                        }

                        displayPrayerRows.forEach { item ->
                            val isActive = activePrayerItem?.name == item.name
                            val isPast = item.timeMs < currentTime && !isActive
                            val isNext = item.name == nextPrayer?.name && !isActive
                            HomePrayerRow(
                                prayerName = item.name,
                                icon = prayerEventIcon(item.name),
                                time = formatPrayerTime(item.timeMs, use24Hour),
                                active = isActive,
                                status = when {
                                    isActive -> stringResource(R.string.label_in_progress)
                                    isNext -> stringResource(R.string.label_next_up)
                                    isPast -> stringResource(R.string.passed)
                                    else -> stringResource(R.string.label_upcoming)
                                },
                                accent = prayerEventColor(item.name),
                                tint = prayerEventColor(item.name)
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B162C)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "QIBLA PRECISION COMPASS",
                                    color = Color(0xFF9EB7D6),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.1.sp
                                )
                                Text(
                                    text = "NAVIGATION",
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    lineHeight = 21.sp
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.clickable { useMiles = !useMiles },
                                    color = Color(0xFF10253A),
                                    shape = RoundedCornerShape(7.dp),
                                    border = BorderStroke(1.dp, Color(0xFF2C4A66))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "KM",
                                            color = if (!useMiles) Color(0xFF67E8F9) else Color(0xFF71869F),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "|",
                                            color = Color(0xFF4A6078),
                                            fontSize = 8.sp
                                        )
                                        Text(
                                            text = "MI",
                                            color = if (useMiles) Color(0xFF67E8F9) else Color(0xFF71869F),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = String.format(Locale.US, "%.1f°", qiblaInfo.bearing),
                                    color = Color(0xFF2DD4BF),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "BEARING",
                                    color = Color(0xFF9EB7D6),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.9.sp,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        Surface(
                            color = if (qiblaAligned) Color(0xFF03382D) else Color(0xFF0F2133),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(if (qiblaAligned) Color(0xFF6EE7B7) else Color(0xFF2DD4BF), CircleShape)
                                        )
                                        Text(
                                            text = if (qiblaAligned) "LOCKED ON KAABA" else "ALIGN ${String.format(Locale.US, "%.1f°", qiblaDelta)} TO TARGET",
                                            color = if (qiblaAligned) Color(0xFFB7F9D5) else Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%,.0f %s",
                                            if (useMiles) qiblaInfo.distanceKm * 0.621371 else qiblaInfo.distanceKm,
                                            if (useMiles) "MI" else "KM"
                                        ),
                                        color = Color(0xFF67E8F9),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(
                                            if (qiblaAligned) Color(0xFF18C38A) else Color(0xFF34D399),
                                            RoundedCornerShape(100.dp)
                                        )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            HomeCompassDial(
                                bearing = qiblaOffset,
                                isAligned = qiblaAligned,
                                modifier = Modifier.size(214.dp)
                            )
                        }

                        Surface(
                            color = Color(0xFF0F2133),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Rotate device until arrow aligns with Kaaba",
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 12.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                MoonPhaseCard(
                    epochMs = currentTime,
                    hijriDateStr = hijriDate
                )

                LocationBasisCard(
                    placeName = placeName,
                    lat = lat,
                    lng = lng,
                    onClick = { showLocationDialog = true }
                )

                ActiveParametersCard(
                    methodName = CalculationMethod.fromId(calcMethod).displayName,
                    madhabName = Madhab.fromId(asrMadhab).displayName,
                    onClick = { showCalculationDialog = true }
                )
            }
        }
    }

    if (showCalculationDialog) {
        CalculationParametersDialog(
            currentMethodId = calcMethod,
            currentMadhabId = asrMadhab,
            currentTheme = appTheme,
            onSaveParameters = { methodId, madhabId ->
                viewModel.updateCalculationParameters(methodId, madhabId)
                showCalculationDialog = false
            },
            onThemeSelected = viewModel::setAppTheme,
            onDismiss = { showCalculationDialog = false }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedTag = selectedLanguageTag,
            onLanguageSelected = { tag ->
                selectedLanguageTag = tag
                applySelectedLanguage(context, tag)
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showLocationDialog) {
        LocationSelectionDialog(
            currentLat = lat,
            currentLng = lng,
            currentName = placeName,
            onLocationSelected = { newLat, newLng, newName ->
                viewModel.updateLocation(newLat, newLng, newName)
                showLocationDialog = false
            },
            onDismiss = { showLocationDialog = false }
        )
    }

    if (showTabulationDialog) {
        DateRangeTabulationDialog(
            viewModel = viewModel,
            lat = lat,
            lng = lng,
            method = calcMethod,
            madhab = asrMadhab,
            onDismiss = { showTabulationDialog = false }
        )
    }

    if (showAlertsDialog) {
        PrayerAlertsDialog(
            alerts = prayerAlerts,
            onToggle = { key, enabled -> viewModel.togglePrayerAlert(key, enabled) },
            onSoundChange = { key, sound ->
                viewModel.setPrayerAlertSound(key, sound)
                viewModel.playAdhanSample(context, sound)
            },
            onToggleAll = { enabled -> viewModel.setAllPrayerAlerts(enabled) },
            onDismiss = {
                viewModel.scheduleNotifications(context, prayers)
                showAlertsDialog = false
            }
        )
    }

    if (showPowerDialog) {
        PowerIntelligenceDialog(
            snapshot = batterySnapshot,
            lowPowerEnabled = batterySaver,
            autoDisableOnCharging = autoDisableBatterySaver,
            onLowPowerChanged = viewModel::setBatterySaver,
            onAutoDisableChanged = viewModel::setAutoDisableBatterySaverOnCharging,
            onCalculationParameters = {
                showPowerDialog = false
                showCalculationDialog = true
            },
            onDismiss = { showPowerDialog = false }
        )
    }

    if (showCalibrationDialog) {
        CompassCalibrationDialog(
            viewModel = viewModel,
            onDismiss = { showCalibrationDialog = false }
        )
    }

    if (showUserGuideDialog) {
        UserGuideDialog(onDismiss = { showUserGuideDialog = false })
    }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }
    if (showSolarDialog) {
        SolarCycleDialog(snapshot = solarSnapshot, onDismiss = { showSolarDialog = false })
    }
}