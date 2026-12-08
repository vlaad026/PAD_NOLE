package com.example.nole.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nole.MainActivity
import com.example.nole.R

/**
 * Reminder local (WorkManager) del marketplace.
 * Cumple el rol de NotificationWorker: channel O+, título NOLE, PendingIntent con [EXTRA_TO_SCREEN].
 */
class MarketplaceReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        ensureChannel(applicationContext)

        val contentIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TO_SCREEN, SCREEN_CHATS)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            REQUEST_CODE,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("NOLE")
            .setContentText("Tienes actividad pendiente en el marketplace")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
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
        const val EXTRA_TO_SCREEN = "com.example.nole.EXTRA_TO_SCREEN"
        const val SCREEN_CHATS = "chats"

        private const val CHANNEL_ID = "nole_marketplace"
        private const val NOTIFICATION_ID = 1001
        private const val REQUEST_CODE = 1001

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
