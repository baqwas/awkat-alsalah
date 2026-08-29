package com.parkcircus.prayerapp

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.parkcircus.prayerapp.data.PrayerAlertSetting
import com.parkcircus.prayerapp.data.model.PrayerName
import com.parkcircus.prayerapp.data.model.PrayerTimeItem

object PrayerScheduler {
    private const val TAG = "PrayerScheduler"

    @SuppressLint("ScheduleExactAlarm")
    fun updateCalculatedSchedules(
        context: Context,
        items: List<PrayerTimeItem>,
        alerts: Map<String, PrayerAlertSetting>? = null,
        preAdhanMinutes: Int = 10,
        imsakEnabled: Boolean = true
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        // 1. Schedule standard Adhan alarms
        for (item in items) {
            val prayerKey = item.name.key
            val prayerDisplayName = item.name.displayName

            val alertSetting = alerts?.get(prayerKey)
            val isEnabled = alertSetting?.enabled ?: (item.name != PrayerName.SUNRISE)
            val soundKey = alertSetting?.soundKey ?: "makkah_adhan"
            val shouldVibrate = alertSetting?.vibrate ?: true

            val requestCode = when (item.name) {
                PrayerName.FAJR -> 201
                PrayerName.SUNRISE -> 202
                PrayerName.DHUHR -> 203
                PrayerName.ASR -> 204
                PrayerName.MAGHRIB -> 205
                PrayerName.ISHA -> 206
            }

            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                putExtra("prayer_name", prayerDisplayName)
                putExtra("prayer_icon", item.icon)
                putExtra("sound_key", soundKey)
                putExtra("should_vibrate", shouldVibrate)
                putExtra("is_pre_reminder", false)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pendingIntent)

            if (isEnabled && item.timeMs > now) {
                scheduleExactAlarm(alarmManager, item.timeMs, pendingIntent)
                Log.d(TAG, "Scheduled Adhan: $prayerDisplayName at ${item.timeMs}")
            }

            // 2. Schedule Pre-Adhan Preparation Reminder (10m / 15m prior)
            if (isEnabled && preAdhanMinutes > 0 && item.name != PrayerName.SUNRISE) {
                val preTimeMs = item.timeMs - (preAdhanMinutes * 60 * 1000)
                val preRequestCode = requestCode + 1000

                val preIntent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                    putExtra("prayer_name", prayerDisplayName)
                    putExtra("prayer_icon", item.icon)
                    putExtra("sound_key", "subtle_chime")
                    putExtra("should_vibrate", true)
                    putExtra("is_pre_reminder", true)
                    putExtra("pre_minutes", preAdhanMinutes)
                }

                val prePendingIntent = PendingIntent.getBroadcast(
                    context,
                    preRequestCode,
                    preIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                alarmManager.cancel(prePendingIntent)

                if (preTimeMs > now) {
                    scheduleExactAlarm(alarmManager, preTimeMs, prePendingIntent)
                    Log.d(TAG, "Scheduled Pre-Adhan ($preAdhanMinutes min prior) for $prayerDisplayName")
                }
            }
        }

        // 3. Schedule Imsak (Suhoor Cutoff) Alert for Fasting
        val fajrItem = items.find { it.name == PrayerName.FAJR }
        if (imsakEnabled && fajrItem != null) {
            val imsakTimeMs = fajrItem.timeMs - (10 * 60 * 1000)
            val imsakIntent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                putExtra("prayer_name", "Imsak (Suhoor End)")
                putExtra("prayer_icon", "🥣")
                putExtra("sound_key", "subtle_chime")
                putExtra("should_vibrate", true)
                putExtra("is_imsak", true)
            }

            val imsakPending = PendingIntent.getBroadcast(
                context,
                299,
                imsakIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(imsakPending)
            if (imsakTimeMs > now) {
                scheduleExactAlarm(alarmManager, imsakTimeMs, imsakPending)
                Log.d(TAG, "Scheduled Imsak warning at $imsakTimeMs")
            }
        }
    }

    private fun scheduleExactAlarm(alarmManager: AlarmManager, triggerMs: Long, pendingIntent: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)
                }
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerMs, pendingIntent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Alarm schedule error: ${e.message}")
        }
    }
}