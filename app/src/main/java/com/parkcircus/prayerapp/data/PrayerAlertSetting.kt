package com.parkcircus.prayerapp.data

/**
 * Configuration for a specific prayer alert (Adhan/Reminder).
 */
data class PrayerAlertSetting(
    val prayerKey: String,
    val enabled: Boolean = true,
    val soundKey: String = "makkah_adhan",
    val soundUri: String? = null,
    val vibrate: Boolean = true
)
