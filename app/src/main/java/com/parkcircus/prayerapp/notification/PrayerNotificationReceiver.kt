package com.parkcircus.prayerapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.parkcircus.prayerapp.R

class PrayerNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Prayer"
        val prayerIcon = intent.getStringExtra("prayer_icon") ?: "🕌"
        val isPreReminder = intent.getBooleanExtra("is_pre_reminder", false)
        val preMinutes = intent.getIntExtra("pre_minutes", 10)
        val isImsak = intent.getBooleanExtra("is_imsak", false)

        val channelId = "prayer_alerts_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Prayer Alerts & Adhan",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for Islamic prayer times"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val title = when {
            isImsak -> "$prayerIcon Imsak Alert (Suhoor Cutoff)"
            isPreReminder -> "⏳ $prayerName in $preMinutes Minutes"
            else -> "$prayerIcon Time for $prayerName"
        }

        val text = when {
            isImsak -> "Fasting begins in 10 minutes. Please complete your Suhoor."
            isPreReminder -> "Prepare for $prayerName prayer."
            else -> "It is now time for $prayerName prayer."
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}