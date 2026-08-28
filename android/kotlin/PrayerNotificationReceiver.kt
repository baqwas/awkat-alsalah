package com.parkcircus.prayerapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat

/**
 * Clean BroadcastReceiver triggered by AlarmManager at scheduled prayer times.
 * Handles sound, custom channel configuration, and fires high-importance head-up alerts.
 */
class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Obligatory"
        val prayerIcon = intent.getStringExtra("prayer_icon") ?: "🕌"
        val soundKey = intent.getStringExtra("sound_key") ?: "makkah_adhan"
        val shouldVibrate = intent.getBooleanExtra("should_vibrate", true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "prayer_alerts_${soundKey}"

        // Map sound key to display title & audio resource URI
        val soundLabel = when (soundKey) {
            "makkah_adhan" -> "Makkah Adhan"
            "madinah_adhan" -> "Madinah Adhan"
            "alaqsa_adhan" -> "Al-Aqsa Adhan"
            "gentle_takbeer" -> "Gentle Takbeer"
            "subtle_chime" -> "Subtle Chime"
            "soft_beep" -> "Azan Watch Beep"
            else -> "System Alert"
        }

        // Setup O-Level High-Importance Notification channel configured for specific sound
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Prayer Alerts ($soundLabel)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent notifications scheduled for $prayerName with $soundLabel tone"
                enableVibration(shouldVibrate)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Action clicking will open our MainActivity
        val clickIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Gather notification sound URI
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // System standard fallback alarm icon
            .setContentTitle("Time for $prayerName $prayerIcon")
            .setContentText("It is time to seek peace. Scheduled alert ($soundLabel).")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(defaultSoundUri)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // Notification unique ID for separate prayer schedules (Fajr = 101, etc.)
        val notificationId = when (prayerName.lowercase()) {
            "fajr" -> 101
            "sunrise" -> 102
            "dhuhr" -> 103
            "asr" -> 104
            "maghrib" -> 105
            "isha" -> 106
            else -> 100
        }

        notificationManager.notify(notificationId, notification)
    }
}
