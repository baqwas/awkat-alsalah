package com.parkcircus.prayerapp

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.parkcircus.prayerapp.core.MoonPhaseCalculator
import com.parkcircus.prayerapp.core.PrayerCalculator
import com.parkcircus.prayerapp.core.QiblaCalculator
import com.parkcircus.prayerapp.data.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs
import kotlin.time.Duration.Companion.seconds

data class PrayerAlertSetting(
    val prayerKey: String,
    val enabled: Boolean = true,
    val soundUri: String? = null
)

class PrayerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("awkat_prefs", Context.MODE_PRIVATE)

    val latitude = MutableStateFlow(prefs.getString("lat", "22.5411")?.toDoubleOrNull() ?: 22.5411)
    val longitude = MutableStateFlow(prefs.getString("lng", "88.3639")?.toDoubleOrNull() ?: 88.3639)
    val placeName = MutableStateFlow(prefs.getString("place_name", "Park Circus, Kolkata") ?: "Park Circus, Kolkata")

    val currentTime = MutableStateFlow(System.currentTimeMillis())
    val ntpOffset = MutableStateFlow(0L)

    // Load saved preferences with safe fallbacks
    val calcMethod = MutableStateFlow(
        try {
            CalculationMethod.valueOf(prefs.getString("calc_method", CalculationMethod.KARACHI.name) ?: CalculationMethod.KARACHI.name)
        } catch (_: Exception) {
            CalculationMethod.KARACHI
        }
    )

    val asrMadhab = MutableStateFlow(
        try {
            Madhab.valueOf(prefs.getString("asr_madhab", Madhab.STANDARD.name) ?: Madhab.STANDARD.name)
        } catch (_: Exception) {
            Madhab.STANDARD
        }
    )

    val highLatRule = MutableStateFlow(
        try {
            HighLatitudeRule.valueOf(prefs.getString("high_lat", HighLatitudeRule.ANGLE_BASED.name) ?: HighLatitudeRule.ANGLE_BASED.name)
        } catch (_: Exception) {
            HighLatitudeRule.ANGLE_BASED
        }
    )

    val prayerAlerts = MutableStateFlow<Map<String, PrayerAlertSetting>>(
        mapOf(
            "fajr" to PrayerAlertSetting("fajr", enabled = true),
            "sunrise" to PrayerAlertSetting("sunrise", enabled = false),
            "dhuhr" to PrayerAlertSetting("dhuhr", enabled = true),
            "asr" to PrayerAlertSetting("asr", enabled = true),
            "maghrib" to PrayerAlertSetting("maghrib", enabled = true),
            "isha" to PrayerAlertSetting("isha", enabled = true)
        )
    )

    val moonPhase = MutableStateFlow(MoonPhaseCalculator.calculate(Date()))
    val qiblaInfo = MutableStateFlow(QiblaInfo(bearing = 280.9, distanceKm = 4850.0))
    val currentSchedule = MutableStateFlow<PrayerSchedule?>(null)

    val savedLocations = MutableStateFlow<List<SavedLocation>>(
        listOf(
            SavedLocation("kolkata", "Park Circus, Kolkata", 22.5411, 88.3639, isFavorite = true),
            SavedLocation("makkah", "Masjid al-Haram, Makkah", 21.4225, 39.8262, isFavorite = true),
            SavedLocation("madinah", "Al-Masjid an-Nabawi, Madinah", 24.4672, 39.6111),
            SavedLocation("jerusalem", "Al-Aqsa Mosque, Jerusalem", 31.7761, 35.2358),
            SavedLocation("london", "London Central Mosque, UK", 51.5284, -0.1663),
            SavedLocation("seattle", "Seattle, WA, USA", 47.6062, -122.3321)
        )
    )

    private var liveTimerJob: Job? = null

    init {
        refreshCalculations()
        startLiveTimer()
    }

    fun setLocation(lat: Double, lng: Double, name: String) {
        latitude.value = lat
        longitude.value = lng
        placeName.value = name

        prefs.edit()
            .putString("lat", lat.toString())
            .putString("lng", lng.toString())
            .putString("place_name", name)
            .apply()

        val exists = savedLocations.value.any { abs(it.lat - lat) < 0.001 && abs(it.lng - lng) < 0.001 }
        if (!exists) {
            val newLoc = SavedLocation(
                id = UUID.randomUUID().toString(),
                name = name,
                lat = lat,
                lng = lng,
                isFavorite = true
            )
            savedLocations.update { listOf(newLoc) + it }
        }

        refreshCalculations()
    }

    fun refreshCalculations() {
        viewModelScope.launch {
            val qibla = QiblaCalculator.calculate(latitude.value, longitude.value)
            qiblaInfo.value = qibla

            val schedule = calculatePrayerSchedule()
            currentSchedule.value = schedule

            val now = Date(currentTime.value + ntpOffset.value)
            moonPhase.value = MoonPhaseCalculator.calculate(now)
        }
    }

    fun calculatePrayerSchedule(): PrayerSchedule {
        val now = Date(currentTime.value + ntpOffset.value)
        val rawTimes = PrayerCalculator.calculatePrayerTimes(
            date = now,
            latitude = latitude.value,
            longitude = longitude.value,
            method = calcMethod.value,
            madhab = asrMadhab.value,
            highLatRule = highLatRule.value
        )

        val items = listOf(
            PrayerTimeItem(PrayerName.FAJR, rawTimes.fajr),
            PrayerTimeItem(PrayerName.SUNRISE, rawTimes.sunrise),
            PrayerTimeItem(PrayerName.DHUHR, rawTimes.dhuhr),
            PrayerTimeItem(PrayerName.ASR, rawTimes.asr),
            PrayerTimeItem(PrayerName.MAGHRIB, rawTimes.maghrib),
            PrayerTimeItem(PrayerName.ISHA, rawTimes.isha)
        )

        val upcomingToday = items.firstOrNull { it.time.after(now) }

        val next: PrayerTimeItem
        if (upcomingToday != null) {
            next = upcomingToday
        } else {
            val tomorrowCal = Calendar.getInstance().apply {
                time = now
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrowRawTimes = PrayerCalculator.calculatePrayerTimes(
                date = tomorrowCal.time,
                latitude = latitude.value,
                longitude = longitude.value,
                method = calcMethod.value,
                madhab = asrMadhab.value,
                highLatRule = highLatRule.value
            )
            next = PrayerTimeItem(PrayerName.FAJR, tomorrowRawTimes.fajr)
        }

        val diff = maxOf(0L, next.time.time - now.time)
        val totalSec = diff / 1000
        val hrs = totalSec / 3600
        val mins = (totalSec % 3600) / 60
        val secs = totalSec % 60

        val countdown = if (hrs > 0) {
            String.format(Locale.US, "%dh %dm %ds", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%dm %ds", mins, secs)
        }

        return PrayerSchedule(
            date = now,
            items = items,
            nextPrayer = next,
            formattedNextCountdown = countdown
        )
    }

    fun getDualCalendarDates(): Pair<String, String> {
        val now = Date(currentTime.value + ntpOffset.value)
        val gregorianFmt = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        val gregorianDate = gregorianFmt.format(now)

        val hijriCal = Calendar.getInstance().apply { time = now }
        val hijriDate = "${hijriCal.get(Calendar.DAY_OF_MONTH)} Rabiʻ I 1448 AH"

        return Pair(gregorianDate, hijriDate)
    }

    fun togglePrayerAlert(prayerKey: String, enabled: Boolean? = null) {
        val key = prayerKey.lowercase()
        prayerAlerts.update { map ->
            val existing = map[key] ?: PrayerAlertSetting(key, enabled = true)
            val newEnabled = enabled ?: !existing.enabled
            map + (key to existing.copy(enabled = newEnabled))
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        calcMethod.value = method
        prefs.edit().putString("calc_method", method.name).apply()
        refreshCalculations()
    }

    fun setMadhab(madhab: Madhab) {
        asrMadhab.value = madhab
        prefs.edit().putString("asr_madhab", madhab.name).apply()
        refreshCalculations()
    }

    fun setHighLatitudeRule(rule: HighLatitudeRule) {
        highLatRule.value = rule
        prefs.edit().putString("high_lat", rule.name).apply()
        refreshCalculations()
    }

    private fun startLiveTimer() {
        liveTimerJob?.cancel()
        liveTimerJob = viewModelScope.launch {
            while (isActive) {
                currentTime.value = System.currentTimeMillis()
                currentSchedule.value = calculatePrayerSchedule()
                delay(1.seconds)
            }
        }
    }

    override fun onCleared() {
        liveTimerJob?.cancel()
    }
}