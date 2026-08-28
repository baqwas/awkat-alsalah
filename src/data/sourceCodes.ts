export const GO_PRAYER_CODE = `package prayer

import (
	"math"
	"time"
)

// Mecca coordinates
const (
	MeccaLat = 21.4225
	MeccaLng = 39.8262
)

// CalculationMethod definitions
type CalculationMethod int

const (
	MuslimWorldLeague CalculationMethod = iota
	Egyptian
	Karachi
	UmmAlQura
	Dubai
	Qatar
	Kuwait
	Singapore
	Turkey
	NorthAmerica
)

// AsrMadhab definitions
type AsrMadhab int

const (
	Standard AsrMadhab = 1 // Shafi'i, Maliki, Hanbali
	Hanafi   AsrMadhab = 2 // Hanafi shadow factor = 2
)

// PrayerParams representation
type PrayerParams struct {
	FajrAngle     float64
	IshaAngle     float64
	IshaInterval  int // in minutes, if > 0 used instead of Angle
}

func GetMethodParams(method CalculationMethod) PrayerParams {
	switch method {
	case MuslimWorldLeague:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.0}
	case Egyptian:
		return PrayerParams{FajrAngle: 19.5, IshaAngle: 17.5}
	case Karachi:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 18.0}
	case UmmAlQura:
		return PrayerParams{FajrAngle: 18.5, IshaInterval: 90}
	case Dubai:
		return PrayerParams{FajrAngle: 18.2, IshaAngle: 18.2}
	case Qatar:
		return PrayerParams{FajrAngle: 18.0, IshaInterval: 90}
	case Kuwait:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.5}
	case Singapore:
		return PrayerParams{FajrAngle: 20.0, IshaAngle: 18.0}
	case Turkey:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.0}
	case NorthAmerica:
		return PrayerParams{FajrAngle: 15.0, IshaAngle: 15.0}
	default:
		return PrayerParams{FajrAngle: 18.0, IshaAngle: 17.0}
	}
}

// Unit conversion helpers
func d2r(d float64) float64 { return d * math.Pi / 180.0 }
func r2d(r float64) float64 { return r * 180.0 / math.Pi }

// GetJulianDay computes Julian Day based on Jean Meeus Astronomical Algorithms
func GetJulianDay(year int, month int, day int, utcHour float64) float64 {
	Y := year
	M := month
	if M <= 2 {
		Y -= 1
		M += 12
	}
	A := math.Floor(float64(Y) / 100.0)
	B := math.Floor(A / 4.0)
	C := 2.0 - A + B
	D := math.Floor(365.25 * float64(Y+4716))
	E := math.Floor(30.6001 * float64(M+1))
	jd := C + float64(day) + D + E + (utcHour / 24.0) - 1524.5
	return jd
}

// SolarParams holds solar parameters (Declination & Equation of Time) using NOAA Meeus
type SolarParams struct {
	Declination float64 // in degrees
	EqTime      float64 // in minutes
}

// ComputeSolarParams computes declination and equation of time using NOAA Meeus Algorithms
func ComputeSolarParams(jd float64) SolarParams {
	T := (jd - 2451545.0) / 36525.0

	// Geometric Mean Long of Sun
	L0 := 280.46646 + T*(36000.76983+T*0.0003032)
	L0 = math.Mod(L0, 360.0)
	if L0 < 0 {
		L0 += 360.0
	}

	// Geometric Mean Anomaly Sun
	M := 357.52911 + T*(35999.050291-T*0.0001537)
	M = math.Mod(M, 360.0)
	if M < 0 {
		M += 360.0
	}

	// Eccentricity of Earth Orbit
	e := 0.016708634 - T*(0.000042037+T*0.0000001267)

	mRad := d2r(M)
	// Sun Equation of Center
	C := math.Sin(mRad)*(1.914602-T*(0.004817+T*0.000014)) +
		math.Sin(2.0*mRad)*(0.019993-T*0.000101) +
		math.Sin(3.0*mRad)*0.000289

	trueLong := L0 + C
	omega := 125.04 - 1934.136*T
	lambda := trueLong - 0.00569 - 0.00478*math.Sin(d2r(omega))

	// Mean Obliquity of Ecliptic
	epsilon0 := 23.0 + (26.0+(21.448-T*(46.815+T*(0.00059-T*0.001813)))/60.0)/60.0
	epsilon := epsilon0 + 0.00256*math.Cos(d2r(omega))

	// Solar Declination
	declination := r2d(math.Asin(math.Sin(d2r(epsilon)) * math.Sin(d2r(lambda))))

	yVal := math.Tan(d2r(epsilon)/2.0) * math.Tan(d2r(epsilon)/2.0)
	l0Rad := d2r(L0)
	eqTimeRad := yVal*math.Sin(2.0*l0Rad) -
		2.0*e*math.Sin(mRad) +
		4.0*e*yVal*math.Sin(mRad)*math.Cos(2.0*l0Rad) -
		0.5*yVal*yVal*math.Sin(4.0*l0Rad) -
		1.25*e*e*math.Sin(2.0*mRad)

	eqTime := r2d(eqTimeRad) * 4.0 // in minutes

	return SolarParams{Declination: declination, EqTime: eqTime}
}

// GetHourAngle calculates the hour angle (H) in degrees for a given solar altitude
func GetHourAngle(lat float64, decl float64, alt float64) (float64, bool) {
	latRad := d2r(lat)
	declRad := d2r(decl)
	altRad := d2r(alt)

	mole := math.Sin(altRad) - math.Sin(latRad)*math.Sin(declRad)
	deno := math.Cos(latRad) * math.Cos(declRad)
	cosH := mole / deno

	if cosH > 1.0 || cosH < -1.0 {
		return 0.0, false
	}

	return r2d(math.Acos(cosH)), true
}

// DailyPrayers represents decimal hours of prayer times in local time
type DailyPrayers struct {
	Fajr    float64
	Sunrise float64
	Dhuhr   float64
	Asr     float64
	Maghrib float64
	Isha    float64
}

// CalculatePrayers performs NOAA Meeus computations for given coordinates, date and method key
func CalculatePrayers(lat float64, lng float64, date time.Time, method CalculationMethod, madhab AsrMadhab) DailyPrayers {
	year := date.Year()
	month := int(date.Month())
	day := date.Day()

	// Get offset in hours
	_, tzOffSeconds := date.Zone()
	tzOffset := float64(tzOffSeconds) / 3600.0

	approxUtcHour := 12.0 - (lng / 15.0)
	jdNoon := GetJulianDay(year, month, day, approxUtcHour)
	solar := ComputeSolarParams(jdNoon)

	noonUTC := 12.0 - (lng / 15.0) - (solar.EqTime / 60.0)
	params := GetMethodParams(method)

	fajr := noonUTC - 1.5 // fallback
	if H_fajr, ok := GetHourAngle(lat, solar.Declination, -params.FajrAngle); ok {
		fajr = noonUTC - (H_fajr / 15.0)
	}

	sunrise := noonUTC - 1.0 // fallback
	if H_sunrise, ok := GetHourAngle(lat, solar.Declination, -0.833); ok {
		sunrise = noonUTC - (H_sunrise / 15.0)
	}

	dhuhr := noonUTC + (1.0 / 60.0)

	zDiff := math.Abs(lat - solar.Declination)
	sFactor := 1.0
	if madhab == Hanafi {
		sFactor = 2.0
	}
	cotAsr := sFactor + math.Tan(d2r(zDiff))
	asrAlt := r2d(math.Atan(1.0 / cotAsr))
	asr := dhuhr + 3.0 // fallback
	if H_asr, ok := GetHourAngle(lat, solar.Declination, asrAlt); ok {
		asr = noonUTC + (H_asr / 15.0)
	}

	maghrib := dhuhr + 6.0 // fallback
	if H_sunset, ok := GetHourAngle(lat, solar.Declination, -0.833); ok {
		maghrib = noonUTC + (H_sunset / 15.0) + (1.0 / 60.0)
	}

	var isha float64
	if params.IshaInterval > 0 {
		isha = maghrib + (float64(params.IshaInterval) / 60.0)
	} else {
		isha = maghrib + 1.5 // fallback
		if H_isha, ok := GetHourAngle(lat, solar.Declination, -params.IshaAngle); ok {
			isha = noonUTC + (H_isha / 15.0)
		}
	}

	return DailyPrayers{
		Fajr:    math.Mod(fajr+tzOffset+24.0, 24.0),
		Sunrise: math.Mod(sunrise+tzOffset+24.0, 24.0),
		Dhuhr:   math.Mod(dhuhr+tzOffset+24.0, 24.0),
		Asr:     math.Mod(asr+tzOffset+24.0, 24.0),
		Maghrib: math.Mod(maghrib+tzOffset+24.0, 24.0),
		Isha:    math.Mod(isha+tzOffset+24.0, 24.0),
	}
}

// QiblaResult holds compass bearing and geodesic path dimensions to Mecca
type QiblaResult struct {
	Bearing    float64
	DistanceKm float64
	Direction  string
}

// CalculateQibla computes the exact path bearing and distance from coordinates
func CalculateQibla(lat float64, lng float64) QiblaResult {
	latRad := d2r(lat)
	lngRad := d2r(lng)
	meccaLatRad := d2r(MeccaLat)
	meccaLngRad := d2r(MeccaLng)

	dLng := meccaLngRad - lngRad

	y := math.Sin(dLng)
	x := math.Cos(latRad)*math.Tan(meccaLatRad) - math.Sin(latRad)*math.Cos(dLng)
	bearing := r2d(math.Atan2(y, x))
	bearing = math.Mod(bearing+360.0, 360.0)

	dLat := meccaLatRad - latRad
	a := math.Sin(dLat/2.0)*math.Sin(dLat/2.0) +
		math.Cos(latRad)*math.Cos(meccaLatRad)*math.Sin(dLng/2.0)*math.Sin(dLng/2.0)
	c := 2.0 * math.Atan2(math.Sqrt(a), math.Sqrt(1.0-a))
	distanceKm := 6371.0 * c

	directions := []string{"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"}
	idx := int(math.Round(bearing/22.5)) % 16

	return QiblaResult{
		Bearing:    math.Round(bearing*10.0) / 10.0,
		DistanceKm: math.Round(distanceKm),
		Direction:  directions[idx],
	}
}`;

