package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.CalculationMethod
import com.parkcircus.prayerapp.data.model.HighLatitudeRule
import com.parkcircus.prayerapp.data.model.Madhab
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Date
import java.util.TimeZone
import kotlin.math.*

data class PrayerTimes(
    val fajr: Date,
    val sunrise: Date,
    val dhuhr: Date,
    val asr: Date,
    val maghrib: Date,
    val isha: Date
)

object PrayerCalculator {

    fun calculate(
        lat: Double,
        lng: Double,
        epochMs: Long,
        method: CalculationMethod = CalculationMethod.UMM_AL_QURA,
        madhab: Madhab = Madhab.SHAFI,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT
    ): List<PrayerScheduleItem> {
        return calculate(
            lat = lat,
            lng = lng,
            epochMs = epochMs,
            methodId = method.id,
            madhabId = madhab.id,
            highLatRuleId = highLatitudeRule.id
        )
    }

    fun calculate(
        lat: Double,
        lng: Double,
        epochMs: Long,
        methodId: Int,
        madhabId: Int,
        highLatRuleId: Int = 0
    ): List<PrayerScheduleItem> {
        val instant = Instant.ofEpochMilli(epochMs)
        val zone = ZoneId.systemDefault()
        val zonedDateTime = instant.atZone(zone)
        val tzOffsetHours = zonedDateTime.offset.totalSeconds / 3600.0

        val year = zonedDateTime.year
        val month = zonedDateTime.monthValue
        val day = zonedDateTime.dayOfMonth

        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        val d = jdn - 2451545.0

        val q = 280.459 + 0.98564736 * d
        val l = ((q % 360.0) + 360.0) % 360.0
        val g = (((357.529 + 0.98560028 * d) % 360.0) + 360.0) % 360.0
        val gRad = Math.toRadians(g)
        val lambda = l + 1.915 * sin(gRad) + 0.020 * sin(2 * gRad)
        val lambdaRad = Math.toRadians(lambda)

        val epsilon = 23.439 - 0.00000036 * d
        val epsRad = Math.toRadians(epsilon)

        val sinDelta = sin(epsRad) * sin(lambdaRad)
        val delta = asin(sinDelta)
        val cosDelta = cos(delta)

        val alpha = Math.toDegrees(atan2(cos(epsRad) * sin(lambdaRad), cos(lambdaRad)))
        val alphaNorm = ((alpha % 360.0) + 360.0) % 360.0
        val eot = (l - alphaNorm) * 4.0

        val dhuhrDec = 12.0 + tzOffsetHours - (lng / 15.0) - (eot / 60.0)

        val fajrAngle: Double
        val ishaAngle: Double
        val ishaIntervalMin: Double

        when (methodId) {
            0 -> { fajrAngle = 18.5; ishaAngle = 0.0; ishaIntervalMin = 90.0 }
            1 -> { fajrAngle = 18.0; ishaAngle = 17.0; ishaIntervalMin = 0.0 }
            2 -> { fajrAngle = 15.0; ishaAngle = 15.0; ishaIntervalMin = 0.0 }
            3 -> { fajrAngle = 19.5; ishaAngle = 17.5; ishaIntervalMin = 0.0 }
            4 -> { fajrAngle = 18.0; ishaAngle = 18.0; ishaIntervalMin = 0.0 }
            5 -> { fajrAngle = 12.0; ishaAngle = 12.0; ishaIntervalMin = 0.0 }
            6 -> { fajrAngle = 18.0; ishaAngle = 17.5; ishaIntervalMin = 0.0 }
            7 -> { fajrAngle = 18.0; ishaAngle = 0.0; ishaIntervalMin = 90.0 }
            8 -> { fajrAngle = 17.7; ishaAngle = 14.0; ishaIntervalMin = 0.0 }
            9 -> { fajrAngle = 16.0; ishaAngle = 14.0; ishaIntervalMin = 0.0 }
            else -> { fajrAngle = 18.0; ishaAngle = 17.0; ishaIntervalMin = 0.0 }
        }

        val latRad = Math.toRadians(lat)

        fun hourAngle(altitudeDeg: Double): Double {
            val altRad = Math.toRadians(altitudeDeg)
            val cosH = (sin(altRad) - sin(latRad) * sin(delta)) / (cos(latRad) * cosDelta)
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(clamped)) / 15.0
        }

        val fajrHa = hourAngle(-fajrAngle)
        val sunriseHa = hourAngle(-0.8333)

        val shadowMultiplier = if (madhabId == 2) 2.0 else 1.0
        val asrAltRad = atan(1.0 / (shadowMultiplier + tan(abs(latRad - delta))))
        val asrAltDeg = Math.toDegrees(asrAltRad)
        val asrHa = hourAngle(asrAltDeg)

        val fajrDec = dhuhrDec - fajrHa
        val sunriseDec = dhuhrDec - sunriseHa
        val asrDec = dhuhrDec + asrHa
        val maghribDec = dhuhrDec + sunriseHa

        val ishaDec = if (ishaIntervalMin > 0.0) {
            maghribDec + (ishaIntervalMin / 60.0)
        } else {
            dhuhrDec + hourAngle(-ishaAngle)
        }

        val midnightEpochMs = zonedDateTime.toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()

        fun decimalHoursToEpochMs(hours: Double): Long {
            val millisInDay = (hours * 3600.0 * 1000.0).toLong()
            return midnightEpochMs + millisInDay
        }

        val now = System.currentTimeMillis()

