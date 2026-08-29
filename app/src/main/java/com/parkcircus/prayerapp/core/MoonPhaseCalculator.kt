package com.parkcircus.prayerapp.core

import com.parkcircus.prayerapp.data.model.MoonPhaseInfo
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.*

object MoonPhaseCalculator {

    // Average synodic month (mean lunar cycle in days)
    const val SYNODIC_MONTH = 29.530588853

    // Known reference New Moon epoch: January 6, 2000 at 18:14 UTC (JD 2451550.26)
    const val KNOWN_NEW_MOON_JD = 2451550.26

    private fun getJD(year: Int, month: Int, day: Int, utcHour: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        val d = floor(365.25 * (y + 4716))
        val e = floor(30.6001 * (m + 1))
        return b + day + d + e + (utcHour / 24.0) - 1524.5
    }

    /**
     * Calculates astronomical lunar phase, illumination, and Islamic White Days (Ayyam al-Bid)
     */
    fun calculate(date: Date = Date()): MoonPhaseInfo {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = date }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val utcHours = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0 + cal.get(Calendar.SECOND) / 3600.0

        val jd = getJD(year, month, day, utcHours)
        val daysSinceNewMoon = jd - KNOWN_NEW_MOON_JD
        var phase = (daysSinceNewMoon / SYNODIC_MONTH) % 1.0
        if (phase < 0.0) phase += 1.0

        val ageInDays = phase * SYNODIC_MONTH
        // Fractional illumination: (1 - cos(2 * pi * phase)) / 2
        val illumination = ((1.0 - cos(2.0 * PI * phase)) / 2.0) * 100.0
        val isWaxing = phase < 0.5

        val phaseKey: String
        val phaseName: String
        val arabicName: String
        val icon: String

        when {
            phase < 0.033 || phase >= 0.967 -> {
                phaseKey = "new_moon"
                phaseName = "New Moon"
                arabicName = "المحاق (Al-Muhāq)"
                icon = "🌑"
            }
            phase < 0.217 -> {
                phaseKey = "waxing_crescent"
                phaseName = "Waxing Crescent"
                arabicName = "الهلال (Al-Hilāl)"
                icon = "🌒"
            }
            phase < 0.283 -> {
                phaseKey = "first_quarter"
                phaseName = "First Quarter"
                arabicName = "التربيع الأول (At-Tarbīʻ al-Awwal)"
                icon = "🌓"
            }
            phase < 0.467 -> {
                phaseKey = "waxing_gibbous"
                phaseName = "Waxing Gibbous"
                arabicName = "الأحدب المتزايد (Al-Aḥdab al-Mutazāyid)"
                icon = "🌔"
            }
            phase < 0.533 -> {
                phaseKey = "full_moon"
                phaseName = "Full Moon"
                arabicName = "البدر (Al-Badr)"
                icon = "🌕"
            }
            phase < 0.717 -> {
                phaseKey = "waning_gibbous"
                phaseName = "Waning Gibbous"
                arabicName = "الأحدب المتناقص (Al-Aḥdab al-Mutanāqiṣ)"
                icon = "🌖"
            }
            phase < 0.783 -> {
                phaseKey = "last_quarter"
                phaseName = "Last Quarter"
                arabicName = "التربيع الثاني (At-Tarbīʻ ath-Thānī)"
                icon = "🌗"
            }
            else -> {
                phaseKey = "waning_crescent"
                phaseName = "Waning Crescent"
                arabicName = "العرجون (Al-ʻUrjūn al-Qadīm)"
                icon = "🌘"
            }
        }

        // Check for Islamic White Days (Ayyam al-Bid: approx 13, 14, 15 of lunar cycle)
        val isWhiteDay = ageInDays in 12.5..15.5

        val significance = when {
            isWhiteDay -> "Ayyām al-Bīḍ (White Days - Sunnah Fasting)"
            phaseKey == "new_moon" || (phaseKey == "waxing_crescent" && ageInDays <= 2.5) -> "Hilāl (New Lunar Month Sighting)"
            phaseKey == "waning_crescent" && ageInDays >= 27.5 -> "Al-ʻUrjūn (End of Lunar Month)"
            else -> null
        }

        return MoonPhaseInfo(
            phase = (phase * 1000.0).roundToInt() / 1000.0,
            ageInDays = (ageInDays * 10.0).roundToInt() / 10.0,
            illumination = (illumination * 10.0).roundToInt() / 10.0,
            phaseKey = phaseKey,
            phaseName = phaseName,
            arabicName = arabicName,
            icon = icon,
            isWaxing = isWaxing,
            isWhiteDay = isWhiteDay,
            islamicSignificance = significance
        )
    }
}