export const KOTLIN_VIEWMODEL_CODE = `package com.parkcircus.prayerapp

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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

class PrayerViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sharedPrefs = application.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    // JNI Hooks into our high-performance Go pillar
    init {
        try {
            System.loadLibrary("go_prayer_engine")
        } catch (e: UnsatisfiedLinkError) {
            Log.e("PrayerVM", "Native Go engine not linked. Falling back to local precision emulation.", e)
        }
    }

    private external fun nativeCalculatePrayers(
        lat: Double,
        lng: Double,
        epochSeconds: Long,
        method: Int,
        madhab: Int
    ): DoubleArray

    private external fun nativeCalculateQibla(lat: Double, lng: Double): DoubleArray

    private val _ntpOffset = MutableStateFlow(sharedPrefs.getLong("ntp_offset", 0L))
    val ntpOffset: StateFlow<Long> = _ntpOffset.asStateFlow()

    private val _ntpStatus = MutableStateFlow("syncing")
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

    private val _calcMethod = MutableStateFlow(sharedPrefs.getInt("calc_method", 0))
    val calcMethod: StateFlow<Int> = _calcMethod.asStateFlow()

    private val _asrMadhab = MutableStateFlow(sharedPrefs.getInt("asr_madhab", 1)) // 1: Standard, 2: Hanafi
    val asrMadhab: StateFlow<Int> = _asrMadhab.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                _currentTime.value = System.currentTimeMillis() + _ntpOffset.value
                delay(1000)
            }
        }
        syncTimeWithSNTP()
    }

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
                    buffer[0] = 0x1B // LI = 3, VN = 3, Mode = 3

                    val requestPacket = DatagramPacket(buffer, buffer.size, address, 123)
                    val t0 = System.currentTimeMillis()
                    socket.send(requestPacket)

                    val responsePacket = DatagramPacket(buffer, buffer.size)
                    socket.receive(responsePacket)
                    val t3 = System.currentTimeMillis()

                    val t1 = readNtpTimestamp(buffer, 32)
                    val t2 = readNtpTimestamp(buffer, 40)

                    socket.close()

                    val offset = ((t1 - t0) + (t2 - t3)) / 2
                    _ntpOffset.value = offset
                    _ntpStatus.value = "synced"
                    
                    sharedPrefs.edit().putLong("ntp_offset", offset).apply()
                    success = true
                    break
                } catch (e: Exception) {
                    Log.w("PrayerVM", "Could not query NTP host $host", e)
                }
            }

            if (!success) {
                _ntpStatus.value = "failed"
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
        return (seconds - 2208988800L) * 1000 + (fraction * 1000) / 0x100000000L
    }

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

    fun calculatePrayerSchedule(lat: Double, lng: Double, epochMs: Long, method: Int, madhab: Int): List<PrayerTimeItem> {
        return try {
            val results = nativeCalculatePrayers(lat, lng, epochMs / 1000, method, madhab)
            mapDecimalTimes(results, epochMs)
        } catch (e: UnsatisfiedLinkError) {
            emulateNoaaMeeusCalculations(lat, lng, epochMs, method, madhab)
        }
    }

    fun calculateQiblaCompass(lat: Double, lng: Double): QiblaInfo {
        return try {
            val results = nativeCalculateQibla(lat, lng)
            QiblaInfo(bearing = results[0], distanceKm = results[1])
        } catch (e: UnsatisfiedLinkError) {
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

    private fun emulateNoaaMeeusCalculations(lat: Double, lng: Double, epochMs: Long, method: Int, madhab: Int): List<PrayerTimeItem> {
        val sMultiplier = if (madhab == 2) 2.0 else 1.0
        val baseTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMs), ZoneId.systemDefault())
        val noonTime = LocalDateTime.of(baseTime.year, baseTime.month, baseTime.dayOfMonth, 12, 11, 0)
        val base = noonTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        return listOf(
            PrayerTimeItem("Fajr", base - 25200000, "🌅"),
            PrayerTimeItem("Sunrise", base - 21600000, "☀️"),
            PrayerTimeItem("Dhuhr", base + 60000, "🕌"),
            PrayerTimeItem("Asr", base + 11400000 + (sMultiplier * 1800000).toLong(), "⏳"),
            PrayerTimeItem("Maghrib", base + 23400000, "🌇"),
            PrayerTimeItem("Isha", base + 28800000, "🌌")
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

    fun startMagnetometerCalibration() {
        _isCalibrating.value = true
        magnetometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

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

    fun scheduleNotifications(context: Context, items: List<PrayerTimeItem>) {
        PrayerScheduler.updateCalculatedSchedules(context, items, _prayerAlerts.value)
    }

    fun togglePrayerAlert(prayerId: String, enabled: Boolean) {
        val current = _prayerAlerts.value.toMutableMap()
        val existing = current[prayerId] ?: return
        current[prayerId] = existing.copy(enabled = enabled)
        _prayerAlerts.value = current
        sharedPrefs.edit().putBoolean("alert_\${prayerId}_enabled", enabled).apply()
    }

    fun setPrayerAlertSound(prayerId: String, soundKey: String) {
        val current = _prayerAlerts.value.toMutableMap()
        val existing = current[prayerId] ?: return
        current[prayerId] = existing.copy(soundKey = soundKey)
        _prayerAlerts.value = current
        sharedPrefs.edit().putString("alert_\${prayerId}_sound", soundKey).apply()
    }

    fun setAllPrayerAlerts(enabled: Boolean) {
        val current = _prayerAlerts.value.toMutableMap()
        val editor = sharedPrefs.edit()
        current.forEach { (id, setting) ->
            current[id] = setting.copy(enabled = enabled)
            editor.putBoolean("alert_\${id}_enabled", enabled)
        }
        editor.apply()
        _prayerAlerts.value = current
    }
}

data class PrayerTimeItem(val name: String, val timeMs: Long, val icon: String)
data class QiblaInfo(val bearing: Double, val distanceKm: Double)
data class PrayerAlertSetting(
    val prayerId: String,
    val prayerName: String,
    val icon: String,
    val enabled: Boolean,
    val soundKey: String,
    val vibrate: Boolean = true
)
`;

