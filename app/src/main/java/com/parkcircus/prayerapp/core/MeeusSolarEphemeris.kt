package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.PrayerName
import com.parkcircus.prayerapp.data.model.PrayerTimeItem
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Date
import kotlin.math.*

object MeeusSolarEphemeris {

    fun calculate(lat: Double, lng: Double, epochMs: Long, method: Int, madhab: Int): List<PrayerTimeItem> {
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
        val l = (q % 360.0 + 360.0) % 360.0
        val g = ((357.529 + 0.98560028 * d) % 360.0 + 360.0) % 360.0
        val gRad = Math.toRadians(g)
        val lambda = l + 1.915 * sin(gRad) + 0.020 * sin(2 * gRad)
        val lambdaRad = Math.toRadians(lambda)

        val epsilon = 23.439 - 0.00000036 * d
        val epsRad = Math.toRadians(epsilon)

        val sinDelta = sin(epsRad) * sin(lambdaRad)
        val delta = asin(sinDelta)
        val cosDelta = cos(delta)

        val alpha = Math.toDegrees(atan2(cos(epsRad) * sin(lambdaRad), cos(lambdaRad)))
        val alphaNorm = (alpha % 360.0 + 360.0) % 360.0
        val eot = (l - alphaNorm) * 4.0

        val dhuhrDec = 12.0 + tzOffsetHours - (lng / 15.0) - (eot / 60.0)

        val (fajrAngle, ishaAngle, ishaIntervalMin) = when (method) {
            0 -> Triple(18.0, 17.0, 0.0)   // Muslim World League
            1 -> Triple(15.0, 15.0, 0.0)   // ISNA
            2 -> Triple(19.5, 17.5, 0.0)   // Egyptian General Authority
            3 -> Triple(18.5, 0.0, 90.0)   // Umm al-Qura
            4 -> Triple(18.0, 18.0, 0.0)   // Karachi
            5 -> Triple(17.7, 14.0, 0.0)   // Tehran
            6 -> Triple(16.0, 14.0, 0.0)   // Shia Ithna Ashari
            else -> Triple(18.0, 17.0, 0.0)
        }

        val latRad = Math.toRadians(lat)
        fun hourAngle(altDeg: Double): Double {
            val altRad = Math.toRadians(altDeg)
            val cosH = (sin(altRad) - sin(latRad) * sin(delta)) / (cos(latRad) * cosDelta)
            return Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0)))
        }

        val sunRiseSetH = hourAngle(-0.8333)
        val sunriseDec = dhuhrDec - (sunRiseSetH / 15.0)
        val sunsetDec = dhuhrDec + (sunRiseSetH / 15.0)

        val fajrH = hourAngle(-fajrAngle)
        val fajrDec = dhuhrDec - (fajrH / 15.0)

        val shadowFactor = if (madhab == 1) 2.0 else 1.0
        val zenithDiff = abs(latRad - delta)
        val asrAltRad = atan(1.0 / (shadowFactor + tan(zenithDiff)))
        val asrDec = dhuhrDec + (hourAngle(Math.toDegrees(asrAltRad)) / 15.0)

        val maghribDec = sunsetDec
        val ishaDec = if (ishaIntervalMin > 0) maghribDec + (ishaIntervalMin / 60.0) else dhuhrDec + (hourAngle(-ishaAngle) / 15.0)

        fun decToMs(decHours: Double): Long {
            val h = decHours.toInt()
            val m = ((decHours - h) * 60).toInt()
            val s = ((((decHours - h) * 60) - m) * 60).toInt()
            val ldt = LocalDateTime.of(year, month, day, ((h % 24) + 24) % 24, ((m % 60) + 60) % 60, ((s % 60) + 60) % 60)
            return ldt.atZone(zone).toInstant().toEpochMilli()
        }

        return listOf(
            PrayerTimeItem(PrayerName.FAJR, Date(decToMs(fajrDec))),
            PrayerTimeItem(PrayerName.SUNRISE, Date(decToMs(sunriseDec))),
            PrayerTimeItem(PrayerName.DHUHR, Date(decToMs(dhuhrDec))),
            PrayerTimeItem(PrayerName.ASR, Date(decToMs(asrDec))),
            PrayerTimeItem(PrayerName.MAGHRIB, Date(decToMs(maghribDec))),
            PrayerTimeItem(PrayerName.ISHA, Date(decToMs(ishaDec)))
        )
    }
}