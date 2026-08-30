package com.parkcircus.prayerapp.data

/**
 * Canonical Calculation Method definitions recognized worldwide.
 */
enum class CalculationMethod(
    val id: Int,
    val title: String,
    val region: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int = 0
) {
    UMM_AL_QURA(0, "Umm al-Qura University, Makkah", "Saudi Arabia & Arabian Peninsula", 18.5, 0.0, 90),
    MUSLIM_WORLD_LEAGUE(1, "Muslim World League (MWL)", "Europe, Far East & parts of US", 18.0, 17.0),
    ISNA(2, "Islamic Society of North America (ISNA)", "North America (USA & Canada)", 15.0, 15.0),
    EGYPTIAN(3, "Egyptian General Authority of Survey", "Africa, Syria, Iraq, Lebanon & Malaysia", 19.5, 17.5),
    KARACHI(4, "University of Islamic Sciences, Karachi", "Pakistan, India, Bangladesh, Afghanistan", 18.0, 18.0),
    UOIF_FRANCE(5, "Union des Organisations Islamiques de France", "France & Continental Europe", 12.0, 12.0),
    KUWAIT(6, "Ministry of Awqaf & Islamic Affairs, Kuwait", "Kuwait & Gulf Region", 18.0, 17.5),
    QATAR(7, "Qatar Calendar House", "State of Qatar & Gulf", 18.0, 0.0, 90);

    companion object {
        fun fromId(id: Int): CalculationMethod {
            return entries.firstOrNull { it.id == id } ?: UMM_AL_QURA
        }
    }
}

/**
 * Juristic Method (Madhab) for determining Asr prayer shadow length.
 */
enum class AsrMadhab(val id: Int, val title: String, val shadowFactor: Double, val description: String) {
    STANDARD(1, "Standard (Shafi'i, Maliki, Hanbali, Ja'fari)", 1.0, "Shadow length equals object height (1x)"),
    HANAFI(2, "Hanafi", 2.0, "Shadow length equals twice the object height (2x)");

    companion object {
        fun fromId(id: Int): AsrMadhab {
            return entries.firstOrNull { it.id == id } ?: STANDARD
        }
    }
}

/**
 * Data model representing an individual calculated prayer schedule item.
 *
 * @property name Canonical prayer name (e.g. "Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
 * @property timeMs Scheduled time in epoch milliseconds
 * @property icon Emoji or icon identifier for visual rendering
 * @property isPassed Indicates whether the prayer time has already elapsed
 */
data class PrayerScheduleItem(
    val name: String,
    val timeMs: Long,
    val icon: String = "",
    val isPassed: Boolean = false
)

/**
 * Type alias for backward compatibility across legacy and contemporary components.
 */
typealias PrayerTimeItem = PrayerScheduleItem

/**
 * Data model for daily tabulated prayer schedules used in date range tabulations.
 */
data class DayPrayerSchedule(
    val dateLabel: String,
    val hijriLabel: String,
    val epochMs: Long,
    val prayers: List<PrayerScheduleItem>
)

/**
 * Configuration model for individual prayer notification and adhan settings.
 */
data class PrayerAlertSetting(
    val prayerId: String,
    val prayerName: String,
    val icon: String,
    val enabled: Boolean,
    val soundKey: String,
    val vibrate: Boolean = true
)

/**
 * Great-Circle Qibla geodesic calculation results.
 */
data class QiblaInfo(
    val bearing: Double,
    val distanceKm: Double
)

/**
 * UI State container for tabulated prayer cards in the primary dashboard view.
 */
data class TabulatedPrayerItemData(
    val name: String,
    val icon: String,
    val timeMs: Long,
    val nextPrayerTimeMs: Long?,
    val isActive: Boolean,
    val isPassed: Boolean,
    val alertEnabled: Boolean,
    val windowDurationStr: String,
    val elapsedPercent: Float,
    val remainingStr: String
)

/**
 * Location Preset model for World Cities and Saved Coordinates.
 */
data class LocationPreset(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val method: Int = 0
)

/**
 * Guide section model for the in-app user guide dialog.
 */
data class GuideSectionData(
    val id: String,
    val category: String,
    val icon: String,
    val title: String,
    val subtitle: String
)

