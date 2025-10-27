package com.example.a4app_development.ui.theme

import android.app.Application
import androidx.work.*
import com.example.a4app_development.worker.TipWorker
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import android.os.Build
import androidx.annotation.RequiresApi


class MyApp : Application() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        scheduleDailyTips()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun scheduleDailyTips() {

        val initialDelay = calculateInitialDelay()

        val workRequest = PeriodicWorkRequestBuilder<TipWorker>(15, TimeUnit.MINUTES)
//            PeriodicWorkRequestBuilder<TipWorker>(
//            1, TimeUnit.DAYS,     // every day run once
//            2, TimeUnit.HOURS     // 2 hours
//        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "daily_health_tips",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun calculateInitialDelay(): Long {
        val now = LocalDateTime.now()
        //every  day 9.00  trigger
        var target = now.withHour(9).withMinute(0).withSecond(0).withNano(0)
        if (now.hour >= 9) {
            target = target.plusDays(1)
        }
        return Duration.between(now, target).toMillis()
    }
}