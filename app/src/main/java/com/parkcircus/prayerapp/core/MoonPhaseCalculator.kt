package com.parkcircus.prayerapp.core

import java.util.Date
import kotlin.math.cos
import kotlin.math.PI

/**
 * Data model for moon phase information.
 */
data class MoonPhaseInfo(
    val phaseName: String,
    val arabicName: String,
    val illumination: Float,
    val icon: String,
    val ageDays: Double,
    val isWhiteDay: Boolean
) {
    val ageInDays: Double get() = ageDays
}

object MoonPhaseCalculator {

    private const val SYNODIC_MONTH = 29.530588853
    // Reference new moon epoch: Jan 6, 2000 18:14 UTC
    private const val REF_NEW_MOON_EPOCH = 947182440000L

    fun calculate(epochMs: Long): MoonPhaseInfo {
        val daysSinceRef = (epochMs - REF_NEW_MOON_EPOCH) / 86400000.0
        val cycleProgress = ((daysSinceRef % SYNODIC_MONTH) + SYNODIC_MONTH) % SYNODIC_MONTH
        val phaseRatio = cycleProgress / SYNODIC_MONTH
        val illumination = ((1.0 - cos(phaseRatio * 2.0 * PI)) / 2.0 * 100.0).toFloat()

        val (name, arabic, icon) = when {
            cycleProgress < 1.84566 -> Triple("New Moon", "المحاق", "🌑")
            cycleProgress < 5.53699 -> Triple("Waxing Crescent", "الهلال", "🌒")
            cycleProgress < 9.22831 -> Triple("First Quarter", "التربيع الأول", "🌓")
            cycleProgress < 12.9196 -> Triple("Waxing Gibbous", "الأحدب", "🌔")
            cycleProgress < 16.6110 -> Triple("Full Moon", "البدر", "🌕")
            cycleProgress < 20.3023 -> Triple("Waning Gibbous", "الأحدب", "🌖")
            cycleProgress < 23.9936 -> Triple("Last Quarter", "التربيع الثاني", "🌗")
            cycleProgress < 27.6849 -> Triple("Waning Crescent", "الهلال", "🌘")
            else -> Triple("New Moon", "المحاق", "🌑")
        }

        // White days (Ayyam al-Beed: 13th, 14th, 15th of lunar month)
        val isWhiteDay = cycleProgress in 12.5..16.5

        return MoonPhaseInfo(
            phaseName = name,
            arabicName = arabic,
            illumination = illumination,
            icon = icon,
            ageDays = cycleProgress,
            isWhiteDay = isWhiteDay
        )
    }

    fun calculate(date: Date): MoonPhaseInfo = calculate(date.time)
}