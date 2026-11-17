package com.parkcircus.prayerapp.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.*

data class MeeusSolarPosition(
    val azimuth: Double,
    val altitude: Double,
    val declination: Double
)

data class RasadQiblaSnapshot(
    val position: MeeusSolarPosition,
    val qiblaBearing: Double,
    val shadowBearing: Double,
    val zenithDates: List<LocalDate>,
    val activeZenithDate: LocalDate?,
    val isZenithWindow: Boolean
)

/**
 * Solar alignment calculations use the low-precision Meeus solar equations.
 * No magnetic heading is used by this guide; WMM remains available to the
 * existing compass mode only.
 */
object RasadQiblaEngine {
    const val KAABA_LATITUDE = 21.4225
    const val KAABA_LONGITUDE = 39.8262

    fun calculate(latitude: Double, longitude: Double, epochMs: Long): RasadQiblaSnapshot {
        val position = solarPosition(latitude, longitude, epochMs)
        val qibla = QiblaCalculator.calculate(latitude, longitude).bearing
        val dates = zenithDates(Instant.ofEpochMilli(epochMs).atZone(ZoneOffset.UTC).year)
        val date = Instant.ofEpochMilli(epochMs).atZone(ZoneOffset.UTC).toLocalDate()
        val active = dates.minByOrNull { abs(it.toEpochDay() - date.toEpochDay()) }
        return RasadQiblaSnapshot(
            position = position,
            qiblaBearing = qibla,
            shadowBearing = normalizeDegrees(position.azimuth + 180.0),
            zenithDates = dates,
            activeZenithDate = active,
            isZenithWindow = active != null && abs(active.toEpochDay() - date.toEpochDay()) <= 1L
        )
    }

    fun solarPosition(latitude: Double, longitude: Double, epochMs: Long): MeeusSolarPosition {
        val jd = epochMs / 86_400_000.0 + 2_440_587.5
        val days = jd - 2_451_545.0
        val meanLongitude = normalizeDegrees(280.460 + 0.9856474 * days)
        val meanAnomaly = Math.toRadians(normalizeDegrees(357.528 + 0.9856003 * days))
        val eclipticLongitude = Math.toRadians(
            meanLongitude + 1.915 * sin(meanAnomaly) + 0.020 * sin(2.0 * meanAnomaly)
        )
        val obliquity = Math.toRadians(23.439 - 0.0000004 * days)
        val declination = asin(sin(obliquity) * sin(eclipticLongitude))
        val rightAscension = atan2(
            cos(obliquity) * sin(eclipticLongitude),
            cos(eclipticLongitude)
        )
        val gmst = normalizeDegrees(280.46061837 + 360.98564736629 * days)
        val hourAngle = Math.toRadians(normalizeDegrees(gmst + longitude - Math.toDegrees(rightAscension)))
        val latitudeRad = Math.toRadians(latitude)
        val altitude = asin(
            sin(latitudeRad) * sin(declination) +
                cos(latitudeRad) * cos(declination) * cos(hourAngle)
        )
        val azimuth = atan2(
            sin(hourAngle),
            cos(hourAngle) * sin(latitudeRad) - tan(declination) * cos(latitudeRad)
        )
        return MeeusSolarPosition(
            azimuth = normalizeDegrees(Math.toDegrees(azimuth) + 180.0),
            altitude = Math.toDegrees(altitude),
            declination = Math.toDegrees(declination)
        )
    }

    fun zenithDates(year: Int): List<LocalDate> {
        val first = findClosestDeclinationDate(year, LocalDate.of(year, 5, 10), LocalDate.of(year, 6, 12))
        val second = findClosestDeclinationDate(year, LocalDate.of(year, 7, 1), LocalDate.of(year, 7, 31))
        return listOf(first, second).distinct().sorted()
    }

    private fun findClosestDeclinationDate(year: Int, start: LocalDate, end: LocalDate): LocalDate =
        generateSequence(start) { if (it < end) it.plusDays(1) else null }
            .minBy { date ->
                val noon = date.atTime(12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
                abs(solarPosition(KAABA_LATITUDE, KAABA_LONGITUDE, noon).declination - KAABA_LATITUDE)
            }

    fun normalizeDegrees(value: Double): Double = (value % 360.0 + 360.0) % 360.0
}
