package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin

enum class SolarPhase(
    val label: String,
    val shortLabel: String,
    val icon: String
) {
    PRE_DAWN_TAHAJJUD("Pre-Dawn Tahajjud", "Tahajjud", "🌌"),
    TRUE_DAWN("True Dawn / Subh Sadiq", "True Dawn", "🌅"),
    SUNRISE("Sunrise / Shuruq", "Sunrise", "☀️"),
    DUHA("Duha Morning", "Duha", "🌤️"),
    SOLAR_ZENITH("Solar Zenith / Dhuhr", "Dhuhr", "🌞"),
    GOLDEN_HOUR("Golden Hour / Asr", "Asr", "🌤️"),
    SUNSET("Sunset / Maghrib", "Maghrib", "🌇"),
    TWILIGHT("Twilight / Isha", "Twilight", "🌆"),
    ISLAMIC_MIDNIGHT("Islamic Midnight", "Midnight", "🌙")
}

data class SolarMilestone(
    val label: String,
    val timeMs: Long,
    val solarAltitude: Double
)

data class SolarPhaseSnapshot(
    val phase: SolarPhase,
    val solarAltitude: Double,
    val cycleProgress: Float,
    val milestones: List<SolarMilestone>
)

object SolarPhaseEngine {
    fun calculate(
        latitude: Double,
        longitude: Double,
        nowMs: Long,
        prayers: List<PrayerScheduleItem>
    ): SolarPhaseSnapshot {
        val fajr = prayers.firstOrNull { it.name.equals("Fajr", true) }?.timeMs ?: nowMs
        val sunrise = prayers.firstOrNull { it.name.equals("Sunrise", true) }?.timeMs ?: fajr
        val dhuhr = prayers.firstOrNull { it.name.equals("Dhuhr", true) }?.timeMs ?: sunrise
        val asr = prayers.firstOrNull { it.name.equals("Asr", true) }?.timeMs ?: dhuhr
        val maghrib = prayers.firstOrNull { it.name.equals("Maghrib", true) }?.timeMs ?: asr
        val isha = prayers.firstOrNull { it.name.equals("Isha", true) }?.timeMs ?: maghrib
        val dayMs = 24 * 60 * 60 * 1000L
        val nextFajr = fajr + dayMs
        val previousMaghrib = maghrib - dayMs
        val islamicMidnight = if (nowMs < fajr) {
            previousMaghrib + ((fajr - previousMaghrib) / 2L)
        } else {
            maghrib + ((nextFajr - maghrib) / 2L)
        }

        val phase = when {
            nowMs < fajr && nowMs >= islamicMidnight -> SolarPhase.PRE_DAWN_TAHAJJUD
            nowMs < fajr -> SolarPhase.ISLAMIC_MIDNIGHT
            nowMs < fajr -> SolarPhase.ISLAMIC_MIDNIGHT
            nowMs < sunrise -> SolarPhase.TRUE_DAWN
            nowMs < dhuhr - 20 * 60 * 1000L -> SolarPhase.DUHA
            nowMs < asr -> SolarPhase.SOLAR_ZENITH
            nowMs < maghrib -> SolarPhase.GOLDEN_HOUR
            nowMs < isha -> SolarPhase.SUNSET
            else -> SolarPhase.TWILIGHT
        }

        val altitude = solarAltitude(latitude, longitude, nowMs)
        val progress = if (maghrib > fajr) {
            ((nowMs - fajr).toFloat() / (maghrib - fajr).toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val milestones = listOf(
            SolarMilestone("True Dawn / Fajr", fajr, -18.0),
            SolarMilestone("Sunrise / Shuruq", sunrise, -0.833),
            SolarMilestone("Duha Morning", sunrise + (dhuhr - sunrise) / 2L, 10.0),
            SolarMilestone("Solar Zenith / Dhuhr", dhuhr, solarAltitude(latitude, longitude, dhuhr)),
            SolarMilestone("Golden Hour / Asr", asr, solarAltitude(latitude, longitude, asr)),
            SolarMilestone("Sunset / Maghrib", maghrib, -0.833),
            SolarMilestone("Twilight / Isha", isha, -18.0),
            SolarMilestone("Islamic Midnight", islamicMidnight, solarAltitude(latitude, longitude, islamicMidnight))
        )
        return SolarPhaseSnapshot(phase, altitude, progress, milestones)
    }

    private fun solarAltitude(latitude: Double, longitude: Double, epochMs: Long): Double {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = epochMs }
        val day = calendar.get(Calendar.DAY_OF_YEAR)
        val minutes = calendar.get(Calendar.HOUR_OF_DAY) * 60.0 +
            calendar.get(Calendar.MINUTE) + calendar.get(Calendar.SECOND) / 60.0
        val gamma = 2.0 * PI / 365.0 * (day - 1 + (minutes / 60.0 - 12.0) / 24.0)
        val declination = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)
        val equationOfTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
            0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        val solarMinutes = (minutes + equationOfTime + 4.0 * longitude).mod(1440.0)
        val hourAngle = Math.toRadians(solarMinutes / 4.0 - 180.0)
        val latitudeRad = Math.toRadians(latitude)
        return Math.toDegrees(asin(
            sin(latitudeRad) * sin(declination) +
                cos(latitudeRad) * cos(declination) * cos(hourAngle)
        ))
    }
}
