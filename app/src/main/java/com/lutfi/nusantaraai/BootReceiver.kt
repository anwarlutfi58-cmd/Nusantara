package com.lutfi.nusantaraai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Saat HP menyala, kita panggil JadwalSalatHelper untuk mendaftarkan ulang alarm
            val jadwalHelper = JadwalSalatHelper(context)
            
            // Menggunakan Coroutine untuk memanggil fungsi suspend
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    jadwalHelper.ambilLokasiDanWaktuSalat()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
