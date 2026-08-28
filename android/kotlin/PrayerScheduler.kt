package com.parkcircus.prayerapp

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.parkcircus.prayerapp.data.PrayerAlertSetting
import com.parkcircus.prayerapp.data.PrayerScheduleItem
import com.parkcircus.prayerapp.data.PrayerTimeItem

/**
 * Robust scheduler using the System AlarmManager.
 * Automatically clears past registers, filters next entries, and queues modern reminders.
 */
object PrayerScheduler {
    private const val TAG = "PrayerScheduler"

    @SuppressLint("ScheduleExactAlarm")
    fun updateCalculatedSchedules(
        context: Context,
        items: List<PrayerTimeItem>,
        alerts: Map<String, PrayerAlertSetting>? = null
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        // Loop and register each structured time
        for (item in items) {
            val prayerName = item.name
            val prayerKey = prayerName.lowercase()
            
            // Check if user disabled notification for this specific prayer
            val alertSetting = alerts?.get(prayerKey)
            val isEnabled = alertSetting?.enabled ?: (prayerKey != "sunrise")
            val soundKey = alertSetting?.soundKey ?: "makkah_adhan"
            val shouldVibrate = alertSetting?.vibrate ?: true

            // We use simple mapped codes to identify separate PendingIntent items
            val requestCode = when (prayerKey) {
                "fajr" -> 201
                "sunrise" -> 202
                "dhuhr" -> 203
                "asr" -> 204
                "maghrib" -> 205
                "isha" -> 206
                else -> 200
            }

            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                putExtra("prayer_name", prayerName)
                putExtra("prayer_icon", item.icon)
                putExtra("sound_key", soundKey)
                putExtra("should_vibrate", shouldVibrate)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Cancel any old registers of this prayer first
            alarmManager.cancel(pendingIntent)

            // If prayer alert is disabled by user, skip scheduling
            if (!isEnabled) {
                Log.d(TAG, "Notification alert for $prayerName is disabled by user. Skipped.")
                continue
            }

            // If time is in the future, schedule fresh reminder
            if (item.timeMs > now) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        // Support exact reminders when app is idle
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                item.timeMs,
                                pendingIntent
                            )
                        } else {
                            // Fallback for Android 12+ without special exact permission or pre-S
                            alarmManager.setAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                item.timeMs,
                                pendingIntent
                            )
                        }
                    } else {
                        // Standard older APIs
                        alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            item.timeMs,
                            pendingIntent
                        )
                    }
                    Log.d(TAG, "Scheduled successfully: $prayerName [Sound: $soundKey] at timestamp ${item.timeMs}")
                } catch (e: Exception) {
                    Log.e(TAG, "Failure scheduling $prayerName alert: ${e.message}", e)
                }
            } else {
                Log.d(TAG, "Skipping passed time: $prayerName (${item.timeMs} is behind $now)")
            }
        }
    }
}
