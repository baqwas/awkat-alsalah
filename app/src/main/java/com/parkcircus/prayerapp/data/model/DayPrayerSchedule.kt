package com.parkcircus.prayerapp.data.model

/**
 * Data model for daily tabulated prayer schedules.
 */
data class DayPrayerSchedule(
    val dateLabel: String,
    val hijriLabel: String,
    val prayers: List<PrayerScheduleItem>,
    val epochMs: Long = 0L
)