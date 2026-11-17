package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.*

object MeeusSolarEphemeris {

    fun calculate(
        lat: Double,
        lng: Double,
        epochMs: Long,
        method: Int,
        madhab: Int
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

        val (fajrAngle, ishaAngle, ishaIntervalMin) = when (method) {
            0 -> Triple(18.5, 0.0, 90.0)  // Umm Al-Qura
            1 -> Triple(18.0, 17.0, 0.0)  // Muslim World League
            2 -> Triple(15.0, 15.0, 0.0)  // ISNA
            3 -> Triple(19.5, 17.5, 0.0)  // Egyptian General Authority
            4 -> Triple(18.0, 18.0, 0.0)  // Karachi
            5 -> Triple(12.0, 12.0, 0.0)  // UOIF France
            6 -> Triple(18.0, 17.5, 0.0)  // Kuwait
            7 -> Triple(18.0, 0.0, 90.0)  // Qatar
            8 -> Triple(17.7, 14.0, 0.0) // Tehran
            9 -> Triple(16.0, 14.0, 0.0) // Jafari
            else -> Triple(18.0, 17.0, 0.0)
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

        val shadowMultiplier = if (madhab == 2) 2.0 else 1.0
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

        val midnightDec = (zonedDateTime.toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli())

        fun decimalHoursToEpochMs(hours: Double): Long {
            val millisInDay = (hours * 3600.0 * 1000.0).toLong()
            return midnightDec + millisInDay
        }

        val now = System.currentTimeMillis()

        val fajrEpoch = decimalHoursToEpochMs(fajrDec)
        val sunriseEpoch = decimalHoursToEpochMs(sunriseDec)
        val dhuhrEpoch = decimalHoursToEpochMs(dhuhrDec)
        val asrEpoch = decimalHoursToEpochMs(asrDec)
        val maghribEpoch = decimalHoursToEpochMs(maghribDec)
        val ishaEpoch = decimalHoursToEpochMs(ishaDec)

        return listOf(
            PrayerScheduleItem(
                name = "Fajr",
                timeMs = fajrEpoch,
                icon = "🌅",
                isPassed = fajrEpoch < now
            ),
            PrayerScheduleItem(
                name = "Sunrise",
                timeMs = sunriseEpoch,
                icon = "☀️",
                isPassed = sunriseEpoch < now
            ),
            PrayerScheduleItem(
                name = "Dhuhr",
                timeMs = dhuhrEpoch,
                icon = "☀️",
                isPassed = dhuhrEpoch < now
            ),
            PrayerScheduleItem(
                name = "Asr",
                timeMs = asrEpoch,
                icon = "🌤️",
                isPassed = asrEpoch < now
            ),
            PrayerScheduleItem(
                name = "Maghrib",
                timeMs = maghribEpoch,
                icon = "🌇",
                isPassed = maghribEpoch < now
            ),
            PrayerScheduleItem(
                name = "Isha",
                timeMs = ishaEpoch,
                icon = "🌌",
                isPassed = ishaEpoch < now
            )
        )
    }
}