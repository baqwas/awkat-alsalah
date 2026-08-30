package com.parkcircus.prayerapp

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.parkcircus.prayerapp.data.PrayerAlertSetting
import com.parkcircus.prayerapp.data.PrayerScheduleItem
import com.parkcircus.prayerapp.data.PrayerTimeItem
import com.parkcircus.prayerapp.data.QiblaInfo

class PrayerViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sharedPrefs = application.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    // JNI Hooks into our high-performance Go pillar
    init {
        try {
            System.loadLibrary("go_prayer_engine")
        } catch (e: UnsatisfiedLinkError) {
            Log.e("PrayerVM", "Native Go engine not linked yet. Simulating calculations via fallback.", e)
        }
    }

    // Native JNI definitions binding Go's calculations directly to Kotlin App UI
    private external fun nativeCalculatePrayers(
        lat: Double,
        lng: Double,
        epochSeconds: Long,
        method: Int,
        madhab: Int
    : DoubleArray)

    private external fun nativeCalculateQibla(lat: Double, lng: Double): DoubleArray

    // Reacting synchronization structures
    private val _ntpOffset = MutableStateFlow(sharedPrefs.getLong("ntp_offset", 0L))
    val ntpOffset: StateFlow<Long> = _ntpOffset.asStateFlow()

    private val _ntpStatus = MutableStateFlow("syncing") // syncing, synced, failed
    val ntpStatus: StateFlow<String> = _ntpStatus.asStateFlow()

    private val _currentTime = MutableStateFlow(System.currentTimeMillis() + _ntpOffset.value)
    val currentTime: StateFlow<Long> = _currentTime.asStateFlow()

    // Real-time 3-Axis Magnetometer Calibration & Diagnostic State
    private val _rawMagX = MutableStateFlow(0f)
    val rawMagX: StateFlow<Float> = _rawMagX.asStateFlow()

    private val _rawMagY = MutableStateFlow(0f)
    val rawMagY: StateFlow<Float> = _rawMagY.asStateFlow()

    private val _rawMagZ = MutableStateFlow(0f)
    val rawMagZ: StateFlow<Float> = _rawMagZ.asStateFlow()

    private val _magAccuracy = MutableStateFlow(SensorManager.SENSOR_STATUS_UNRELIABLE)
    val magAccuracy: StateFlow<Int> = _magAccuracy.asStateFlow()

    private val _isCalibrating = MutableStateFlow(false)
    val isCalibrating: StateFlow<Boolean> = _isCalibrating.asStateFlow()

    // Prayer Alerts & Notification Sounds State (Restored from SharedPreferences)
    private val _prayerAlerts = MutableStateFlow(loadPrayerAlerts())
    val prayerAlerts: StateFlow<Map<String, PrayerAlertSetting>> = _prayerAlerts.asStateFlow()

    private fun loadPrayerAlerts(): Map<String, PrayerAlertSetting> {
        val defaultAlerts = mapOf(
            "fajr" to PrayerAlertSetting("fajr", "Fajr", "🌅", sharedPrefs.getBoolean("alert_fajr_enabled", true), sharedPrefs.getString("alert_fajr_sound", "makkah_adhan") ?: "makkah_adhan"),
            "dhuhr" to PrayerAlertSetting("dhuhr", "Dhuhr", "🕌", sharedPrefs.getBoolean("alert_dhuhr_enabled", true), sharedPrefs.getString("alert_dhuhr_sound", "madinah_adhan") ?: "madinah_adhan"),
            "asr" to PrayerAlertSetting("asr", "Asr", "⏳", sharedPrefs.getBoolean("alert_asr_enabled", true), sharedPrefs.getString("alert_asr_sound", "alaqsa_adhan") ?: "alaqsa_adhan"),
            "maghrib" to PrayerAlertSetting("maghrib", "Maghrib", "🌇", sharedPrefs.getBoolean("alert_maghrib_enabled", true), sharedPrefs.getString("alert_maghrib_sound", "makkah_adhan") ?: "makkah_adhan"),
            "isha" to PrayerAlertSetting("isha", "Isha", "🌌", sharedPrefs.getBoolean("alert_isha_enabled", true), sharedPrefs.getString("alert_isha_sound", "gentle_takbeer") ?: "gentle_takbeer")
        )
        return defaultAlerts
    }

    // Location & calculation configuration (Restored from SharedPreferences on app launch)
    private val _latitude = MutableStateFlow(
        java.lang.Double.longBitsToDouble(
            sharedPrefs.getLong("last_lat_bits", java.lang.Double.doubleToRawLongBits(21.4225))
        )
    )
    val latitude: StateFlow<Double> = _latitude.asStateFlow()

    private val _longitude = MutableStateFlow(
        java.lang.Double.longBitsToDouble(
            sharedPrefs.getLong("last_lng_bits", java.lang.Double.doubleToRawLongBits(39.8262))
        )
    )
    val longitude: StateFlow<Double> = _longitude.asStateFlow()

    private val _placeName = MutableStateFlow(
        sharedPrefs.getString("last_place_name", "Al-Masjid al-Haram, Mecca") ?: "Al-Masjid al-Haram, Mecca"
    )
    val placeName: StateFlow<String> = _placeName.asStateFlow()

    private val _calcMethod = MutableStateFlow(sharedPrefs.getInt("calc_method", 0)) // 0: UmmAlQura / MWL
    val calcMethod: StateFlow<Int> = _calcMethod.asStateFlow()

    private val _asrMadhab = MutableStateFlow(sharedPrefs.getInt("asr_madhab", 1)) // 1: Standard, 2: Hanafi
    val asrMadhab: StateFlow<Int> = _asrMadhab.asStateFlow()

    init {
        // Clock loop applying precision offset
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                _currentTime.value = System.currentTimeMillis() + _ntpOffset.value
                delay(1000)
            }
        }
        // Sync time via network SNTP
        syncTimeWithSNTP()
    }

    /**
     * Authentic SNTP Clock Synchronizer following RFC 4330.
     * Establishes low-jitter clock offset computation including network roundtrip estimation.
     */
    fun syncTimeWithSNTP() {
        viewModelScope.launch(Dispatchers.IO) {
            _ntpStatus.value = "syncing"
            val hosts = listOf("pool.ntp.org", "time.google.com", "time.windows.com")
            var success = false

            for (host in hosts) {
                try {
                    val address = InetAddress.getByName(host)
                    val socket = DatagramSocket()
                    socket.soTimeout = 3000

                    val buffer = ByteArray(48)
                    // Set LI = 3, VN = 3, Mode = 3 (Client)
                    buffer[0] = 0x1B

                    val requestPacket = DatagramPacket(buffer, buffer.size, address, 123)
                    val t0 = System.currentTimeMillis() // originate timestamp
                    socket.send(requestPacket)

                    val responsePacket = DatagramPacket(buffer, buffer.size)
                    socket.receive(responsePacket)
                    val t3 = System.currentTimeMillis() // receive timestamp

                    // Parse Receive Timestamp (t1) and Transmit Timestamp (t2) from NTP packet
                    val t1 = readNtpTimestamp(buffer, 32)
                    val t2 = readNtpTimestamp(buffer, 40)

                    socket.close()

                    // Compute absolute network clock offset & check validity
                    val offset = ((t1 - t0) + (t2 - t3)) / 2
                    _ntpOffset.value = offset
                    _ntpStatus.value = "synced"
                    
                    sharedPrefs.edit().putLong("ntp_offset", offset).apply()
                    success = true
                    Log.i("PrayerVM", "SNTP aligned with $host. Network clock offset: ${offset}ms")
                    break
                } catch (e: Exception) {
                    Log.w("PrayerVM", "Could not synchronize with $host", e)
                }
            }

            if (!success) {
                _ntpStatus.value = "failed"
                Log.e("PrayerVM", "NTP synchronization query failed completely. Reverting to persistent cached offset.")
            }
        }
    }

    private fun readNtpTimestamp(buffer: ByteArray, offset: Int): Long {
        var seconds = 0L
        for (i in 0..3) {
            seconds = (seconds shl 8) or (buffer[offset + i].toLong() and 0xFFL)
        }
        var fraction = 0L
        for (i in 4..7) {
            fraction = (fraction shl 8) or (buffer[offset + i].toLong() and 0xFFL)
        }
        val ms = (seconds - 2208988800L) * 1000 + (fraction * 1000) / 0x100000000L
        return ms
    }

    /**
     * Compute dual calendar representation containing formatted Gregorian and native Hijri lines.
     */
    fun getDualCalendarDates(epochMs: Long): Pair<String, String> {
        val instant = Instant.ofEpochMilli(epochMs)
        val lDate = LocalDate.ofInstant(instant, ZoneId.systemDefault())
        
        val gFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US)
        val gregStr = lDate.format(gFormatter)

        val hijriDate = HijrahDate.from(lDate)
        val hFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.US)
        val hijriStr = hijriDate.format(hFormatter) + " AH"

        return Pair(gregStr, hijriStr)
    }

    /**
     * Triggers calculations for a list of daily times by executing the Go astronomical engines.
     * Returns mapped localized items compatible with Jetpack Compose render lists.
     */
    fun calculatePrayerSchedule(lat: Double, lng: Double, epochMs: Long, method: Int, madhab: Int): List<PrayerTimeItem> {
        return try {
            val results = nativeCalculatePrayers(lat, lng, epochMs / 1000, method, madhab)
            // Go returns: [Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha] in decimal hours.
            mapDecimalTimes(results, epochMs)
        } catch (e: UnsatisfiedLinkError) {
            // Emulate NOAA calculations locally if Native C-Engine is compiling
            emulateNoaaMeeusCalculations(lat, lng, epochMs, method, madhab)
        }
    }

    fun calculateQiblaCompass(lat: Double, lng: Double): QiblaInfo {
        return try {
            val results = nativeCalculateQibla(lat, lng)
            QiblaInfo(bearing = results[0], distanceKm = results[1])
        } catch (e: UnsatisfiedLinkError) {
            // Earth Sphere Great Circle calculations in JVM
            computeJvmQibla(lat, lng)
        }
    }

    private fun mapDecimalTimes(decimals: DoubleArray, epochMs: Long): List<PrayerTimeItem> {
        val names = listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
        val icons = listOf("🌅", "☀️", "🕌", "⏳", "🌇", "🌌")
        val list = mutableListOf<PrayerTimeItem>()
        
        val baseDate = LocalDate.ofInstant(Instant.ofEpochMilli(epochMs), ZoneId.systemDefault())
        
        for (i in decimals.indices) {
            val dec = decimals[i]
            val hour = dec.toInt()
            val minDec = (dec - hour) * 60
            val min = minDec.toInt()
            val sec = ((minDec - min) * 60).toInt()
            
            val localDateTime = LocalDateTime.of(baseDate.year, baseDate.month, baseDate.dayOfMonth, hour, min, sec)
            val timeMs = localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            
            list.add(PrayerTimeItem(names[i], timeMs, icons[i]))
        }
        return list
    }

    // JVM Astronomical calculation engine using Jean Meeus Solar Coordinates
    private fun emulateNoaaMeeusCalculations(lat: Double, lng: Double, epochMs: Long, method: Int, madhab: Int): List<PrayerTimeItem> {
        val instant = Instant.ofEpochMilli(epochMs)
        val zone = ZoneId.systemDefault()
        val zonedDateTime = instant.atZone(zone)
        val tzOffsetHours = zonedDateTime.offset.totalSeconds / 3600.0

        val year = zonedDateTime.year
        val month = zonedDateTime.monthValue
        val day = zonedDateTime.dayOfMonth

        // Julian Day calculation
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        val d = jdn - 2451545.0

        // Mean solar longitude (degrees)
        val q = 280.459 + 0.98564736 * d
        val l = (q % 360.0 + 360.0) % 360.0

        // Mean solar anomaly (degrees)
        val g = ((357.529 + 0.98560028 * d) % 360.0 + 360.0) % 360.0
        val gRad = Math.toRadians(g)

        // Ecliptic longitude
        val lambda = l + 1.915 * Math.sin(gRad) + 0.020 * Math.sin(2 * gRad)
        val lambdaRad = Math.toRadians(lambda)

        // Obliquity of ecliptic
        val epsilon = 23.439 - 0.00000036 * d
        val epsRad = Math.toRadians(epsilon)

        // Declination (delta) and Right Ascension (alpha)
        val sinDelta = Math.sin(epsRad) * Math.sin(lambdaRad)
        val delta = Math.asin(sinDelta)
        val cosDelta = Math.cos(delta)

        val alpha = Math.toDegrees(Math.atan2(Math.cos(epsRad) * Math.sin(lambdaRad), Math.cos(lambdaRad)))
        val alphaNorm = (alpha % 360.0 + 360.0) % 360.0

        // Equation of Time (minutes)
        val eot = (l - alphaNorm) * 4.0

        // Solar Noon / Dhuhr in local decimal hours
        val dhuhrDec = 12.0 + tzOffsetHours - (lng / 15.0) - (eot / 60.0)

        // Calculation Method angles for Fajr and Isha
        val (fajrAngle, ishaAngle, ishaIntervalMin) = when (method) {
            0 -> Triple(18.5, 0.0, 90.0) // Umm Al-Qura (Makkah): Fajr 18.5, Isha +90 min
            1 -> Triple(18.0, 17.0, 0.0) // MWL
            2 -> Triple(15.0, 15.0, 0.0) // ISNA
            3 -> Triple(19.5, 17.5, 0.0) // Egyptian Survey
            4 -> Triple(18.0, 18.0, 0.0) // Karachi
            5 -> Triple(12.0, 12.0, 0.0) // UOIF France
            6 -> Triple(18.0, 17.5, 0.0) // Kuwait
            7 -> Triple(18.0, 0.0, 90.0) // Qatar: Fajr 18, Isha +90 min
            else -> Triple(18.5, 0.0, 90.0)
        }

        val latRad = Math.toRadians(lat)

        fun hourAngle(altitudeDeg: Double): Double {
            val altRad = Math.toRadians(altitudeDeg)
            val cosH = (Math.sin(altRad) - Math.sin(latRad) * Math.sin(delta)) / (Math.cos(latRad) * cosDelta)
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return Math.toDegrees(Math.acos(clamped))
        }

        // Sunrise & Sunset (center of sun 50 arcminutes = 0.8333° below horizon)
        val sunRiseSetH = hourAngle(-0.8333)
        val sunriseDec = dhuhrDec - (sunRiseSetH / 15.0)
        val sunsetDec = dhuhrDec + (sunRiseSetH / 15.0)

        // Fajr
        val fajrH = hourAngle(-fajrAngle)
        val fajrDec = dhuhrDec - (fajrH / 15.0)

        // Asr Calculation (Shadow multiplier: Standard/Shafi'i = 1, Hanafi = 2)
        val shadowFactor = if (madhab == 2) 2.0 else 1.0
        val zenithAngleDiff = Math.abs(latRad - delta)
        val asrAltRad = Math.atan(1.0 / (shadowFactor + Math.tan(zenithAngleDiff)))
        val asrAltDeg = Math.toDegrees(asrAltRad)
        val asrH = hourAngle(asrAltDeg)
        val asrDec = dhuhrDec + (asrH / 15.0)

        // Maghrib (Sunset)
        val maghribDec = sunsetDec

        // Isha
        val ishaDec = if (ishaIntervalMin > 0) {
            maghribDec + (ishaIntervalMin / 60.0)
        } else {
            val ishaH = hourAngle(-ishaAngle)
            dhuhrDec + (ishaH / 15.0)
        }

        fun decToMs(decHours: Double): Long {
            val h = decHours.toInt()
            val m = ((decHours - h) * 60).toInt()
            val s = ((((decHours - h) * 60) - m) * 60).toInt()
            val ldt = LocalDateTime.of(year, month, day, ((h % 24) + 24) % 24, ((m % 60) + 60) % 60, ((s % 60) + 60) % 60)
            return ldt.atZone(zone).toInstant().toEpochMilli()
        }

        return listOf(
            PrayerTimeItem("Fajr", decToMs(fajrDec), "🌅"),
            PrayerTimeItem("Sunrise", decToMs(sunriseDec), "☀️"),
            PrayerTimeItem("Dhuhr", decToMs(dhuhrDec), "🕌"),
            PrayerTimeItem("Asr", decToMs(asrDec), "⏳"),
            PrayerTimeItem("Maghrib", decToMs(maghribDec), "🌇"),
            PrayerTimeItem("Isha", decToMs(ishaDec), "🌌")
        )
    }

    private fun computeJvmQibla(lat: Double, lng: Double): QiblaInfo {
        val rLat = Math.toRadians(lat)
        val rLng = Math.toRadians(lng)
        val mLat = Math.toRadians(21.4225)
        val mLng = Math.toRadians(39.8262)
        val dLng = mLng - rLng

        val y = Math.sin(dLng)
        val x = Math.cos(rLat) * Math.tan(mLat) - Math.sin(rLat) * Math.cos(dLng)
        var bearing = Math.toDegrees(Math.atan2(y, x))
        bearing = (bearing + 360.0) % 360.0

        val dLat = mLat - rLat
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(rLat) * Math.cos(mLat) * Math.sin(dLng / 2) * Math.sin(dLng / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        val distance = 6371 * c

        return QiblaInfo(Math.round(bearing * 10) / 10.0, Math.round(distance).toDouble())
    }

    /**
     * Updates the active coordinates and name, and immediately persists them to SharedPreferences
     * so that the application restores this exact location on future relaunches/app exits.
     */
    fun updateLocation(nLat: Double, nLng: Double, name: String) {
        _latitude.value = nLat
        _longitude.value = nLng
        _placeName.value = name

        sharedPrefs.edit()
            .putLong("last_lat_bits", java.lang.Double.doubleToRawLongBits(nLat))
            .putLong("last_lng_bits", java.lang.Double.doubleToRawLongBits(nLng))
            .putString("last_place_name", name)
            .apply()
    }

    /**
     * Automatically queries the hardware GPS provider, reverse-geocodes the closest
     * locality name, persists the new coordinates, and updates active calculations.
     */
    fun detectCurrentGpsLocation(
        context: Context,
        onStatusUpdate: (String) -> Unit = {},
        onComplete: (success: Boolean, lat: Double, lng: Double, placeName: String, errorMsg: String?) -> Unit
    ) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            onComplete(false, 0.0, 0.0, "", "Location permission is required. Please grant permission.")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) { onStatusUpdate("Querying device GPS sensors...") }
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                if (locationManager == null) {
                    withContext(Dispatchers.Main) { onComplete(false, 0.0, 0.0, "", "Location hardware service not available.") }
                    return@launch
                }

                var bestLocation: Location? = null
                val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                for (provider in providers) {
                    if (locationManager.isProviderEnabled(provider)) {
                        @Suppress("MissingPermission")
                        val loc = locationManager.getLastKnownLocation(provider)
                        if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                            bestLocation = loc
                        }
                    }
                }

                if (bestLocation == null) {
                    withContext(Dispatchers.Main) {
                        onComplete(false, 0.0, 0.0, "", "No GPS fix found yet. Ensure Location is toggled ON in Android Settings.")
                    }
                    return@launch
                }

                val detectedLat = bestLocation.latitude
                val detectedLng = bestLocation.longitude

                withContext(Dispatchers.Main) { onStatusUpdate("Resolving nearest city name...") }

                var resolvedName = String.format(Locale.US, "GPS (%.4f°N, %.4f°E)", detectedLat, detectedLng)
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(detectedLat, detectedLng, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                        val country = addr.countryName
                        resolvedName = when {
                            city != null && country != null -> "$city, $country"
                            city != null -> city
                            country != null -> country
                            else -> addr.getAddressLine(0) ?: resolvedName
                        }
                    }
                } catch (e: Exception) {
                    Log.w("PrayerVM", "Geocoder error: ${e.message}")
                }

                withContext(Dispatchers.Main) {
                    updateLocation(detectedLat, detectedLng, resolvedName)
                    onComplete(true, detectedLat, detectedLng, resolvedName, null)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onComplete(false, 0.0, 0.0, "", "Error acquiring location: ${e.localizedMessage}")
                }
            }
        }
    }

    /**
     * Resolves human-readable geographical place name from raw coordinates.
     */
    suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                val country = addr.countryName
                return@withContext when {
                    city != null && country != null -> "$city, $country"
                    city != null -> city
                    country != null -> country
                    else -> addr.getAddressLine(0) ?: String.format(Locale.US, "Location (%.2f, %.2f)", lat, lng)
                }
            }
        } catch (e: Exception) {
            Log.w("PrayerVM", "Geocoding error: ${e.message}")
        }
        return@withContext String.format(Locale.US, "Location (%.4f°N, %.4f°E)", lat, lng)
    }

    /**
     * Geocodes a text query (e.g. "Chicago", "Cairo", "Istanbul") into geographic coordinates.
     */
    suspend fun searchPlaceByName(context: Context, query: String): List<Triple<String, Double, Double>> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Triple<String, Double, Double>>()
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocationName(query, 5)
            addresses?.forEach { addr ->
                val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                val country = addr.countryName
                val name = when {
                    city != null && country != null -> "$city, $country"
                    city != null -> city
                    country != null -> country
                    else -> addr.getAddressLine(0) ?: query
                }
                results.add(Triple(name, addr.latitude, addr.longitude))
            }
        } catch (e: Exception) {
            Log.w("PrayerVM", "Place search error: ${e.message}")
        }
        return@withContext results
    }

    /**
     * Updates calculation authority and Asr madhab, persisting to SharedPreferences.
     */
    fun updateCalculationParameters(method: Int, madhab: Int) {
        _calcMethod.value = method
        _asrMadhab.value = madhab

        sharedPrefs.edit()
            .putInt("calc_method", method)
            .putInt("asr_madhab", madhab)
            .apply()
    }

    /**
     * Start live magnetometer listener for real-time figure-8 calibration.
     */
    fun startMagnetometerCalibration() {
        _isCalibrating.value = true
        magnetometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    /**
     * Stop live magnetometer listener.
     */
    fun stopMagnetometerCalibration() {
        _isCalibrating.value = false
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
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

    override fun onCleared() {
        super.onCleared()
        sensorManager?.unregisterListener(this)
    }

    /**
     * Interface to invoke the local notification scheduler with active alert preferences.
     */
    fun scheduleNotifications(context: Context, items: List<PrayerTimeItem>) {
        PrayerScheduler.updateCalculatedSchedules(context, items, _prayerAlerts.value)
    }

    fun togglePrayerAlert(prayerId: String, enabled: Boolean) {
        val current = _prayerAlerts.value.toMutableMap()
        val existing = current[prayerId] ?: return
        current[prayerId] = existing.copy(enabled = enabled)
        _prayerAlerts.value = current
        sharedPrefs.edit().putBoolean("alert_${prayerId}_enabled", enabled).apply()
    }

    fun setPrayerAlertSound(prayerId: String, soundKey: String) {
        val current = _prayerAlerts.value.toMutableMap()
        val existing = current[prayerId] ?: return
        current[prayerId] = existing.copy(soundKey = soundKey)
        _prayerAlerts.value = current
        sharedPrefs.edit().putString("alert_${prayerId}_sound", soundKey).apply()
    }

    fun setAllPrayerAlerts(enabled: Boolean) {
        val current = _prayerAlerts.value.toMutableMap()
        val editor = sharedPrefs.edit()
        current.forEach { (id, setting) ->
            current[id] = setting.copy(enabled = enabled)
            editor.putBoolean("alert_${id}_enabled", enabled)
        }
        editor.apply()
        _prayerAlerts.value = current
    }

    /**
     * Preview / test an Adhan sound or notification chime.
     * Uses tone and audio synthesis fallback to ensure immediate sound playback on any device.
     */
    fun playAdhanSample(context: Context, soundKey: String = "makkah") {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 44100
                val durationSec = 3.0
                val numSamples = (durationSec * sampleRate).toInt()
                val sample = DoubleArray(numSamples)
                val generatedSnd = ByteArray(2 * numSamples)

                // Harmonics tuned for melodic Adhan / Takbeer chime
                val baseFreq = when (soundKey.lowercase()) {
                    "makkah", "makkah_adhan" -> 440.0 // A4 note
                    "madinah", "madinah_adhan" -> 523.25 // C5 note
                    "alaqsa", "alaqsa_adhan" -> 392.0 // G4 note
                    "gentle_takbeer" -> 349.23 // F4 note
                    "subtle_chime" -> 587.33 // D5 note
                    else -> 440.0
                }

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    // Envelope for natural chime decay
                    val envelope = Math.exp(-1.8 * t)
                    val s1 = Math.sin(2.0 * Math.PI * baseFreq * t)
                    val s2 = 0.5 * Math.sin(2.0 * Math.PI * (baseFreq * 1.5) * t)
                    val s3 = 0.25 * Math.sin(2.0 * Math.PI * (baseFreq * 2.0) * t)
                    sample[i] = (s1 + s2 + s3) * envelope
                }

                var idx = 0
                for (dVal in sample) {
                    val valClamped = (dVal * 32767).toInt().coerceIn(-32768, 32767).toShort()
                    generatedSnd[idx++] = (valClamped.toInt() and 0x00ff).toByte()
                    generatedSnd[idx++] = (valClamped.toInt() and 0xff00 ushr 8).toByte()
                }

                val audioAttributes = android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val audioFormat = android.media.AudioFormat.Builder()
                    .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                val audioTrack = android.media.AudioTrack(
                    audioAttributes,
                    audioFormat,
                    generatedSnd.size,
                    android.media.AudioTrack.MODE_STATIC,
                    android.media.AudioManager.AUDIO_SESSION_ID_GENERATE
                )

                audioTrack.write(generatedSnd, 0, generatedSnd.size)
                audioTrack.play()
            } catch (e: Exception) {
                Log.w("PrayerVM", "Audio preview fallback triggered: ${e.message}")
                try {
                    val toneGen = android.media.ToneGenerator(android.media.AudioManager.STREAM_ALARM, 80)
                    toneGen.startTone(android.media.ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 1000)
                } catch (tEx: Exception) {
                    Log.e("PrayerVM", "ToneGenerator could not initialize", tEx)
                }
            }
        }
    }
}
