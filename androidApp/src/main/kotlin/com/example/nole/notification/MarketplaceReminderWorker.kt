package com.example.nole.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nole.R

class MarketplaceReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        ensureChannel(applicationContext)
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("NOLE")
            .setContentText("Tienes actividad pendiente en el marketplace")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(applicationContext)
                .notify(NOTIFICATION_ID, notification)
            Result.success()
        } catch (_: SecurityException) {
            // Sin permiso POST_NOTIFICATIONS en API 33+: no fallar el worker.
            Result.success()
        }
    }

    companion object {
        const val WORK_NAME = "nole_marketplace_reminder"
        private const val CHANNEL_ID = "nole_marketplace"
        private const val NOTIFICATION_ID = 1001

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Marketplace",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Avisos de chats y actividad del marketplace"
            }
            manager.createNotificationChannel(channel)
        }
    }
}