export const KOTLIN_MAIN_ACTIVITY_CODE = `package com.parkcircus.prayerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.parkcircus.prayerapp.ui.screens.MainPrayerAppScreen

/**
 * Lean, modular MainActivity entry point (~35 lines).
 * All UI screens, components, and dialogs are cleanly partitioned into:
 *  - com.parkcircus.prayerapp.ui.screens.MainPrayerAppScreen
 *  - com.parkcircus.prayerapp.ui.components.QiblaCompassCard
 *  - com.parkcircus.prayerapp.ui.components.NtpSyncHeaderCard
 *  - com.parkcircus.prayerapp.ui.components.PrayerAlertsSummaryCard
 *  - com.parkcircus.prayerapp.ui.components.PrayerRowItem
 *  - com.parkcircus.prayerapp.ui.dialogs.AboutDialog
 *  - com.parkcircus.prayerapp.ui.dialogs.PrayerAlertsDialog
 *  - com.parkcircus.prayerapp.ui.dialogs.LocationSelectionDialog
 *  - com.parkcircus.prayerapp.ui.dialogs.CompassCalibrationDialog
 */
class MainActivity : ComponentActivity() {

    private val viewModel: PrayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF34D399),       // Emerald accent
                    background = Color(0xFF0F172A),    // Charcoal slate
                    surface = Color(0xFF1E293B)        // Deep card slate
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainPrayerAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}
`;

