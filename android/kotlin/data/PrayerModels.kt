package com.parkcircus.prayerapp.data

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
 * Type alias for backward compatibility across legacy components.
 */
typealias PrayerTimeItem = PrayerScheduleItem

/**
 * Data model for daily tabulated prayer schedules.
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