        val fajrEpoch = decimalHoursToEpochMs(fajrDec)
        val sunriseEpoch = decimalHoursToEpochMs(sunriseDec)
        val dhuhrEpoch = decimalHoursToEpochMs(dhuhrDec)
        val asrEpoch = decimalHoursToEpochMs(asrDec)
        val maghribEpoch = decimalHoursToEpochMs(maghribDec)
        val ishaEpoch = decimalHoursToEpochMs(ishaDec)

        return listOf(
            PrayerScheduleItem("Fajr", fajrEpoch, "🌅", fajrEpoch < now),
            PrayerScheduleItem("Sunrise", sunriseEpoch, "☀️", sunriseEpoch < now),
            PrayerScheduleItem("Dhuhr", dhuhrEpoch, "☀️", dhuhrEpoch < now),
            PrayerScheduleItem("Asr", asrEpoch, "🌤️", asrEpoch < now),
            PrayerScheduleItem("Maghrib", maghribEpoch, "🌇", maghribEpoch < now),
            PrayerScheduleItem("Isha", ishaEpoch, "🌌", ishaEpoch < now)
        )
    }

    fun calculatePrayerTimes(
        date: Date,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod = CalculationMethod.UMM_AL_QURA,
        madhab: Madhab = Madhab.SHAFI,
        highLatRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
        timeZone: TimeZone = TimeZone.getDefault()
    ): PrayerTimes {
        val instant = Instant.ofEpochMilli(date.time)
        val zone = timeZone.toZoneId()
        val zoned = instant.atZone(zone)
        val tzOffsetHours = zoned.offset.totalSeconds / 3600.0

        val year = zoned.year
        val month = zoned.monthValue
        val day = zoned.dayOfMonth

        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        val d = jdn - 2451545.0

        val q = 280.459 + 0.98564736 * d
        val l = ((q % 360.0) + 360.0) % 360.0
        val g = (((357.529 + 0.98560028 * d) % 360.0) + 360.0) % 360.0
        val gRad = Math.toRadians(g)
        val lambda = l + 1.915 * sin(gRad) + 0.020 * sin(2 * gRad)
        val lambdaRad = Math.toRadians(lambda)

        val epsilon = 23.439 - 0.00000036 * d
        val epsRad = Math.toRadians(epsilon)
        val sinDelta = sin(epsRad) * sin(lambdaRad)
        val delta = asin(sinDelta)
        val cosDelta = cos(delta)
        val alpha = Math.toDegrees(atan2(cos(epsRad) * sin(lambdaRad), cos(lambdaRad)))
        val alphaNorm = ((alpha % 360.0) + 360.0) % 360.0
        val eot = (l - alphaNorm) * 4.0

        val dhuhrDec = 12.0 + tzOffsetHours - (longitude / 15.0) - (eot / 60.0)

        val fajrAngle: Double
        val ishaAngle: Double
        val ishaIntervalMin: Double
        when (method.id) {
            0 -> { fajrAngle = 18.5; ishaAngle = 0.0; ishaIntervalMin = 90.0 }
            1 -> { fajrAngle = 18.0; ishaAngle = 17.0; ishaIntervalMin = 0.0 }
            2 -> { fajrAngle = 15.0; ishaAngle = 15.0; ishaIntervalMin = 0.0 }
            3 -> { fajrAngle = 19.5; ishaAngle = 17.5; ishaIntervalMin = 0.0 }
            4 -> { fajrAngle = 18.0; ishaAngle = 18.0; ishaIntervalMin = 0.0 }
            5 -> { fajrAngle = 12.0; ishaAngle = 12.0; ishaIntervalMin = 0.0 }
            6 -> { fajrAngle = 18.0; ishaAngle = 17.5; ishaIntervalMin = 0.0 }
            7 -> { fajrAngle = 18.0; ishaAngle = 0.0; ishaIntervalMin = 90.0 }
            else -> { fajrAngle = 18.0; ishaAngle = 17.0; ishaIntervalMin = 0.0 }
        }

        val latRad = Math.toRadians(latitude)
        fun hourAngle(altitudeDeg: Double): Double {
            val altRad = Math.toRadians(altitudeDeg)
            val cosH = (sin(altRad) - sin(latRad) * sin(delta)) / (cos(latRad) * cosDelta)
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(clamped)) / 15.0
        }

        val fajrHa = hourAngle(-fajrAngle)
        val sunriseHa = hourAngle(-0.8333)
        val shadowMultiplier = if (madhab.id == 2) 2.0 else 1.0
        val asrAltRad = atan(1.0 / (shadowMultiplier + tan(abs(latRad - delta))))
        val asrAltDeg = Math.toDegrees(asrAltRad)
        val asrHa = hourAngle(asrAltDeg)

        val fajrDec = dhuhrDec - fajrHa
        val sunriseDec = dhuhrDec - sunriseHa
        val asrDec = dhuhrDec + asrHa
        val maghribDec = dhuhrDec + sunriseHa
        val ishaDec = if (ishaIntervalMin > 0.0) {
            maghribDec + (ishaIntervalMin / 60.0)
        } else {
            dhuhrDec + hourAngle(-ishaAngle)
        }

        val midnightEpochMs = zoned.toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()
        fun decimalHoursToEpochMs(hours: Double): Long = midnightEpochMs + (hours * 3600.0 * 1000.0).toLong()

        return PrayerTimes(
            fajr = Date(decimalHoursToEpochMs(fajrDec)),
            sunrise = Date(decimalHoursToEpochMs(sunriseDec)),
            dhuhr = Date(decimalHoursToEpochMs(dhuhrDec)),
            asr = Date(decimalHoursToEpochMs(asrDec)),
            maghrib = Date(decimalHoursToEpochMs(maghribDec)),
            isha = Date(decimalHoursToEpochMs(ishaDec))
        )
    }
}