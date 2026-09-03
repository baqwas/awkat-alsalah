package com.parkcircus.prayerapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationCompat
import com.parkcircus.prayerapp.notification.AdhanForegroundService

class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Obligatory"
        val prayerIcon = intent.getStringExtra("prayer_icon") ?: "🕌"
        val soundKey = intent.getStringExtra("sound_key") ?: "makkah_adhan"
        val shouldVibrate = intent.getBooleanExtra("should_vibrate", true)
        val isPreReminder = intent.getBooleanExtra("is_pre_reminder", false)
        val isImsak = intent.getBooleanExtra("is_imsak", false)
        val preMinutes = intent.getIntExtra("pre_minutes", 10)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = if (isPreReminder || isImsak) "prayer_pre_reminders" else "prayer_alerts_${soundKey}"

        val channelName = if (isPreReminder || isImsak) "Pre-Prayer & Fasting Reminders" else "Prayer Adhan Alerts ($soundKey)"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High-importance alerts for daily prayers and devotional reminders"
                enableVibration(shouldVibrate)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val clickIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val title = when {
            isImsak -> "🥣 Imsak Time (Suhoor Cutoff)"
            isPreReminder -> "⏳ $preMinutes Min Until $prayerName"
            else -> "Time for $prayerName $prayerIcon"
        }

        val text = when {
            isImsak -> "Suhoor ends now (10m before Fajr). Intend your fast for today."
            isPreReminder -> "Prepare for $prayerName (make wudu and head to the prayer space)."
            else -> "It is time to seek peace and perform $prayerName."
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(defaultSoundUri)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationId = when {
            isImsak -> 199
            isPreReminder -> 300 + prayerName.hashCode().rem(100)
            else -> 100 + prayerName.hashCode().rem(100)
        }

        notificationManager.notify(notificationId, notification)

        if (!isPreReminder && !isImsak) {
            val soundResource = when (soundKey) {
                "madinah_adhan" -> "azan2"
                "alaqsa_adhan" -> "azan3"
                else -> "azan1"
            }
            val serviceIntent = Intent(context, AdhanForegroundService::class.java)
                .putExtra(AdhanForegroundService.EXTRA_SOUND, soundResource)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
    }
}