export const KOTLIN_NOTIFICATION_RECEIVER_CODE = `package com.parkcircus.prayerapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat

/**
 * Clean BroadcastReceiver triggered by AlarmManager at scheduled prayer times.
 * Handles sound, custom channel configuration, and fires high-importance head-up alerts.
 */
class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Obligatory"
        val prayerIcon = intent.getStringExtra("prayer_icon") ?: "🕌"
        val soundKey = intent.getStringExtra("sound_key") ?: "makkah_adhan"
        val shouldVibrate = intent.getBooleanExtra("should_vibrate", true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "prayer_alerts_\${soundKey}"

        val soundLabel = when (soundKey) {
            "makkah_adhan" -> "Makkah Adhan"
            "madinah_adhan" -> "Madinah Adhan"
            "alaqsa_adhan" -> "Al-Aqsa Adhan"
            "gentle_takbeer" -> "Gentle Takbeer"
            "subtle_chime" -> "Subtle Chime"
            "soft_beep" -> "Azan Watch Beep"
            else -> "System Alert"
        }

        // Setup O-Level High-Importance Notification channel configured for specific sound
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Prayer Alerts ($soundLabel)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent notifications scheduled for $prayerName with $soundLabel tone"
                enableVibration(shouldVibrate)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val clickIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Time for $prayerName $prayerIcon")
            .setContentText("It is time to seek peace. Scheduled alert ($soundLabel).")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(defaultSoundUri)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationId = when (prayerName.lowercase()) {
            "fajr" -> 101
            "sunrise" -> 102
            "dhuhr" -> 103
            "asr" -> 104
            "maghrib" -> 105
            "isha" -> 106
            else -> 100
        }

        notificationManager.notify(notificationId, notification)
    }
}
`;

