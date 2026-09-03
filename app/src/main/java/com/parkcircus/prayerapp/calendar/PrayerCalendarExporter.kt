package com.parkcircus.prayerapp.calendar

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import androidx.core.content.FileProvider
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object PrayerCalendarExporter {
    fun calendarIntent(prayer: PrayerScheduleItem): Intent =
        Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI).apply {
            putExtra(CalendarContract.Events.TITLE, "${prayer.name} Prayer")
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, prayer.timeMs)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, prayer.timeMs + 15 * 60_000L)
            putExtra(CalendarContract.Events.DESCRIPTION, "Awkat Alsalah prayer time")
        }

    fun createIcs(context: Context, prayers: List<PrayerScheduleItem>): Intent {
        val formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC)
        val body = buildString {
            appendLine("BEGIN:VCALENDAR")
            appendLine("VERSION:2.0")
            appendLine("PRODID:-//Awkat Alsalah//Prayer Times//EN")
            prayers.forEach {
                appendLine("BEGIN:VEVENT")
                appendLine("UID:awkat-${it.name.lowercase()}-${it.timeMs}@awkat-alsalah")
                appendLine("DTSTART:${formatter.format(Instant.ofEpochMilli(it.timeMs))}")
                appendLine("DTEND:${formatter.format(Instant.ofEpochMilli(it.timeMs + 15 * 60_000L))}")
                appendLine("SUMMARY:${it.name} Prayer")
                appendLine("END:VEVENT")
            }
            appendLine("END:VCALENDAR")
        }
        val file = File(context.cacheDir, "awkat-alsalah-prayers.ics").apply { writeText(body) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/calendar"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
