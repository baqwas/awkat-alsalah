package com.parkcircus.prayerapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.parkcircus.prayerapp.data.model.PrayerScheduleItem
import java.util.Locale

object PrayerScheduler {

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_PRAYER_ICON = "extra_prayer_icon"
    const val EXTRA_ALERT_SOUND = "extra_alert_sound"

    fun scheduleAlarms(
        context: Context,
        prayers: List<PrayerScheduleItem>,
        soundPreferences: Map<String, String> = emptyMap(),
        enabledMap: Map<String, Boolean> = emptyMap()
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        prayers.forEachIndexed { index, prayer ->
            val prayerKey = prayer.name.lowercase(Locale.ROOT)
            val isEnabled = enabledMap[prayerKey] ?: true

            if (isEnabled && prayer.timeMs > now) {
                val soundKey = soundPreferences[prayerKey] ?: "makkah_adhan"

                val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                    putExtra(EXTRA_PRAYER_NAME, prayer.name)
                    putExtra(EXTRA_PRAYER_TIME, prayer.timeMs)
                    putExtra(EXTRA_PRAYER_ICON, prayer.icon)
                    putExtra(EXTRA_ALERT_SOUND, soundKey)
                }

                val requestCode = 1000 + index
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }

                val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        !alarmManager.canScheduleExactAlarms()
                    ) {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            prayer.timeMs,
                            pendingIntent
                        )
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            prayer.timeMs,
                            pendingIntent
                        )
                    } else {
                        alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            prayer.timeMs,
                            pendingIntent
                        )
                    }
                } catch (securityException: SecurityException) {
                    Log.w(
                        "PrayerScheduler",
                        "Exact alarm access unavailable; using an inexact alarm",
                        securityException
                    )
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        prayer.timeMs,
                        pendingIntent
                    )
                }
            }
        }
    }

    fun cancelAllAlarms(context: Context, totalCount: Int = 10) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (i in 0 until totalCount) {
            val intent = Intent(context, PrayerNotificationReceiver::class.java)
            val requestCode = 1000 + i
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_NO_CREATE
            }
            val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }
}