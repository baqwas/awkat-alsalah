package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.*

data class RawPrayerTimes(
    val fajr: Date,
    val sunrise: Date,
    val dhuhr: Date,
    val asr: Date,
    val maghrib: Date,
    val isha: Date
)

object PrayerCalculator {

    private fun d2r(d: Double) = d * Math.PI / 180.0
    private fun r2d(r: Double) = r * 180.0 / Math.PI

    private fun getJulianDay(year: Int, month: Int, day: Int, utcHour: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5 + (utcHour / 24.0)
    }

    private fun computeSolarParameters(jd: Double): Pair<Double, Double> {
        val t = (jd - 2451545.0) / 36525.0
        var l0 = 280.46646 + t * (36000.76983 + t * 0.0003032)
        l0 %= 360.0
        if (l0 < 0) l0 += 360.0

        var m = 357.52911 + t * (35999.050291 - t * 0.0001537)
        m %= 360.0
        if (m < 0) m += 360.0

        val e = 0.016708634 - t * (0.000042037 + t * 0.0000001267)
        val mRad = d2r(m)
        val c = sin(mRad) * (1.914602 - t * (0.004817 + t * 0.000014)) +
                sin(2 * mRad) * (0.019993 - t * 0.000101) +
                sin(3 * mRad) * 0.000289

        val trueLong = l0 + c
        val omega = 125.04 - 1934.136 * t
        val lambda = trueLong - 0.00569 - 0.00478 * sin(d2r(omega))
        val epsilon0 = 23.0 + (26.0 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val epsilon = epsilon0 + 0.00256 * cos(d2r(omega))

        val declination = r2d(asin(sin(d2r(epsilon)) * sin(d2r(lambda))))
        val yVal = tan(d2r(epsilon) / 2.0) * tan(d2r(epsilon) / 2.0)
        val l0Rad = d2r(l0)

        val eqTimeRad = yVal * sin(2 * l0Rad) -
                2 * e * sin(mRad) +
                4 * e * yVal * sin(mRad) * cos(2 * l0Rad) -
                0.5 * yVal * yVal * sin(4 * l0Rad) -
                1.25 * e * e * sin(2 * mRad)
        val eqTime = r2d(eqTimeRad) * 4.0

        return Pair(declination, eqTime)
    }

    private fun getHourAngle(lat: Double, decl: Double, alt: Double): Double? {
        val latRad = d2r(lat)
        val declRad = d2r(decl)
        val altRad = d2r(alt)

        val mole = sin(altRad) - sin(latRad) * sin(declRad)
        val deno = cos(latRad) * cos(declRad)
        val cosH = mole / deno

        if (cosH > 1.0 || cosH < -1.0) return null
        return r2d(acos(cosH))
    }

    fun calculatePrayerTimes(
        date: Date,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        madhab: Madhab,
        highLatRule: HighLatitudeRule,
        timeZone: TimeZone = TimeZone.getDefault()
    ): RawPrayerTimes {
        val cal = Calendar.getInstance(timeZone).apply { time = date }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val timezoneOffsetHours = timeZone.getOffset(date.time) / 3600000.0

        val jd = getJulianDay(year, month, day, 12.0)
        val (declination, eqTime) = computeSolarParameters(jd)

        // Solar Noon (Dhuhr)
        val dhuhrHours = 12.0 + timezoneOffsetHours - (longitude / 15.0) - (eqTime / 60.0)

        // Sunrise & Sunset (center of sun 50 arcminutes below horizon)
        val sunAltSunriseSunset = -0.8333
        val sunriseSunsetHA = getHourAngle(latitude, declination, sunAltSunriseSunset) ?: 90.0

        val sunriseHours = dhuhrHours - (sunriseSunsetHA / 15.0)
        val maghribHours = dhuhrHours + (sunriseSunsetHA / 15.0)

        // Fajr (Method Angle)
        val fajrHA = getHourAngle(latitude, declination, -method.fajrAngle) ?: (sunriseSunsetHA + 15.0)
        val fajrHours = dhuhrHours - (fajrHA / 15.0)

        // Asr (Shadow factor: Standard = 1, Hanafi = 2)
        val shadowFactor = if (madhab == Madhab.HANAFI) 2.0 else 1.0
        val asrAltRad = atan(1.0 / (shadowFactor + tan(abs(d2r(latitude - declination)))))
        val asrHA = getHourAngle(latitude, declination, r2d(asrAltRad)) ?: 45.0
        val asrHours = dhuhrHours + (asrHA / 15.0)

        // Isha (Method Angle or Fixed Interval)
        val ishaHours = if (method.ishaIntervalMinutes != null) {
            maghribHours + (method.ishaIntervalMinutes / 60.0)
        } else {
            val ishaAngle = method.ishaAngle ?: 17.0
            val ishaHA = getHourAngle(latitude, declination, -ishaAngle) ?: (sunriseSunsetHA + 15.0)
            dhuhrHours + (ishaHA / 15.0)
        }

        fun toDate(hours: Double): Date {
            val normalized = (hours + 24.0) % 24.0
            val totalSeconds = (normalized * 3600.0).roundToLong()
            val h = (totalSeconds / 3600).toInt()
            val m = ((totalSeconds % 3600) / 60).toInt()
            val s = (totalSeconds % 60).toInt()

            val c = Calendar.getInstance(timeZone).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, s)
                set(Calendar.MILLISECOND, 0)
            }
            return c.time
        }

        return RawPrayerTimes(
            fajr = toDate(fajrHours),
            sunrise = toDate(sunriseHours),
            dhuhr = toDate(dhuhrHours),
            asr = toDate(asrHours),
            maghrib = toDate(maghribHours),
            isha = toDate(ishaHours)
        )
    }
}