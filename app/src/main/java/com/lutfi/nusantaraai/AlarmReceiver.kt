package com.lutfi.nusantaraai

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val namaSalat = intent.getStringExtra("NAMA_SALAT") ?: "Salat"
        val tipe = intent.getStringExtra("TIPE") ?: "ADZAN"

        if (tipe == "HIJRI_NOTIF") {
            tampilkanNotifHijriah(context, namaSalat)
            Handler(Looper.getMainLooper()).postDelayed({
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.cancel(999)
            }, 20 * 60 * 1000L)
            return
        }

        val serviceIntent = Intent(context, AdzanService::class.java).apply {
            putExtra("NAMA_SALAT", namaSalat)
            putExtra("TIPE", tipe)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
        val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val helper = JadwalSalatHelper(context)
                helper.jadwalkanAlarm7Hari(lat, lng)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun tampilkanNotifHijriah(context: Context, infoPuasa: String) {
        val channelId = "hijriah_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Info Puasa Sunnah", NotificationManager.IMPORTANCE_DEFAULT)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_MONTH, 1) }
        // Tanggal Hijriah mengikuti pilihan pengguna, sama
        // dengan penentuan puasanya: Muhammadiyah KHGT,
        // NU rukyat/sidang isbat pemerintah.
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val ormas = prefs.getString("ramadan_mazhab", "NU") ?: "NU"
        val hariEpoch = LogikaPuasa.hariEpoch(
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH) + 1,
            cal.get(java.util.Calendar.DAY_OF_MONTH)
        )
        val hijriah = LogikaPuasa.tanggalHijriah(ormas, hariEpoch) ?: run {
            val icuCal = android.icu.util.Calendar.getInstance(
                android.icu.util.TimeZone.getDefault(),
                android.icu.util.ULocale.forLanguageTag("id-ID-u-ca-islamic-umalqura")
            )
            icuCal.timeInMillis = cal.timeInMillis
            LogikaPuasa.TanggalHijriah(
                icuCal.get(android.icu.util.Calendar.YEAR),
                icuCal.get(android.icu.util.Calendar.MONTH),
                icuCal.get(android.icu.util.Calendar.DAY_OF_MONTH)
            )
        }
        val hHari = hijriah.hari
        val hBulanIndex = hijriah.bulanIndex
        val hTahun = hijriah.tahun
        
        val namaBulan = arrayOf("Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir", "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban", "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah")
        val tanggalHijriah = "$hHari ${namaBulan.getOrElse(hBulanIndex) { "Bulan" }} $hTahun H"

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("🌙 Masuk Tanggal Hijriah Baru")
            .setContentText("Besok $tanggalHijriah — $infoPuasa")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Besok $tanggalHijriah.\n\nDisunnahkan puasa:\n$infoPuasa"))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(999, notification)
    }
}