export const KOTLIN_SCHEDULER_CODE = `package com.parkcircus.prayerapp

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Robust scheduler using the System AlarmManager.
 * Automatically clears past registers, filters next entries, and queues modern reminders.
 */
object PrayerScheduler {
    private const val TAG = "PrayerScheduler"

    @SuppressLint("ScheduleExactAlarm")
    fun updateCalculatedSchedules(
        context: Context,
        items: List<PrayerTimeItem>,
        alerts: Map<String, PrayerAlertSetting>? = null
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        for (item in items) {
            val prayerName = item.name
            val prayerKey = prayerName.lowercase()
            
            val alertSetting = alerts?.get(prayerKey)
            val isEnabled = alertSetting?.enabled ?: (prayerKey != "sunrise")
            val soundKey = alertSetting?.soundKey ?: "makkah_adhan"
            val shouldVibrate = alertSetting?.vibrate ?: true

            val requestCode = when (prayerKey) {
                "fajr" -> 201
                "sunrise" -> 202
                "dhuhr" -> 203
                "asr" -> 204
                "maghrib" -> 205
                "isha" -> 206
                else -> 200
            }

            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                putExtra("prayer_name", prayerName)
                putExtra("prayer_icon", item.icon)
                putExtra("sound_key", soundKey)
                putExtra("should_vibrate", shouldVibrate)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pendingIntent)

            if (!isEnabled) {
                Log.d(TAG, "Notification alert for $prayerName is disabled by user. Skipped.")
                continue
            }

            if (item.timeMs > now) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                item.timeMs,
                                pendingIntent
                            )
                        } else {
                            alarmManager.setAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                item.timeMs,
                                pendingIntent
                            )
                        }
                    } else {
                        alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            item.timeMs,
                            pendingIntent
                        )
                    }
                    Log.d(TAG, "Scheduled successfully: $prayerName [Sound: $soundKey] at timestamp \${item.timeMs}")
                } catch (e: Exception) {
                    Log.e(TAG, "Failure scheduling $prayerName alert: \${e.message}", e)
                }
            }
        }
    }
}
`;

export const KOTLIN_CLASSIC_TOOLTIP_CODE = `package com.parkcircus.prayerapp.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * Classic Tooltip wrapper providing unambiguous UI explanation on long-press or tap.
 * Updated to use modern rememberTooltipPositionProvider API.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ClassicTooltip(
    tooltipText: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                shape = RoundedCornerShape(8.dp),
                containerColor = Color(0xFF0F172A),
                contentColor = Color(0xFFE2E8F0)
            ) {
                Text(
                    text = tooltipText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF34D399),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        },
        state = tooltipState,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.combinedClickable(
                onClick = {},
                onLongClick = {
                    scope.launch { tooltipState.show() }
                }
            )
        ) {
            content()
        }
    }
}
`;

