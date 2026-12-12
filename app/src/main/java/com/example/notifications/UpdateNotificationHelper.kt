package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.remote.AppUpdateCheckResult
import com.example.data.remote.AppUpdateDownloadState

object UpdateNotificationHelper {

    const val CHANNEL_ID = "vexora_updates"
    const val EXTRA_OPEN_UPDATES = "extra_open_updates"
    const val EXTRA_AUTO_INSTALL_UPDATES = "extra_auto_install_updates"
    private const val NOTIFICATION_ID = 7001
    private const val NOTIFICATION_DOWNLOADED_ID = 7002

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Actualizaciones de Vexora TV",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Avisos inmediatos cuando hay una nueva actualización disponible en GitHub"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun showUpdateAvailableNotification(
        context: Context,
        info: AppUpdateCheckResult
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openSettingsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_UPDATES, true)
        }

        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openSettingsIntent,
            pendingFlags
        )

        val shortText = "¡Actualización ya! Disponible v${info.remoteVersionName} (${info.remoteTag})"
        val expandedText =
            "¡Actualización ya! Nueva versión v${info.remoteVersionName} lista en GitHub (${info.releaseSizeLabel}). ${info.changelog}"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_vexora)
            .setContentTitle("Nueva actualización en Vexora TV")
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_notification_vexora,
                "Actualización ya",
                contentPendingIntent
            )
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun cancelUpdateAvailableNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }

    fun showUpdateDownloadedNotification(
        context: Context,
        downloaded: AppUpdateDownloadState.Downloaded
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openSettingsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_UPDATES, true)
            putExtra(EXTRA_AUTO_INSTALL_UPDATES, true)
        }

        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_DOWNLOADED_ID,
            openSettingsIntent,
            pendingFlags
        )

        val shortText = "Vexora TV v${downloaded.versionName} lista para instalar automáticamente"
        val expandedText =
            "Paquete verificado (${downloaded.fileSizeLabel}, SHA ${downloaded.sha256Short}). Toca para instalar Vexora TV v${downloaded.versionName} sin abrir archivos."

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_vexora)
            .setContentTitle("Actualización lista para instalar")
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_notification_vexora,
                "Instalar ahora",
                contentPendingIntent
            )
            .build()

        return runCatching {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(NOTIFICATION_ID)
            manager.notify(NOTIFICATION_DOWNLOADED_ID, notification)
            true
        }.getOrDefault(false)
    }
}
