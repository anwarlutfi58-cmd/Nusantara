package com.lutfi.nusantaraai

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat

class AdzanService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var isPlayingAdzan: Boolean = false

    override fun onCreate() {
        super.onCreate()
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NusantaraAI::AdzanWakeLock")
        wakeLock?.acquire(10 * 60 * 1000L) 
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        
        if (action == "STOP_AUDIO") {
            stopAudioAndSelf()
            return START_NOT_STICKY
        }

        if (isPlayingAdzan) return START_NOT_STICKY
        isPlayingAdzan = true

        val namaSalat = intent?.getStringExtra("NAMA_SALAT") ?: "Salat"
        val tipe = intent?.getStringExtra("TIPE") ?: "ADZAN"
        
        val channelId = "adzan_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Suara Adzan & Pengingat", NotificationManager.IMPORTANCE_HIGH)
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val judulNotif = if (tipe == "PENGINGAT") "Pengingat $namaSalat" else "Waktu $namaSalat"
        val isiNotif = if (tipe == "PENGINGAT") "Bersiap-siap untuk $namaSalat" else "Waktu Adzan Tiba"

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(judulNotif)
            .setContentText(isiNotif)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .build()

        startForeground(3, notification)

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val volumeSetting = prefs.getString("volume_adzan", "alarm") ?: "alarm"

        val audioAttributes = AudioAttributes.Builder()
        when (volumeSetting) {
            "media" -> audioAttributes.setUsage(AudioAttributes.USAGE_MEDIA)
            "notifikasi" -> audioAttributes.setUsage(AudioAttributes.USAGE_NOTIFICATION)
            "dering" -> audioAttributes.setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            else -> audioAttributes.setUsage(AudioAttributes.USAGE_ALARM)
        }.setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)

        val listWajib = listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya")

        try {
            mediaPlayer?.release()
            
            if (tipe == "PENGINGAT") {
                val customUri = prefs.getString("ringtone_$namaSalat", null)
                if (customUri != null) {
                    mediaPlayer = MediaPlayer.create(this, Uri.parse(customUri))
                } else {
                    mediaPlayer = MediaPlayer.create(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                }
            } else if (listWajib.contains(namaSalat)) {
                val resourceId = if (namaSalat == "Subuh") R.raw.subuh else R.raw.azan
                mediaPlayer = MediaPlayer.create(this, resourceId)
            } else {
                val customUri = prefs.getString("ringtone_$namaSalat", null)
                if (customUri != null) {
                    mediaPlayer = MediaPlayer.create(this, Uri.parse(customUri))
                } else {
                    mediaPlayer = MediaPlayer.create(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                }
            }

            mediaPlayer?.setAudioAttributes(audioAttributes.build())
            mediaPlayer?.isLooping = false
            mediaPlayer?.setOnCompletionListener { stopAudioAndSelf() }
            mediaPlayer?.setOnErrorListener { _, _, _ -> stopAudioAndSelf(); true }
            
            mediaPlayer?.start()
            
        } catch (e: Exception) {
            e.printStackTrace()
            stopAudioAndSelf()
        }

        return START_NOT_STICKY
    }

    private fun stopAudioAndSelf() {
        isPlayingAdzan = false
        try { mediaPlayer?.stop() } catch (e: Exception) {}
        mediaPlayer?.release()
        mediaPlayer = null
        if (wakeLock?.isHeld == true) wakeLock?.release()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(STOP_FOREGROUND_REMOVE)
        else @Suppress("DEPRECATION") stopForeground(true)
        stopSelf()
    }

    override fun onDestroy() {
        try { mediaPlayer?.release() } catch (e: Exception) {}
        mediaPlayer = null
        if (wakeLock?.isHeld == true) wakeLock?.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}