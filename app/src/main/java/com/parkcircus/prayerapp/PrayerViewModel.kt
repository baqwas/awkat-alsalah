package com.parkcircus.prayerapp

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.content.edit
import com.parkcircus.prayerapp.core.HijriCalendarEngine
import com.parkcircus.prayerapp.data.model.*
import com.parkcircus.prayerapp.data.ThemePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.*
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.*
import kotlin.time.Duration.Companion.milliseconds
import com.parkcircus.prayerapp.ui.theme.AppThemeOption
import com.parkcircus.prayerapp.sensor.CompassSensor
import com.parkcircus.prayerapp.sensor.CompassReading
import com.parkcircus.prayerapp.travel.TravelDetection
import com.parkcircus.prayerapp.calendar.PrayerCalendarExporter
import com.parkcircus.prayerapp.power.BatteryIntelligence
import com.parkcircus.prayerapp.power.BatterySnapshot
import com.parkcircus.prayerapp.feedback.HapticFeedback

class PrayerViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val prefs = application.getSharedPreferences("awkat_alsalah_prefs", Context.MODE_PRIVATE)

    // Clock & NTP State
    private val _currentTime = MutableStateFlow(System.currentTimeMillis())
    val currentTime: StateFlow<Long> = _currentTime.asStateFlow()

    private val _ntpOffset = MutableStateFlow(prefs.getLong("saved_ntp_offset", 0L))
    val ntpOffset: StateFlow<Long> = _ntpOffset.asStateFlow()

    private val _ntpStatus = MutableStateFlow("Synced")
    val ntpStatus: StateFlow<String> = _ntpStatus.asStateFlow()

    private val _batterySaver = MutableStateFlow(prefs.getBoolean("battery_saver", false))
    val batterySaver: StateFlow<Boolean> = _batterySaver.asStateFlow()
    private val batteryIntelligence = BatteryIntelligence(application)
    val batterySnapshot: StateFlow<BatterySnapshot> = batteryIntelligence.snapshot
    private val _autoDisableBatterySaver = MutableStateFlow(
        prefs.getBoolean("auto_disable_battery_saver_on_charging", true)
    )
    val autoDisableBatterySaverOnCharging: StateFlow<Boolean> = _autoDisableBatterySaver.asStateFlow()

    private val _appTheme = MutableStateFlow(
        ThemePreferences.read(application)
    )
    val appTheme: StateFlow<AppThemeOption> = _appTheme.asStateFlow()

    private val _islamicGreetingsEnabled = MutableStateFlow(
        prefs.getBoolean("islamic_greetings_enabled", true)
    )
    val islamicGreetingsEnabled: StateFlow<Boolean> = _islamicGreetingsEnabled.asStateFlow()

    // Location State
    private val _latitude = MutableStateFlow(prefs.getFloat("saved_lat", 51.4769f).toDouble())
    val latitude: StateFlow<Double> = _latitude.asStateFlow()

    private val _longitude = MutableStateFlow(prefs.getFloat("saved_lng", -0.0005f).toDouble())
    val longitude: StateFlow<Double> = _longitude.asStateFlow()

    private val _placeName = MutableStateFlow(
        prefs.getString(
            "saved_place_name",
            "Royal Observatory, Greenwich, London, United Kingdom"
        ) ?: "Royal Observatory, Greenwich, London, United Kingdom"
    )
    val placeName: StateFlow<String> = _placeName.asStateFlow()

    // Calculation Parameters
    private val _calcMethod = MutableStateFlow(prefs.getInt("saved_calc_method", 0))
    val calcMethod: StateFlow<Int> = _calcMethod.asStateFlow()

    private val _asrMadhab = MutableStateFlow(prefs.getInt("saved_asr_madhab", 1))
    val asrMadhab: StateFlow<Int> = _asrMadhab.asStateFlow()

    // Sensors
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val compassSensor = CompassSensor(application)
    val compassReading: StateFlow<CompassReading?> = compassSensor.reading

    private val _rawMagX = MutableStateFlow(0f)
    val rawMagX: StateFlow<Float> = _rawMagX.asStateFlow()

    private val _rawMagY = MutableStateFlow(0f)
    val rawMagY: StateFlow<Float> = _rawMagY.asStateFlow()

    private val _rawMagZ = MutableStateFlow(0f)
    val rawMagZ: StateFlow<Float> = _rawMagZ.asStateFlow()

    private val _magAccuracy = MutableStateFlow(0)
    val magAccuracy: StateFlow<Int> = _magAccuracy.asStateFlow()

    // Alerts
    private val _prayerAlerts = MutableStateFlow<Map<String, PrayerAlertSetting>>(emptyMap())
    val prayerAlerts: StateFlow<Map<String, PrayerAlertSetting>> = _prayerAlerts.asStateFlow()
    private val _alertsMutedToday = MutableStateFlow(
        prefs.getString("alerts_muted_date", null) ==
            Instant.ofEpochMilli(System.currentTimeMillis())
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .toString()
    )
    val alertsMutedToday: StateFlow<Boolean> = _alertsMutedToday.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    init {
        loadSavedAlerts()
        startClockTicker()
        syncNtpTime()
        compassSensor.setLocation(_latitude.value, _longitude.value)
        compassSensor.start()
        TravelDetection.schedule(application)
    }

    private fun loadSavedAlerts() {
        val defaultAlerts = mapOf(
            "fajr" to PrayerAlertSetting(
                id = "fajr",
                name = "Fajr",
                icon = "🌅",
                enabled = prefs.getBoolean("alert_fajr", true),
                sound = prefs.getString("sound_fajr", "makkah_adhan") ?: "makkah_adhan"
            ),
            "sunrise" to PrayerAlertSetting(
                id = "sunrise",
                name = "Sunrise",
                icon = "☀️",
                enabled = prefs.getBoolean("alert_sunrise", false),
                sound = prefs.getString("sound_sunrise", "soft_beep") ?: "soft_beep"
            ),
            "dhuhr" to PrayerAlertSetting(
                id = "dhuhr",
                name = "Dhuhr",
                icon = "☀️",
                enabled = prefs.getBoolean("alert_dhuhr", true),
                sound = prefs.getString("sound_dhuhr", "madinah_adhan") ?: "madinah_adhan"
            ),
            "asr" to PrayerAlertSetting(
                id = "asr",
                name = "Asr",
                icon = "🌤️",
                enabled = prefs.getBoolean("alert_asr", true),
                sound = prefs.getString("sound_asr", "alaqsa_adhan") ?: "alaqsa_adhan"
            ),
            "maghrib" to PrayerAlertSetting(
                id = "maghrib",
                name = "Maghrib",
                icon = "🌇",
                enabled = prefs.getBoolean("alert_maghrib", true),
                sound = prefs.getString("sound_maghrib", "makkah_adhan") ?: "makkah_adhan"
            ),
            "isha" to PrayerAlertSetting(
                id = "isha",
                name = "Isha",
                icon = "🌌",
                enabled = prefs.getBoolean("alert_isha", true),
                sound = prefs.getString("sound_isha", "madinah_adhan") ?: "madinah_adhan"
            )
        )
        _prayerAlerts.value = defaultAlerts
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                _currentTime.value = System.currentTimeMillis() + _ntpOffset.value
                delay((if (_batterySaver.value) 60_000L else 1_000L).milliseconds)
            }
        }
    }

    fun setBatterySaver(enabled: Boolean) {
        _batterySaver.value = enabled
        prefs.edit { putBoolean("battery_saver", enabled) }
    }

    fun setAutoDisableBatterySaverOnCharging(enabled: Boolean) {
        _autoDisableBatterySaver.value = enabled
        prefs.edit { putBoolean("auto_disable_battery_saver_on_charging", enabled) }
    }

    fun setAppTheme(theme: AppThemeOption) {
        _appTheme.value = theme
        ThemePreferences.write(getApplication(), theme)
    }

    fun setIslamicGreetingsEnabled(enabled: Boolean) {
        _islamicGreetingsEnabled.value = enabled
        prefs.edit { putBoolean("islamic_greetings_enabled", enabled) }
    }

    fun syncNtpTime() {
        viewModelScope.launch(Dispatchers.IO) {
            _ntpStatus.value = "Syncing..."
            try {
                val offset = fetchNtpOffset("time.google.com") ?: fetchNtpOffset("pool.ntp.org")
                if (offset == null) {
                    _ntpStatus.value = "Local"
                } else {
                    _ntpOffset.value = offset
                    prefs.edit { putLong("saved_ntp_offset", offset) }
                    _ntpStatus.value = "Synced"
                }
            } catch (_: Exception) {
                _ntpStatus.value = "Local"
            }
        }
    }

    private fun fetchNtpOffset(ntpHost: String): Long? {
        return try {
            val socket = DatagramSocket()
            socket.soTimeout = 3000
            val address = InetAddress.getByName(ntpHost)
            val buffer = ByteArray(48)
            buffer[0] = 0x1B.toByte()

            val request = DatagramPacket(buffer, buffer.size, address, 123)
            val t0 = System.currentTimeMillis()
            socket.send(request)

            val response = DatagramPacket(buffer, buffer.size)
            socket.receive(response)
            val t3 = System.currentTimeMillis()
            socket.close()

            var seconds = 0L
            for (i in 40..43) {
                seconds = (seconds shl 8) or (buffer[i].toLong() and 0xFF)
            }
            val serverMillis = (seconds - 2208988800L) * 1000L
            val roundTrip = t3 - t0
            (serverMillis + (roundTrip / 2)) - t3
        } catch (_: Exception) {
            null
        }
    }

    fun setLocation(lat: Double, lng: Double, name: String) {
        updateLocation(lat, lng, name)
    }

    fun updateLocation(lat: Double, lng: Double, name: String) {
        _latitude.value = lat
        _longitude.value = lng
        val resolvedName = com.parkcircus.prayerapp.core.OfflineLocationLookup.resolve(lat, lng, name)
        _placeName.value = resolvedName
        compassSensor.setLocation(lat, lng)
        HapticFeedback.success(getApplication())
        prefs.edit {
            putFloat("saved_lat", lat.toFloat())
            putFloat("saved_lng", lng.toFloat())
            putString("saved_place_name", resolvedName)
        }
    }

    fun updateCalculationParameters(methodId: Int, madhabId: Int) {
        _calcMethod.value = methodId
        _asrMadhab.value = madhabId
        prefs.edit {
            putInt("saved_calc_method", methodId)
            putInt("saved_asr_madhab", madhabId)
        }
    }

    fun togglePrayerAlert(prayerId: String, enabled: Boolean) {
        val current = _prayerAlerts.value.toMutableMap()
        current[prayerId]?.let {
            current[prayerId] = it.copy(enabled = enabled)
            _prayerAlerts.value = current
            prefs.edit { putBoolean("alert_$prayerId", enabled) }
        }
    }

    fun setPrayerAlertSound(prayerId: String, sound: String) {
        val current = _prayerAlerts.value.toMutableMap()
        current[prayerId]?.let {
            current[prayerId] = it.copy(sound = sound)
            _prayerAlerts.value = current
            prefs.edit { putString("sound_$prayerId", sound) }
        }
    }

    fun setAllPrayerAlerts(enabled: Boolean) {
        val current = _prayerAlerts.value.toMutableMap()
        current.keys.forEach { key ->
            current[key]?.let {
                current[key] = it.copy(enabled = enabled)
                prefs.edit { putBoolean("alert_$key", enabled) }
            }
        }
        _prayerAlerts.value = current
    }

    fun isAlertsMutedForToday(epochMs: Long = System.currentTimeMillis()): Boolean {
        val today = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalDate().toString()
        return prefs.getString("alerts_muted_date", null) == today
    }

    fun muteAllAlertsForToday(context: Context) {
        val today = Instant.ofEpochMilli(_currentTime.value)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toString()
        prefs.edit { putString("alerts_muted_date", today) }
        _alertsMutedToday.value = true
        PrayerScheduler.cancelAllAlarms(context)
        stopAdhanAudio()
    }

    fun unmuteAllAlertsForToday(context: Context, prayers: List<PrayerScheduleItem>) {
        prefs.edit { remove("alerts_muted_date") }
        _alertsMutedToday.value = false
        scheduleNotifications(context, prayers)
    }

    fun stopAdhanAudio() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
    }

    fun startMagnetometerCalibration() {
        sensorManager?.let { sm ->
            magSensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
            accelSensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        }
    }

    fun stopMagnetometerCalibration() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            _rawMagX.value = event.values[0]
            _rawMagY.value = event.values[1]
            _rawMagZ.value = event.values[2]
            _magAccuracy.value = event.accuracy
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
            _magAccuracy.value = accuracy
        }
    }

    fun calculatePrayerSchedule(
        lat: Double,
        lng: Double,
        epochMs: Long,
        methodParam: Any,
        madhabParam: Any
    ): List<PrayerScheduleItem> {
        val methodId = when (methodParam) {
            is CalculationMethod -> methodParam.id
            is Int -> methodParam
            else -> 0
        }
        val madhabId = when (madhabParam) {
            is Madhab -> madhabParam.id
            is Int -> madhabParam
            else -> 1
        }

        val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)

        val b = (360.0 / 365.0) * (dayOfYear - 81) * (PI / 180.0)
        val declination = 23.45 * sin(b)
        val declRad = declination * (PI / 180.0)
        val latRad = lat * (PI / 180.0)

        val bEoT = (360.0 / 365.0) * (dayOfYear - 81) * (PI / 180.0)
        val eot = 9.87 * sin(2 * bEoT) - 7.53 * cos(bEoT) - 1.5 * sin(bEoT)

        val noonUtcHours = 12.0 - (lng / 15.0) - (eot / 60.0)

        val fajrAngle = when (methodId) {
            0 -> 18.5
            1 -> 18.0
            2 -> 15.0
            3 -> 19.5
            4 -> 18.0
            5 -> 12.0
            6 -> 18.0
            7 -> 18.0
            8 -> 17.7
            9 -> 16.0
            else -> 18.0
        }

        val ishaAngle = when (methodId) {
            1 -> 17.0
            2 -> 15.0
            3 -> 17.5
            4 -> 18.0
            5 -> 12.0
            6 -> 17.5
            8 -> 14.0
            9 -> 14.0
            else -> 17.0
        }

        fun getHourAngle(altitudeDeg: Double): Double {
            val altRad = altitudeDeg * (PI / 180.0)
            val cosH = (sin(altRad) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return acos(clamped) * (180.0 / PI) / 15.0
        }

        val fajrHa = getHourAngle(-fajrAngle)
        val sunriseHa = getHourAngle(-0.833)

        val shadowMultiplier = if (madhabId == 2) 2.0 else 1.0
        val asrAltRad = atan(1.0 / (shadowMultiplier + tan(abs(latRad - declRad))))
        val asrAltDeg = asrAltRad * (180.0 / PI)
        val asrHa = getHourAngle(asrAltDeg)

        val fajrUtc = noonUtcHours - fajrHa
        val sunriseUtc = noonUtcHours - sunriseHa
        val dhuhrUtc = noonUtcHours + (2.0 / 60.0)
        val asrUtc = noonUtcHours + asrHa
        val maghribUtc = noonUtcHours + sunriseHa

        val ishaUtc = when (methodId) {
            0 -> maghribUtc + 1.5
            7 -> maghribUtc + 1.5
            else -> noonUtcHours + getHourAngle(-ishaAngle)
        }

        fun utcHoursToEpoch(hours: Double): Long {
            val localDate = Instant.ofEpochMilli(epochMs)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            val utcMidnight = localDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
            return utcMidnight + (hours * 3600000.0).toLong()
        }

        val now = epochMs

        return listOf(
            PrayerScheduleItem("Fajr", utcHoursToEpoch(fajrUtc), "🌅", utcHoursToEpoch(fajrUtc) < now),
            PrayerScheduleItem("Sunrise", utcHoursToEpoch(sunriseUtc), "☀️", utcHoursToEpoch(sunriseUtc) < now),
            PrayerScheduleItem("Dhuhr", utcHoursToEpoch(dhuhrUtc), "☀️", utcHoursToEpoch(dhuhrUtc) < now),
            PrayerScheduleItem("Asr", utcHoursToEpoch(asrUtc), "🌤️", utcHoursToEpoch(asrUtc) < now),
            PrayerScheduleItem("Maghrib", utcHoursToEpoch(maghribUtc), "🌇", utcHoursToEpoch(maghribUtc) < now),
            PrayerScheduleItem("Isha", utcHoursToEpoch(ishaUtc), "🌌", utcHoursToEpoch(ishaUtc) < now)
        )
    }

    fun calculateQiblaCompass(lat: Double, lng: Double): QiblaInfo {
        val meccaLat = 21.4225 * (PI / 180.0)
        val meccaLng = 39.8262 * (PI / 180.0)
        val userLat = lat * (PI / 180.0)
        val userLng = lng * (PI / 180.0)

        val dLng = meccaLng - userLng
        val y = sin(dLng)
        val x = cos(userLat) * tan(meccaLat) - sin(userLat) * cos(dLng)
        var qiblaBearing = atan2(y, x) * (180.0 / PI)
        qiblaBearing = (qiblaBearing + 360.0) % 360.0

        val dLat = meccaLat - userLat
        val a = sin(dLat / 2).pow(2) + cos(userLat) * cos(meccaLat) * sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val distanceKm = 6371.0 * c

        return QiblaInfo(qiblaBearing, distanceKm)
    }

    fun getDualCalendarDates(epochMs: Long, locale: Locale = Locale.getDefault()): Pair<String, String> {
        return HijriCalendarEngine.getDualCalendarDates(epochMs, locale)
    }

    fun scheduleNotifications(context: Context, prayers: List<PrayerScheduleItem>) {
        val soundPrefs = _prayerAlerts.value.mapValues { it.value.sound }
        val mutedForToday = isAlertsMutedForToday()
        val enabledMap = _prayerAlerts.value.mapValues { it.value.enabled && !mutedForToday }
        PrayerScheduler.cancelAllAlarms(context)
        PrayerScheduler.scheduleAlarms(context, prayers, soundPrefs, enabledMap)
    }

    @Suppress("unused")
    fun calendarIntent(prayer: PrayerScheduleItem) =
        PrayerCalendarExporter.calendarIntent(prayer)

    @Suppress("unused")
    fun calendarFileIntent(context: Context, prayers: List<PrayerScheduleItem>) =
        PrayerCalendarExporter.createIcs(context, prayers)

    @Suppress("DiscouragedApi")
    fun playAdhanSample(context: Context, soundKey: String) {
        try {
            mediaPlayer?.release()
            val resName = when (soundKey) {
                "madinah_adhan" -> "azan2"
                "alaqsa_adhan" -> "azan3"
                else -> "azan1"
            }
            val resId = context.resources.getIdentifier(resName, "raw", context.packageName)
            if (resId != 0) {
                mediaPlayer = MediaPlayer.create(context, resId)
                mediaPlayer?.start()
            }
        } catch (_: Exception) {
            // Graceful fallback
        }
    }

    override fun onCleared() {
        stopMagnetometerCalibration()
        compassSensor.stop()
        batteryIntelligence.close()
        stopAdhanAudio()
    }
}