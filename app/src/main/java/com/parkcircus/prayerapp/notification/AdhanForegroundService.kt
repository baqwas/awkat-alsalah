package com.parkcircus.prayerapp.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.parkcircus.prayerapp.R

class AdhanForegroundService : Service() {
    private var player: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val soundName = intent?.getStringExtra(EXTRA_SOUND) ?: "azan1"
        val resource = resources.getIdentifier(soundName, "raw", packageName)
        createChannel()
        startForeground(NOTIFICATION_ID, notification())
        player?.release()
        player = if (resource != 0) MediaPlayer.create(this, resource) else null
        player?.setOnCompletionListener { stopSelf() }
        player?.start()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, "Prayer audio", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun notification(): Notification =
        NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Playing prayer audio")
            .setOngoing(true)
            .build()

    companion object {
        const val EXTRA_SOUND = "sound_resource"
        private const val CHANNEL = "prayer_audio"
        private const val NOTIFICATION_ID = 401
    }
}
