package com.lutfi.nusantaraai

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class AlarmWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        return try {
            val prefs = applicationContext.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
            val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()

            val jadwalHelper = JadwalSalatHelper(applicationContext)
            // Memanggil ulang untuk mendaftarkan alarm 7 hari ke depan jika hilang
            jadwalHelper.jadwalkanAlarm7Hari(lat, lng)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}