package com.parkcircus.prayerapp.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object HijriCalendarEngine {

    fun getDualCalendarDates(epochMs: Long, locale: Locale = Locale.getDefault()): Pair<String, String> {
        val instant = Instant.ofEpochMilli(epochMs)
        val localDate = LocalDate.ofInstant(instant, ZoneId.systemDefault())

        val gregorianFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", locale)
        val gregorianString = localDate.format(gregorianFormatter)

        val hijriDate = HijrahDate.from(localDate)
        val hijriFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
        val hijriString = "${hijriDate.format(hijriFormatter)} AH"

        return Pair(gregorianString, hijriString)
    }
}