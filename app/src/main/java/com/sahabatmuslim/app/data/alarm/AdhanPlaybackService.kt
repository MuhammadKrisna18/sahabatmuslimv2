package com.sahabatmuslim.app.data.alarm

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import com.sahabatmuslim.app.R
import com.sahabatmuslim.app.domain.model.PrayerType

class AdhanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_TYPE)
        val prayerType = prayerName?.let {
            runCatching { PrayerType.valueOf(it) }.getOrNull()
        } ?: PrayerType.DHUHR

        val notificationManager = AdhanNotificationManager(this)
        notificationManager.createChannel()
        val notification = notificationManager.buildAdhanNotification(prayerType)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                AdhanNotificationManager.NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(AdhanNotificationManager.NOTIFICATION_ID, notification)
        }

        playAdhanAudio()
        return START_NOT_STICKY
    }

    private fun playAdhanAudio() {
        stopMediaPlayer()
        val player = MediaPlayer.create(this, R.raw.adzan_sound) ?: run {
            stopSelf()
            return
        }
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        player.setOnCompletionListener {
            stopPlaybackAndSelf()
        }
        player.start()
        mediaPlayer = player
    }

    private fun stopPlaybackAndSelf() {
        stopMediaPlayer()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopMediaPlayer() {
        mediaPlayer?.run {
            if (isPlaying) {
                stop()
            }
            release()
        }
        mediaPlayer = null
    }

    override fun onDestroy() {
        stopMediaPlayer()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.sahabatmuslim.app.ACTION_STOP_ADHAN"
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
    }
}
