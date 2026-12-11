package com.lutfi.nusantaraai

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class IzinActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_izin)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarIzin)
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<Button>(R.id.btnIzinNotif).setOnClickListener {
            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            })
        }

        findViewById<Button>(R.id.btnIzinAlarm).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                if (!alarmManager.canScheduleExactAlarms()) {
                    startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:$packageName")
                    })
                } else {
                    Toast.makeText(this, "Izin Alarm sudah aktif", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "HP Anda tidak membutuhkan izin ini", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnIzinBaterai).setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Buka Pengaturan > Baterai > Cari Nusantara AI", Toast.LENGTH_LONG).show()
            }
        }

        findViewById<Button>(R.id.btnAutostart).setOnClickListener {
            val panduan = "Untuk HP Vivo, Oppo, Realme, Xiaomi:\n\n1. Buka Pengaturan HP.\n2. Cari menu 'Autostart' atau 'Izin Latar Belakang'.\n3. Temukan Nusantara AI dan nyalakan (Aktifkan).\n4. Jika tidak bisa dibuka otomatis, cari manual menu tersebut."
            AlertDialog.Builder(this)
                .setTitle("Panduan Autostart")
                .setMessage(panduan)
                .setPositiveButton("Mengerti", null)
                .show()
        }

        findViewById<Button>(R.id.btnAppLock).setOnClickListener {
            val panduan = "Agar aplikasi tidak mati saat layar dikunci:\n\n1. Tekan tombol 'Kotak-kotak' (Recent Apps) di HP Anda.\n2. Cari aplikasi Nusantara AI.\n3. Tahan (tekan lama) atau tarik ke bawah.\n4. Ketuk ikon 'Gembok' (Lock) agar aplikasi terkunci."
            AlertDialog.Builder(this)
                .setTitle("Panduan Kunci Aplikasi")
                .setMessage(panduan)
                .setPositiveButton("Mengerti", null)
                .show()
        }
    }
}