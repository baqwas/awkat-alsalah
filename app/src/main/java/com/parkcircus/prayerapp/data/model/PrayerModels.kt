package com.parkcircus.prayerapp.data.model

import java.util.Date

enum class CalculationMethod(val id: Int, val displayName: String) {
    UMM_AL_QURA(0, "Umm Al-Qura (Makkah)"),
    MUSLIM_WORLD_LEAGUE(1, "Muslim World League (MWL)"),
    MWL(1, "Muslim World League (MWL)"),
    SINGAPORE(1, "Singapore (MWL-style)"),
    ISNA(2, "Islamic Society of North America (ISNA)"),
    EGYPTIAN(3, "Egyptian General Authority of Survey"),
    KARACHI(4, "Univ. of Islamic Sciences, Karachi"),
    UOIF(5, "Union of Islamic Organisations of France"),
    KUWAIT(6, "Kuwait Ministry of Awqaf"),
    QATAR(7, "Qatar Ministry of Endowments"),
    TEHRAN(8, "Institute of Geophysics, University of Tehran"),
    JAFARI(9, "Shia Ithna Ashari (Jafari)");

    companion object {
        fun fromId(id: Int): CalculationMethod = entries.firstOrNull { it.id == id } ?: UMM_AL_QURA
    }
}

enum class Madhab(val id: Int, val displayName: String) {
    SHAFI(1, "Standard (Shafi'i, Maliki, Hanbali)"),
    STANDARD(1, "Standard (Shafi'i, Maliki, Hanbali)"),
    HANAFI(2, "Hanafi");

    companion object {
        fun fromId(id: Int): Madhab = entries.firstOrNull { it.id == id } ?: SHAFI
    }
}

enum class HighLatitudeRule(val id: Int, val displayName: String) {
    MIDDLE_OF_NIGHT(0, "Middle of the Night"),
    SEVENTH_OF_NIGHT(1, "One-Seventh of the Night"),
    ANGLE_BASED(2, "Angle-Based Approximation"),
    NONE(3, "None / Absolute Astronomical");

    companion object {
        fun fromId(id: Int): HighLatitudeRule = entries.firstOrNull { it.id == id } ?: MIDDLE_OF_NIGHT
    }
}

enum class PrayerName(val key: String, val displayName: String) {
    FAJR("fajr", "Fajr"),
    SUNRISE("sunrise", "Sunrise"),
    DHUHR("dhuhr", "Dhuhr"),
    ASR("asr", "Asr"),
    MAGHRIB("maghrib", "Maghrib"),
    ISHA("isha", "Isha");

    companion object {
        fun fromKey(key: String): PrayerName = entries.firstOrNull { it.key == key.lowercase() } ?: FAJR
    }
}

data class QiblaInfo(
    val bearing: Double,
    val distanceKm: Double
)

data class PrayerSchedule(
    val date: Date,
    val items: List<PrayerTimeItem>,
    val nextPrayer: PrayerTimeItem,
    val formattedNextCountdown: String
)

fun interface PrayerTimeItemProvider {
    fun provide(): PrayerTimeItem
}
