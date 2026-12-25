package com.parkcircus.prayerapp.ui.screens

import android.app.Activity
import android.app.LocaleManager
import android.os.Build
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.core.content.edit
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkcircus.prayerapp.PrayerViewModel
import com.parkcircus.prayerapp.R
import com.parkcircus.prayerapp.core.SolarPhaseEngine
import com.parkcircus.prayerapp.core.IslamicGreetingEngine
import com.parkcircus.prayerapp.core.DstTransitionAdvisor
import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.ui.components.ActiveParametersCard
import com.parkcircus.prayerapp.ui.components.CalculationBasisSummaryCard
import com.parkcircus.prayerapp.ui.components.SolarTrajectoryCard
import com.parkcircus.prayerapp.ui.components.LocationBasisCard
import com.parkcircus.prayerapp.ui.components.MoonPhaseCard
import com.parkcircus.prayerapp.ui.components.NtpSyncHeaderCard
import com.parkcircus.prayerapp.ui.components.PrayerTimeFadeIn
import com.parkcircus.prayerapp.ui.dialogs.*
import com.parkcircus.prayerapp.ui.theme.AwkatTooltip
import com.parkcircus.prayerapp.ui.theme.solarGradientPalette
import com.parkcircus.prayerapp.ui.util.rememberSystemPowerSaverEnabled
import com.parkcircus.prayerapp.ui.util.rememberBreathingScale
import com.parkcircus.prayerapp.feedback.HapticFeedback
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private fun applySelectedLanguage(context: Context, tag: String) {
    context.getSharedPreferences("awkat_alsalah_prefs", Context.MODE_PRIVATE).edit {
        putString("selected_language_tag", tag)
    }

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
    val shortLabel: String,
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

@Composable
private fun DashboardMotionItem(
    index: Int,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        delay((50 + index * 80).milliseconds)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = spring(
                dampingRatio = 0.8f,
                stiffness = 280f
            )
        ) + slideInVertically(
            initialOffsetY = { with(density) { 28.dp.roundToPx() } },
            animationSpec = spring(
                dampingRatio = 0.8f,
                stiffness = 280f
            )
        )
    ) {
        content()
    }
}

