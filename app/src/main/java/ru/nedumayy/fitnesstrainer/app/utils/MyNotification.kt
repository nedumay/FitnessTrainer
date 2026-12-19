package ru.nedumayy.fitnesstrainer.app.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Build.VERSION
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ru.nedumayy.fitnesstrainer.R
import ru.nedumayy.fitnesstrainer.app.domain.model.notification.NotificationDashboard
import ru.nedumayy.fitnesstrainer.app.presentation.main.MainActivity

object MyNotification {

    private const val CHANNEL_ID = "workout_id"
    private const val CHANNEL_NAME = "Reminder workout"

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun createNotificationForWorkout(
        context: Context,
        notificationDashboard: NotificationDashboard
    ) {
        val notificationManager = NotificationManagerCompat.from(context)

        if (VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.setShowBadge(true)
            notificationManager.createNotificationChannel(channel)
        }

        val notificationBuilder = buildNotification(context, notificationDashboard)
        notificationManager.notify(notificationDashboard.id, notificationBuilder.build())
    }

    private fun buildNotification(
        context: Context,
        notificationDashboard: NotificationDashboard
    ): NotificationCompat.Builder {
        val startAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val contentIntent = PendingIntent.getActivity(
            context,
            notificationDashboard.id,
            startAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_gia_pay_background)
            .setContentTitle(notificationDashboard.name.ifEmpty { context.getString(R.string.app_name) })
            .setContentText(context.getString(R.string.text_notification))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
    }
}