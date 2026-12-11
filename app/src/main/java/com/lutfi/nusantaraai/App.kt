package com.lutfi.nusantaraai

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Menjalankan Worker setiap 6 jam untuk memastikan alarm tidak hilang
        val workRequest = PeriodicWorkRequestBuilder<AlarmWorker>(6, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "AlarmCheckWorker",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }
}