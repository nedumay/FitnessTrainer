package ru.nedumayy.fitnesstrainer.app.utils

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import ru.nedumayy.fitnesstrainer.app.domain.model.notification.NotificationDashboard

/**
 * @author Nedumayy (Samim).
 * Class NotificationReceiver (Broadcast receiver) for sending notifications when app is disabled.
 * Accepts intent from AlarmManager to get notification id.
 * Val startApp to launch app when notification is clicked.
 */

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val extras = intent.extras ?: return

        val id = extras.getInt(GET_NOTIFICATION_ITEM_ID, 0)
        val idUser = extras.getString(GET_NOTIFICATION_ITEM_ID_USER, "")
        val name = extras.getString(GET_NOTIFICATION_ITEM_NAME, "")
        val hour = extras.getInt(GET_NOTIFICATION_ITEM_HOUR, 0)
        val minute = extras.getInt(GET_NOTIFICATION_ITEM_MINUTE, 0)
        val days = extras.getStringArrayList(GET_NOTIFICATION_ITEM_DAYS) ?: listOf()
        val countDay = extras.getInt(GET_NOTIFICATION_ITEM_COUNT_DAY, 0)
        val countWeek = extras.getInt(GET_NOTIFICATION_ITEM_COUNT_WEEK, 0)

        val data = NotificationDashboard(
            id = id, idUser = idUser, name = name, hour = hour, minute = minute,
            days = days, countDay = countDay, countWeek = countWeek
        )

        // Проверка разрешения только для Android 13 (Tiramisu, API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        MyNotification.createNotificationForWorkout(context, data)
    }

    companion object {
        private const val GET_NOTIFICATION_ITEM_ID = "notification_item_id"
        private const val GET_NOTIFICATION_ITEM_ID_USER = "notification_item_id_user"
        private const val GET_NOTIFICATION_ITEM_NAME = "notification_item_name"
        private const val GET_NOTIFICATION_ITEM_HOUR = "notification_item_hour"
        private const val GET_NOTIFICATION_ITEM_MINUTE = "notification_item_minute"
        private const val GET_NOTIFICATION_ITEM_DAYS = "notification_item_days"
        private const val GET_NOTIFICATION_ITEM_COUNT_DAY = "notification_item_count_day"
        private const val GET_NOTIFICATION_ITEM_COUNT_WEEK = "notification_item_count_week"
    }
}

