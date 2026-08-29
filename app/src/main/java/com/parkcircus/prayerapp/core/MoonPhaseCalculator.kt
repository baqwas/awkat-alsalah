package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.MoonPhaseInfo
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.floor

object MoonPhaseCalculator {

    private const val SYNODIC_MONTH = 29.53058867

    fun calculate(date: Date): MoonPhaseInfo {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = date }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val hour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0

        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5 + (hour / 24.0)

        // Known reference new moon: Jan 6, 2000 at 18:14 UTC
        val daysSinceNew = jd - 2451549.5
        val newMoons = daysSinceNew / SYNODIC_MONTH
        val phaseFraction = newMoons - floor(newMoons)
        val ageInDays = phaseFraction * SYNODIC_MONTH

        val illumination = ((1.0 - cos(phaseFraction * 2.0 * Math.PI)) / 2.0) * 100.0
        val isWaxing = phaseFraction < 0.5

        // Approximate Hijri lunar day to determine White Days (13th, 14th, 15th)
        val hijriDayApprox = (ageInDays.toInt() + 1).coerceIn(1, 30)
        val isWhiteDay = hijriDayApprox in 13..15

        val (phaseKey, phaseName, arabicName, icon) = when {
            ageInDays < 1.84566 -> Quadruple("new_moon", "New Moon", "محاق", "🌑")
            ageInDays < 5.53699 -> Quadruple("waxing_crescent", "Waxing Crescent", "هلال متزايد", "🌒")
            ageInDays < 9.22831 -> Quadruple("first_quarter", "First Quarter", "تربيع أول", "🌓")
            ageInDays < 12.91963 -> Quadruple("waxing_gibbous", "Waxing Gibbous", "أحدب متزايد", "🌔")
            ageInDays < 16.61096 -> Quadruple("full_moon", "Full Moon", "بدر", "🌕")
            ageInDays < 20.30228 -> Quadruple("waning_gibbous", "Waning Gibbous", "أحدب متناقص", "🌖")
            ageInDays < 23.99361 -> Quadruple("third_quarter", "Third Quarter", "تربيع ثان", "🌗")
            ageInDays < 27.68493 -> Quadruple("waning_crescent", "Waning Crescent", "هلال متناقص", "🌘")
            else -> Quadruple("new_moon", "New Moon", "محاق", "🌑")
        }

        val islamicSignificance = when {
            isWhiteDay -> "Ayyam al-Beed (White Days - Sunnah Fasting)"
            phaseKey == "new_moon" -> "Hilal Sighting Window"
            phaseKey == "full_moon" -> "Full Illuminance (14th Night)"
            else -> null
        }

        return MoonPhaseInfo(
            phaseKey = phaseKey,
            phaseName = phaseName,
            arabicName = arabicName,
            illumination = illumination,
            ageInDays = ageInDays,
            phase = phaseFraction,
            icon = icon,
            isWaxing = isWaxing,
            isWhiteDay = isWhiteDay,
            islamicSignificance = islamicSignificance
        )
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}