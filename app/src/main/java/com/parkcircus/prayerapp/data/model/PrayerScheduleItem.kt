package com.parkcircus.prayerapp.data.model

import java.util.Date

data class PrayerScheduleItem(
    val name: String,
    val timeMs: Long,
    val icon: String = "",
    val isPassed: Boolean = false
)

data class PrayerTimeItem(
    val prayerName: PrayerName,
    val time: Date
)

typealias PrayerTimeItemLegacy = PrayerScheduleItem