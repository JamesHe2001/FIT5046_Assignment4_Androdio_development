package com.example.a4app_development.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.a4app_development.R
import kotlin.random.Random

class TipWorker(
    private val ctx: Context,
    params: WorkerParameters
): CoroutineWorker(ctx, params) {

    companion object {
        private const val CHANNEL_ID = "health_tips"
        private val tips = listOf(
            "Remember to drink plenty of water, at least 8 glasses of water a day!",
            "Sitting for a long time? Get up and move around, do some stretching~",
            "Take a nap in the afternoon to improve your work efficiency in the afternoon.",
            "Eat more vegetables and fruits, a balanced diet is healthier.",
            "Put down your phone before going to bed and give yourself 30 minutes to relax."
        )
    }

    override suspend fun doWork(): Result {

        val tip = tips[Random.nextInt(tips.size)]

        createChannel()

        val notif = NotificationCompat.Builder(ctx, "health_tips")
            .setSmallIcon(R.drawable.heart)
            .setContentTitle("Health Tips")
            .setContentText(tip)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        mgr.notify(System.currentTimeMillis().toInt(), notif)

        return Result.success()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "health_tips", "Health Tips",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Random health tips of the day"
            }
            val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager
            mgr.createNotificationChannel(channel)
        }
    }
}
