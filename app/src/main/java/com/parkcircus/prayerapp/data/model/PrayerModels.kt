package com.parkcircus.prayerapp.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 6 Primary Tabulated Islamic Prayer Events
 */
enum class PrayerName(val key: String, val displayName: String, val arabicName: String) {
    FAJR("fajr", "Fajr", "الفجر"),
    SUNRISE("sunrise", "Sunrise", "الشروق"),
    DHUHR("dhuhr", "Dhuhr", "الظهر"),
    ASR("asr", "Asr", "العصر"),
    MAGHRIB("maghrib", "Maghrib", "المغرب"),
    ISHA("isha", "Isha", "العشاء");

    val icon: String get() = when(this) {
        FAJR -> "🕌"
        SUNRISE -> "☀️"
        DHUHR -> "☀️"
        ASR -> "🕒"
        MAGHRIB -> "🌅"
        ISHA -> "🌙"
    }
}

/**
 * All 10 International Islamic Astronomical Calculation Standards
 */
enum class CalculationMethod(
    val key: String,
    val displayName: String,
    val description: String,
    val fajrAngle: Double,
    val ishaAngle: Double? = null,
    val ishaIntervalMinutes: Int? = null
) {
    MWL(
        key = "MuslimWorldLeague",
        displayName = "Muslim World League (MWL)",
        description = "Fajr: 18.0°, Isha: 17.0° • Europe, Far East, parts of America",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    ISNA(
        key = "NorthAmerica",
        displayName = "Islamic Society of North America (ISNA)",
        description = "Fajr: 15.0°, Isha: 15.0° • North America (USA, Canada)",
        fajrAngle = 15.0,
        ishaAngle = 15.0
    ),
    EGYPTIAN(
        key = "Egyptian",
        displayName = "Egyptian General Authority of Survey",
        description = "Fajr: 19.5°, Isha: 17.5° • Africa, Syria, Iraq, Lebanon, Malaysia",
        fajrAngle = 19.5,
        ishaAngle = 17.5
    ),
    KARACHI(
        key = "Karachi",
        displayName = "University of Islamic Sciences, Karachi",
        description = "Fajr: 18.0°, Isha: 18.0° • Pakistan, India, Bangladesh, Afghanistan",
        fajrAngle = 18.0,
        ishaAngle = 18.0
    ),
    UMM_AL_QURA(
        key = "UmmAlQura",
        displayName = "Umm al-Qura University, Makkah",
        description = "Fajr: 18.5°, Isha: 90 min after Maghrib • Arabian Peninsula",
        fajrAngle = 18.5,
        ishaIntervalMinutes = 90
    ),
    DUBAI(
        key = "Dubai",
        displayName = "Dubai / UAE Awqaf",
        description = "Fajr: 18.2°, Isha: 18.2° • United Arab Emirates",
        fajrAngle = 18.2,
        ishaAngle = 18.2
    ),
    QATAR(
        key = "Qatar",
        displayName = "Qatar Ministry of Awqaf",
        description = "Fajr: 18.0°, Isha: 90 min after Maghrib • State of Qatar",
        fajrAngle = 18.0,
        ishaIntervalMinutes = 90
    ),
    KUWAIT(
        key = "Kuwait",
        displayName = "Kuwait Ministry of Awqaf",
        description = "Fajr: 18.0°, Isha: 17.5° • State of Kuwait",
        fajrAngle = 18.0,
        ishaAngle = 17.5
    ),
    SINGAPORE(
        key = "Singapore",
        displayName = "MUIS (Majlis Ugama Islam Singapura)",
        description = "Fajr: 20.0°, Isha: 18.0° • Singapore, Malaysia, Indonesia",
        fajrAngle = 20.0,
        ishaAngle = 18.0
    ),
    TURKEY(
        key = "Turkey",
        displayName = "Diyanet İşleri Başkanlığı (Turkey)",
        description = "Fajr: 18.0°, Isha: 17.0° • Turkey and Eastern Europe",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    );

    companion object {
        fun fromKey(key: String): CalculationMethod {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) } ?: KARACHI
        }
    }
}

/**
 * Asr Juristic Shadow Multiplier
 */
enum class Madhab(val displayName: String, val shadowMultiplier: Double) {
    STANDARD("Shafi'i, Maliki, Hanbali (1x)", 1.0),
    HANAFI("Hanafi (2x)", 2.0)
}

/**
 * High-Latitude Solar Angle Adjustment Rules
 */
enum class HighLatitudeRule(val displayName: String) {
    ANGLE_BASED("Angle-Based (1/Angle)"),
    MIDDLE_OF_THE_NIGHT("Middle of the Night (1/2 Night)"),
    ONE_SEVENTH("One-Seventh of the Night (1/7th Night)")
}

/**
 * Single Calculated Prayer Item
 */
data class PrayerTimeItem(
    val name: PrayerName,
    val time: Date
) {
    val timeMs: Long get() = time.time
    val icon: String get() = name.icon
    val timeFormatted: String get() = SimpleDateFormat("HH:mm", Locale.US).format(time)
}

/**
 * Complete Daily Schedule
 */
data class PrayerSchedule(
    val date: Date,
    val items: List<PrayerTimeItem>,
    val nextPrayer: PrayerTimeItem,
    val formattedNextCountdown: String
)

/**
 * Saved & Bookmarked Location Record
 */
data class SavedLocation(
    val id: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val isFavorite: Boolean = false
)

/**
 * Qibla Trigonometric Direction & Distance
 */
data class QiblaInfo(
    val bearing: Double,
    val distanceKm: Double
)

/**
 * Lunar Phase Calculation Record
 */
data class MoonPhaseInfo(
    val phase: Double,
    val ageInDays: Double,
    val illumination: Double,
    val phaseKey: String,
    val phaseName: String,
    val arabicName: String,
    val icon: String,
    val isWaxing: Boolean,
    val isWhiteDay: Boolean,
    val islamicSignificance: String?
)
