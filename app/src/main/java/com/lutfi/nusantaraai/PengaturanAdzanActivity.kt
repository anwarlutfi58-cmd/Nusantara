package com.lutfi.nusantaraai

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanAdzanActivity : AppCompatActivity() {

    private val listVolume = arrayOf("Volume Alarm", "Volume Media", "Volume Notifikasi", "Volume Dering")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_adzan)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarAdzan)
        toolbar.setNavigationOnClickListener { finish() }

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val spinner = findViewById<Spinner>(R.id.spinnerVolumeAdzan)
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupNotif)
        
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listVolume)
        
        val savedVol = prefs.getString("volume_adzan", "alarm")
        spinner.setSelection(when(savedVol) { "media" -> 1; "notifikasi" -> 2; "dering" -> 3; else -> 0 })

        val savedMode = prefs.getString("mode_notif_adzan", "smart")
        when(savedMode) {
            "ultra" -> radioGroup.check(R.id.radioUltra)
            "senyap" -> radioGroup.check(R.id.radioSenyap)
            else -> radioGroup.check(R.id.radioSmart)
        }

        findViewById<Button>(R.id.btnSimpanAdzan).setOnClickListener {
            val valueVol = when(spinner.selectedItemPosition) { 1 -> "media"; 2 -> "notifikasi"; 3 -> "dering"; else -> "alarm" }
            val valueMode = when(radioGroup.checkedRadioButtonId) {
                R.id.radioUltra -> "ultra"
                R.id.radioSenyap -> "senyap"
                else -> "smart"
            }
            
            prefs.edit().apply {
                putString("volume_adzan", valueVol)
                putString("mode_notif_adzan", valueMode)
                apply()
            }
            Toast.makeText(this, "Pengaturan Adzan disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}