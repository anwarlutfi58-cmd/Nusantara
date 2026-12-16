package com.lutfi.nusantaraai

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import android.support.v4.media.session.MediaSessionCompat

/**
 * Notifikasi pemutaran: hanya tiga tombol yang diizinkan Lutfi —
 * Putar/Jeda, Berikutnya, Tutup, berurutan, Tutup di sebelah
 * Berikutnya. Tidak ada tombol lain di notifikasi ini.
 *
 * Sengaja TANPA MediaStyle dan tanpa token sesi media: sejak
 * Android 13 panel media sistem menggambar tombolnya sendiri dari
 * sesi media dan mengabaikan aksi notifikasi, sehingga tombol
 * Tutup yang terpasang tidak tampil di sebelah Berikutnya di HP
 * nyata walau uji render membuktikan aksinya ada. Notifikasi
 * biasa menampilkan ketiga aksinya apa adanya.
 */
object NotifikasiPemutaran {

    const val CHANNEL_ID = "music_channel"

    /** Label tombol yang tampil, berurutan. Dipakai juga oleh uji render. */
    fun labelTombol(sedangMemutar: Boolean): List<String> = listOf(
        if (sedangMemutar) "Jeda" else "Putar",
        "Berikutnya",
        "Tutup"
    )

    fun buat(
        context: Context,
        judul: String,
        sedangMemutar: Boolean,
        @Suppress("UNUSED_PARAMETER") sesi: MediaSessionCompat?
    ): Notification {
        fun pending(requestCode: Int, aksi: String): PendingIntent {
            val intent = Intent(context, MusicService::class.java).apply { action = aksi }
            return PendingIntent.getService(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val putarJeda = pending(1, if (sedangMemutar) "PAUSE" else "RESUME")
        val berikutnya = pending(2, "NEXT")
        val tutup = pending(3, "STOP")
        val label = labelTombol(sedangMemutar)

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(judul)
            .setContentText("Nusantara AI")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(sedangMemutar)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                if (sedangMemutar) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play,
                label[0], putarJeda
            )
            .addAction(android.R.drawable.ic_media_next, label[1], berikutnya)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, label[2], tutup)
            .setDeleteIntent(tutup)
            .build()
    }
}
