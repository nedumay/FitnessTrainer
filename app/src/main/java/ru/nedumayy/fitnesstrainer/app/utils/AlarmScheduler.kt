package ru.nedumayy.fitnesstrainer.app.utils

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import ru.nedumayy.fitnesstrainer.R
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_COUNT_DAY_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_COUNT_WEEK_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_DAYS_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_HOUR_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_ID_USER_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_MINUTE_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_NAME_KEY
import ru.nedumayy.fitnesstrainer.app.common.NOTIFICATION_ITEM_ID_KEY
import ru.nedumayy.fitnesstrainer.app.domain.model.notification.NotificationDashboard
import java.util.Calendar
import java.util.Locale

object AlarmScheduler {

    fun cancelAlarmsForReminder(context: Context, notificationDashboard: NotificationDashboard) {
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val days = context.resources.getStringArray(R.array.days)
        notificationDashboard.days.forEach { day ->
            val dayOfWeek = getDayOfWeek(days, day)
            if (day.isNotEmpty() && dayOfWeek != INVALID_DAY) {
                val requestCode = notificationDashboard.id * 10 + dayOfWeek
                createPendingIntent(context, notificationDashboard, day, requestCode).let {
                    alarmMgr.cancel(it)
                    it.cancel()
                }
            }
        }
    }

    fun scheduleAlarmsForReminder(context: Context, notificationDashboard: NotificationDashboard) {
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val days = context.resources.getStringArray(R.array.days)

        if (notificationDashboard.days.isNotEmpty()) {
            for (index in notificationDashboard.days.indices) {
                val day = notificationDashboard.days[index]
                if (day.isNotEmpty()) {
                    val dayOfWeek = getDayOfWeek(days, day)
                    if (dayOfWeek == INVALID_DAY) continue
                    val requestCode = notificationDashboard.id * 10 + dayOfWeek
                    val alarmIntent = createPendingIntent(
                        context,
                        notificationDashboard,
                        day,
                        requestCode
                    )
                    scheduleAlarm(notificationDashboard, dayOfWeek, alarmIntent, alarmMgr)
                }
            }
        }
    }

    private fun getDayOfWeek(days: Array<String>, day: String): Int {
        return when {
            day.equals(days[0], ignoreCase = true) -> Calendar.SUNDAY
            day.equals(days[1], ignoreCase = true) -> Calendar.MONDAY
            day.equals(days[2], ignoreCase = true) -> Calendar.TUESDAY
            day.equals(days[3], ignoreCase = true) -> Calendar.WEDNESDAY
            day.equals(days[4], ignoreCase = true) -> Calendar.THURSDAY
            day.equals(days[5], ignoreCase = true) -> Calendar.FRIDAY
            day.equals(days[6], ignoreCase = true) -> Calendar.SATURDAY
            else -> INVALID_DAY
        }
    }

    private const val INVALID_DAY = -1

    private fun createPendingIntent(
        context: Context,
        notificationDashboard: NotificationDashboard,
        day: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context.applicationContext, NotificationReceiver::class.java).apply {
            putExtra(NOTIFICATION_ITEM_ID_KEY, notificationDashboard.id)
            putExtra(NOTIFICATION_ITEM_ID_USER_KEY, notificationDashboard.idUser)
            putExtra(NOTIFICATION_ITEM_NAME_KEY, notificationDashboard.name)
            putExtra(NOTIFICATION_ITEM_HOUR_KEY, notificationDashboard.hour)
            putExtra(NOTIFICATION_ITEM_MINUTE_KEY, notificationDashboard.minute)
            putExtra(NOTIFICATION_ITEM_DAYS_KEY, notificationDashboard.days as ArrayList<String>)
            putExtra(NOTIFICATION_ITEM_COUNT_DAY_KEY, notificationDashboard.countDay)
            putExtra(NOTIFICATION_ITEM_COUNT_WEEK_KEY, notificationDashboard.countWeek)
            type = "$day - ${notificationDashboard.name}"
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleAlarm(
        notificationDashboard: NotificationDashboard,
        dayOfWeek: Int,
        alarmIntent: PendingIntent,
        alarmMgr: AlarmManager
    ) {
        val now = Calendar.getInstance(Locale.getDefault())
        val alarmTime = Calendar.getInstance(Locale.getDefault()).apply {
            set(Calendar.HOUR_OF_DAY, notificationDashboard.hour)
            set(Calendar.MINUTE, notificationDashboard.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
        }

        if (alarmTime.get(Calendar.DAY_OF_WEEK) != dayOfWeek || !alarmTime.after(now)) {
            alarmTime.add(Calendar.DAY_OF_YEAR, 7)
        }

        alarmMgr.setRepeating(
            AlarmManager.RTC_WAKEUP,
            alarmTime.timeInMillis,
            AlarmManager.INTERVAL_DAY * 7,
            alarmIntent
        )
    }
}