@Composable
@Suppress("UNUSED_PARAMETER")
private fun ToolbarIconButton(
    index: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AwkatTooltip(contentDescription) {
        Box(
            modifier = modifier
                .size(42.dp)
                .clickable {
                    HapticFeedback.click(context)
                    onClick()
                }
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = tint.copy(alpha = 0.10f),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.55f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarSolarButton(
    text: String,
    onClick: () -> Unit,
    contentDescription: String = "Open solar cycle details"
) {
    val context = LocalContext.current
    AwkatTooltip(contentDescription) {
        Box(
            modifier = Modifier
                .height(42.dp)
                .clickable {
                    HapticFeedback.click(context)
                    onClick()
                }
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF17191D),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, Color(0xFFF59E0B))
            ) {
                Text(
                    text = text,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                    color = Color(0xFFFFF1D0),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "4",
                color = Color.White,
                fontSize = 7.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(Color(0xFF0F172A), CircleShape)
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            )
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

@Composable
private fun HomeCompassDial(
    bearing: Double,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    var continuousBearing by remember { mutableFloatStateOf(bearing.toFloat()) }
    LaunchedEffect(bearing) {
        val delta = ((bearing.toFloat() - continuousBearing + 540f) % 360f) - 180f
        continuousBearing += delta
    }
    val smoothBearing by animateFloatAsState(
        targetValue = continuousBearing,
        animationSpec = tween(
            durationMillis = 180,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "qibla-needle-rotation"
    )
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
                .graphicsLayer { rotationZ = -smoothBearing }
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
    status: String
) {
    val powerSaverEnabled = rememberSystemPowerSaverEnabled()
    val breathingScale = rememberBreathingScale(!powerSaverEnabled)
    val stateColor = when {
        active -> Color(0xFF34D399)
        status.equals(stringResource(R.string.label_completed), ignoreCase = true) -> Color(0xFF7E899A)
        else -> Color(0xFF60A5FA)
    }
    val stateAlpha = if (active) 1f else 0.84f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (!powerSaverEnabled) {
                    scaleX = breathingScale
                    scaleY = breathingScale
                }
            }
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
                Surface(
                    color = stateColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = status,
                        color = stateColor.copy(alpha = 0.9f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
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
    val islamicGreetingsEnabled by viewModel.islamicGreetingsEnabled.collectAsState()
    val mutedState by viewModel.alertsMutedToday.collectAsState()
    val alertsMutedForToday = mutedState && viewModel.isAlertsMutedForToday(currentTime)
    val prefs = remember { context.getSharedPreferences("awkat_alsalah_prefs", Context.MODE_PRIVATE) }

    var selectedNav by remember { mutableStateOf("Hub") }
    var showIconCoachMark by remember {
        mutableStateOf(!prefs.getBoolean("icon_toolbar_coachmark_seen", false))
    }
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
    var showRasadDialog by remember { mutableStateOf(false) }
    var showPowerDialog by remember { mutableStateOf(false) }
    var showIslamicGreetingDialog by remember { mutableStateOf(false) }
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
    val prayerTransitionKey = remember(currentTime, lat, lng) {
        "${Instant.ofEpochMilli(currentTime).atZone(ZoneId.systemDefault()).toLocalDate()}|$lat|$lng"
    }
    val islamicGreeting = remember(prayers, currentTime, appLocale) {
        IslamicGreetingEngine.active(prayers, currentTime)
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
    val sunVisible = sunriseTime != null &&
        sunsetTime != null &&
        currentTime in sunriseTime..sunsetTime
    val sunIntensity = if (sunVisible) {
        kotlin.math.sin(daylightProgress * Math.PI).toFloat().coerceIn(0f, 1f)
    } else {
        0f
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
    val levelOk = compassReading != null &&
        kotlin.math.abs(compassReading?.pitch ?: 99f) <= 5f &&
        kotlin.math.abs(compassReading?.roll ?: 99f) <= 5f
    var simulatedCompassHeading by remember { mutableFloatStateOf(0f) }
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

    val dstAdvisory = remember(currentTime) {
        DstTransitionAdvisor.upcoming(currentTime)
    }
    val homeScrollState = rememberScrollState()
    val miniCountdownPrayer = remember(prayers, currentTime) {
        getPrayerTimelineItems(prayers).firstOrNull { it.timeMs > currentTime }
            ?: getPrayerTimelineItems(prayers).firstOrNull()
    }
    val miniCountdownText = miniCountdownPrayer?.let {
        val remaining = (it.timeMs - currentTime).coerceAtLeast(0L)
        val hours = remaining / 3_600_000L
        val minutes = (remaining / 60_000L) % 60L
        "${it.name} ${hours}h ${minutes.toString().padStart(2, '0')}m"
    } ?: "--"

    val navItems = listOf(
        BottomNavItem("Hub", stringResource(R.string.tooltip_dashboard), "HUB", Icons.Default.Home),
        BottomNavItem("Quran", stringResource(R.string.tooltip_fiqh_guide), "QURAN", Icons.AutoMirrored.Filled.MenuBook),
        BottomNavItem("Halal", stringResource(R.string.tooltip_map_location), "HALAL", Icons.Default.LocationOn),
        BottomNavItem("Sync", stringResource(R.string.tooltip_sync_clock), "SYNC", Icons.Default.Sync),
        BottomNavItem("Astro", stringResource(R.string.tooltip_solar_cycle), "ASTRO", Icons.Default.WbSunny),
        BottomNavItem("Travel", stringResource(R.string.tooltip_travel_settings), "TRIP", Icons.Default.Flight),
        BottomNavItem("Alerts", stringResource(R.string.tooltip_prayer_alerts), "BELL", Icons.Default.Notifications),
        BottomNavItem("Params", stringResource(R.string.tooltip_calculation_parameters), "CFG", Icons.Default.Settings),
        BottomNavItem("About", stringResource(R.string.tooltip_app_information), "INFO", Icons.Default.Info),
        BottomNavItem("JNI", "Open technical and astronomical guide", "JNI", Icons.Default.Code)
    )

    fun selectNavigation(key: String) {
        showCalculationDialog = false
        showLocationDialog = false
        showTabulationDialog = false
        showAlertsDialog = false
        showCalibrationDialog = false
        showUserGuideDialog = false
        showAboutDialog = false
        showMapScreen = false
        showTravelScreen = false
        showLanguageDialog = false
        showSolarDialog = false
        showRasadDialog = false
        showPowerDialog = false
        showIslamicGreetingDialog = false
        selectedNav = key
        when (key) {
            "Hub" -> {
                selectedNav = "Hub"
            }
            "Travel" -> {
                showTravelScreen = true
            }
            "Astro" -> {
                showSolarDialog = true
                selectedNav = "Hub"
            }
            "Quran" -> {
                showUserGuideDialog = true
            }
            "Halal" -> {
                showMapScreen = true
            }
            "Sync" -> {
                HapticFeedback.click(context)
                viewModel.syncNtpTime()
                selectedNav = "Hub"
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
            "Language" -> {
                showLanguageDialog = true
                selectedNav = "Hub"
            }
            "JNI" -> {
                showUserGuideDialog = true
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            Surface(
                color = Color(0xFF07111F),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(0xFF063B35), CircleShape)
                                .border(1.dp, Color(0xFF0DBA91), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("☾", fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Awkat AlSalah",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ToolbarIconButton(
                        index = 1,
                        icon = Icons.Default.NotificationsActive,
                        contentDescription = stringResource(R.string.toolbar_audio_dnd),
                        tint = Color(0xFFFFC857),
                        onClick = { selectNavigation("Alerts") }
                    )
                    ToolbarIconButton(
                        index = 2,
                        icon = Icons.Default.Flight,
                        contentDescription = stringResource(R.string.toolbar_travel_intelligence),
                        tint = Color(0xFF67E8F9),
                        onClick = { selectNavigation("Travel") }
                    )
                    ToolbarIconButton(
                        index = 3,
                        icon = Icons.Default.Sync,
                        contentDescription = stringResource(R.string.tooltip_sync_clock),
                        tint = Color(0xFF34D399),
                        onClick = { selectNavigation("Sync") }
                    )
                    ToolbarSolarButton(
                        text = "${solarSnapshot.phase.icon} ${solarSnapshot.phase.shortLabel} " +
                            "${(solarSnapshot.cycleProgress * 100f).toInt()}%",
                        onClick = { selectNavigation("Astro") },
                        contentDescription = stringResource(R.string.tooltip_solar_cycle)
                    )
                    ToolbarIconButton(
                        index = 5,
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = stringResource(R.string.tooltip_fiqh_guide),
                        tint = Color(0xFF34D399),
                        onClick = { selectNavigation("Quran") }
                    )
                    ToolbarIconButton(
                        index = 6,
                        icon = Icons.Default.LocationOn,
                        contentDescription = stringResource(R.string.nav_map),
                        tint = Color(0xFF22D3EE),
                        onClick = { selectNavigation("Map") }
                    )
                    ToolbarIconButton(
                        index = 7,
                        icon = Icons.Default.CalendarMonth,
                        contentDescription = stringResource(R.string.nav_range),
                        tint = Color(0xFF60A5FA),
                        onClick = { selectNavigation("Range") }
                    )
                    ToolbarIconButton(
                        index = 9,
                        icon = Icons.Default.Backup,
                        contentDescription = stringResource(R.string.tooltip_backup_restore),
                        tint = Color(0xFFA7F3D0),
                        onClick = { selectNavigation("About") }
                    )
                    ToolbarIconButton(
                        index = 10,
                        icon = Icons.Default.Palette,
                        contentDescription = stringResource(R.string.tooltip_theme_switcher),
                        tint = Color(0xFFF0ABFC),
                        onClick = { selectNavigation("Params") }
                    )
                    ToolbarIconButton(
                        index = 11,
                        icon = Icons.Default.Language,
                        contentDescription = stringResource(R.string.language),
                        tint = Color(0xFFE9D5FF),
                        onClick = { selectNavigation("Language") }
                    )
                }
            }
        },
        bottomBar = {
            BottomAppBar(
                containerColor = Color(0xFF06111E),
                contentPadding = PaddingValues(0.dp),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEach { item ->
                        val selected = item.key == selectedNav
                        AwkatTooltip(item.label, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectNavigation(item.key) }
                                    .padding(horizontal = 1.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .background(if (selected) Color(0xFF0D3B32) else Color.Transparent, RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (selected) 1.dp else 0.dp,
                                            color = if (selected) Color(0xFF10B981) else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = if (selected) Color(0xFF6EE7B7) else item.tint,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Text(
                                            text = item.shortLabel,
                                            color = if (selected) Color(0xFF6EE7B7) else Color(0xFF9DB1C8),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1
                                        )
                                    }
                                }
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
                if (sunVisible) {
                    val sunAngle = daylightProgress * Math.PI
                    val sunBaseY = 64.dp.toPx()
                    val sunArcHeight = 28.dp.toPx()
                    val sunCenter = Offset(
                        x = size.width * (0.08f + daylightProgress * 0.84f),
                        y = sunBaseY - kotlin.math.sin(sunAngle).toFloat() * sunArcHeight
                    )
                    val glowRadius = size.minDimension * (0.22f + sunIntensity * 0.12f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                gradientPalette.horizonGlow.copy(alpha = 0.52f * sunIntensity),
                                gradientPalette.horizonGlow.copy(alpha = 0.20f * sunIntensity),
                                Color.Transparent
                            ),
                            center = sunCenter,
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = sunCenter
                    )
                    drawCircle(
                        color = gradientPalette.horizonGlow.copy(alpha = 0.34f + sunIntensity * 0.30f),
                        radius = size.minDimension * 0.035f,
                        center = sunCenter
                    )
                }
                drawCircle(
                    color = gradientPalette.horizonGlow.copy(alpha = 0.08f + sunIntensity * 0.08f),
                    radius = size.maxDimension * 0.75f,
                    center = Offset(size.width / 2f, size.height)
                )
            }
            .verticalScroll(homeScrollState)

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
                    CalculationBasisSummaryCard(
                        location = placeName,
                        authority = CalculationMethod.fromId(calcMethod).displayName,
                        shadowRule = Madhab.fromId(asrMadhab).displayName,
                        onLocationClick = { showLocationDialog = true },
                        onAuthorityClick = { showCalculationDialog = true },
                        onShadowRuleClick = {
                            val nextMadhab = if (asrMadhab == Madhab.HANAFI.id) {
                                Madhab.SHAFI.id
                            } else {
                                Madhab.HANAFI.id
                            }
                            viewModel.updateCalculationParameters(calcMethod, nextMadhab)
                            HapticFeedback.click(context)
                        }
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
            Box(Modifier.fillMaxSize()) {
                Column(
                    modifier = homeContentModifier,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                DashboardMotionItem(index = 0) {
                    NtpSyncHeaderCard(
                        currentTimeMs = currentTime,
                        gregorianDate = gregorianDate,
                        hijriDate = hijriDate,
                        ntpStatus = localizedNtpStatus,
                        ntpOffsetMs = ntpOffset,
                        greeting = if (islamicGreetingsEnabled) islamicGreeting else null,
                        onGreetingClick = { showIslamicGreetingDialog = true },
                        alertsMutedForToday = alertsMutedForToday,
                        onMuteAllClick = {
                            if (alertsMutedForToday) {
                                viewModel.unmuteAllAlertsForToday(context, prayers)
                            } else {
                                viewModel.muteAllAlertsForToday(context)
                            }
                        },
                        battery = batterySnapshot,
                        lowPowerEnabled = batterySaver,
                        onBatteryClick = { showPowerDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (alertsMutedForToday) {
                    Surface(
                        color = Color(0xFF4C1D2D),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.alerts_muted_until_midnight),
                                color = Color(0xFFFBCFE8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.unmuteAllAlertsForToday(context, prayers) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text(stringResource(R.string.unmute), color = Color(0xFFF9A8D4), fontSize = 10.sp)
                            }
                        }
                    }
                }
                DashboardMotionItem(index = 1) {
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
                                    text = stringResource(R.string.label_next_short),
                                    color = Color(0xFFB8D2F8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = stringResource(R.string.muted_today),
                                    color = Color(0xFFF9A8D4),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(Color(0xFF4C1D2D), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = CalculationMethod.fromId(calcMethod).displayName,
                                color = Color(0xFF7EE7D1),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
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
                        val nextPrayer = prayerTimeline.firstOrNull { it.timeMs > currentTime }
                            ?: prayerTimeline.firstOrNull()
                        val currentWindowPrayer = remember(prayerTimeline, nextPrayer, currentTime) {
                            prayerTimeline.lastOrNull { it.timeMs < (nextPrayer?.timeMs ?: currentTime) }
                        }
                        val intervalProgress = remember(currentWindowPrayer, nextPrayer, currentTime) {
                            if (currentWindowPrayer == null || nextPrayer == null) 0f
                            else {
                                val windowLength = (nextPrayer.timeMs - currentWindowPrayer.timeMs).coerceAtLeast(1L)
                                ((currentTime - currentWindowPrayer.timeMs).toFloat() / windowLength.toFloat()).coerceIn(0f, 1f)
                            }
                        }
                        val displayPrayer = nextPrayer ?: activePrayerItem
                        val activePrayerName = displayPrayer?.name ?: "Fajr"
                        val activePrayerTime = displayPrayer?.let { formatPrayerTime(it.timeMs, use24Hour) } ?: "--:--"
                        val eventProgress = if (activePrayerItem != null) activeProgress else intervalProgress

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
                                        text = if (displayPrayer?.name == activePrayerItem?.name) {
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = activePrayerTime,
                                            color = prayerEventColor(activePrayerName),
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (use24Hour) "24H" else "12H",
                                            color = prayerEventColor(activePrayerName).copy(alpha = 0.8f),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }
                        if (dstAdvisory != null) {
                            Surface(
                                color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "TIME CHANGE IN ${dstAdvisory.hoursUntil}H · ${dstAdvisory.label}",
                                    color = Color(0xFFFDE68A),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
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

                        displayPrayerRows.forEachIndexed { index, item ->
                            val isActive = activePrayerItem?.name == item.name
                            val isPast = item.timeMs < currentTime && !isActive
                            val isNext = item.name == nextPrayer?.name && !isActive
                            PrayerTimeFadeIn(
                                transitionKey = prayerTransitionKey,
                                index = index
                            ) {
                                HomePrayerRow(
                                    prayerName = item.name,
                                    icon = prayerEventIcon(item.name),
                                    time = formatPrayerTime(item.timeMs, use24Hour),
                                    active = isActive,
                                    status = when {
                                        isActive -> stringResource(R.string.label_current)
                                        isNext -> stringResource(R.string.label_next_up)
                                        isPast -> stringResource(R.string.label_completed)
                                        else -> stringResource(R.string.label_upcoming)
                                    },
                                )
                            }
                        }
                    }
                    }
                }

                DashboardMotionItem(index = 4) {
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
                            color = Color(0xFF050B1B),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF1F3854)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = Color(0xFF063B35),
                                        shape = RoundedCornerShape(7.dp)
                                    ) {
                                        Text(
                                            text = "WMM\n2026",
                                            color = Color(0xFF6EE7B7),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "DECLINATION",
                                            color = Color(0xFF9EB7D6),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.sp
                                        )
                                        Text(
                                            text = compassReading?.let {
                                                String.format(Locale.US, "%+.1f°", it.declination)
                                            } ?: "--",
                                            color = Color(0xFFFFC857),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "TRUE NORTH",
                                            color = Color(0xFF9EB7D6),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.sp
                                        )
                                        Text(
                                            text = compassReading?.let {
                                                String.format(Locale.US, "%.1f°", it.trueAzimuth)
                                            } ?: "--",
                                            color = Color(0xFF6EE7B7),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Surface(color = Color(0xFF3B1C71), shape = RoundedCornerShape(6.dp)) {
                                        Text("〽 Gyro Needle", color = Color(0xFFE9D5FF), fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                    Surface(color = Color(0xFF073B5C), shape = RoundedCornerShape(6.dp)) {
                                        Text("▣ 3D Tilt Comp", color = Color(0xFF7DD3FC), fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Surface(
                                        color = if (compassReading != null) Color(0xFF064E3B) else Color(0xFF3A2530),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            if (compassReading != null) "WMM Active" else "WMM Waiting",
                                            color = if (compassReading != null) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showCalibrationDialog = true },
                                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                                        modifier = Modifier.height(28.dp),
                                        border = BorderStroke(1.dp, Color(0xFFF59E0B))
                                    ) {
                                        Text("↻ Calibrate", color = Color(0xFFFFC857), fontSize = 9.sp)
                                    }
                                }
                            }
                        }

                        Surface(
                            color = if (levelOk) Color(0xFF064E3B) else Color(0xFF182337),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (levelOk) "🎯 HORIZONTAL • LEVEL OK" else "⚠ HOLD PHONE LEVEL",
                                    color = if (levelOk) Color(0xFF6EE7B7) else Color(0xFFFFC857),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = if (levelOk) "Gyro Locked" else "Tilt correction",
                                    color = Color(0xFFB7C8DB),
                                    fontSize = 9.sp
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

                        Surface(
                            color = Color(0xFF050B1B),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF1F3854)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "⟳ Simulate Compass Heading",
                                        color = Color(0xFF91A8C1),
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        String.format(Locale.US, "%.0f°", simulatedCompassHeading),
                                        color = Color(0xFFFFC857),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Slider(
                                    value = simulatedCompassHeading,
                                    onValueChange = { simulatedCompassHeading = it },
                                    valueRange = 0f..360f,
                                    modifier = Modifier.height(28.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFFE5E7EB),
                                        activeTrackColor = Color(0xFF34D399),
                                        inactiveTrackColor = Color(0xFF26384D)
                                    )
                                )
                            }
                        }
                    }
                    }
                }

                DashboardMotionItem(index = 5) {
                    MoonPhaseCard(
                        epochMs = currentTime,
                        hijriDateStr = hijriDate,
                        latitude = lat,
                        longitude = lng
                    )
                }

                DashboardMotionItem(index = 6) {
                    SolarTrajectoryCard(
                        snapshot = solarSnapshot,
                        onClick = { showSolarDialog = true }
                    )
                }

                DashboardMotionItem(index = 7) {
                    LocationBasisCard(
                        placeName = placeName,
                        lat = lat,
                        lng = lng,
                        onClick = { showLocationDialog = true }
                    )
                }

                DashboardMotionItem(index = 8) {
                    ActiveParametersCard(
                        methodName = CalculationMethod.fromId(calcMethod).displayName,
                        madhabName = Madhab.fromId(asrMadhab).displayName,
                        onClick = { showCalculationDialog = true }
                    )
                }
            }
            if (homeScrollState.value > 220) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = innerPadding.calculateTopPadding() + 8.dp, end = 16.dp),
                    color = Color(0xE617293D),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f))
                ) {
                    Text(
                        text = miniCountdownText,
                        color = Color(0xFFB7F9D5),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
    }

    if (showCalculationDialog) {
        CalculationParametersDialog(
            currentMethodId = calcMethod,
            currentMadhabId = asrMadhab,
            currentTheme = appTheme,
            islamicGreetingsEnabled = islamicGreetingsEnabled,
            onSaveParameters = { methodId, madhabId ->
                viewModel.updateCalculationParameters(methodId, madhabId)
                showCalculationDialog = false
            },
            onThemeSelected = viewModel::setAppTheme,
            onIslamicGreetingsChanged = viewModel::setIslamicGreetingsEnabled,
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
            alertsMutedForToday = alertsMutedForToday,
            onMuteAllForToday = {
                viewModel.muteAllAlertsForToday(context)
            },
            onUnmuteAllForToday = {
                viewModel.unmuteAllAlertsForToday(context, prayers)
            },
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
    if (showIslamicGreetingDialog && islamicGreetingsEnabled) {
        IslamicGreetingDialog(
            greeting = islamicGreeting,
            onDismiss = { showIslamicGreetingDialog = false }
        )
    }
    if (showIconCoachMark) {
        IconToolbarCoachMarkDialog(
            onDismiss = {
                showIconCoachMark = false
                prefs.edit { putBoolean("icon_toolbar_coachmark_seen", true) }
            }
        )
    }
    if (showSolarDialog) {
        SolarCycleDialog(
            snapshot = solarSnapshot,
            onRasadClick = {
                showSolarDialog = false
                showRasadDialog = true
            },
            onDismiss = { showSolarDialog = false }
        )
    }
    if (showRasadDialog) {
        RasadQiblaDialog(
            latitude = lat,
            longitude = lng,
            epochMs = currentTime,
            onDismiss = { showRasadDialog = false }
        )
    }
}