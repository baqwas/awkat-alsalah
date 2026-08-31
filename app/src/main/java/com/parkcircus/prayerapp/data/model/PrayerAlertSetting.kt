package com.parkcircus.prayerapp.data.model

data class PrayerAlertSetting(
    val id: String,
    val name: String,
    val icon: String = "🕌",
    val enabled: Boolean = true,
    val sound: String = "makkah_adhan"
) {
    constructor(id: String, enabled: Boolean = true, sound: String = "makkah_adhan") :
        this(id = id, name = id.replaceFirstChar { it.titlecase() }, icon = "🕌", enabled = enabled, sound = sound)

    val prayerId: String get() = id
    val prayerName: String get() = name
    val isEnabled: Boolean get() = enabled
    val soundUri: String get() = sound
    val soundKey: String get() = sound
}