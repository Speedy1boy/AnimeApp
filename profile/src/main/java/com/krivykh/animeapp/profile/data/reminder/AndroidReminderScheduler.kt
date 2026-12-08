package com.krivykh.animeapp.profile.data.reminder

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import com.krivykh.animeapp.profile.domain.ClassTime
import com.krivykh.animeapp.profile.domain.ReminderScheduler
import java.util.Calendar

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {

    private val alarmManager: AlarmManager by lazy {
        context.getSystemService(AlarmManager::class.java)
    }

    @SuppressLint("ScheduleExactAlarm")
    override fun schedule(userName: String, time: ClassTime) {
        val triggerAtMillis = nextTriggerMillis(time)
        val pendingIntent = createPendingIntent(userName)

        if (canScheduleExact()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    override fun areNotificationsEnabled(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    private fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    private fun createPendingIntent(userName: String): PendingIntent =
        Intent(context, NotificationReceiver::class.java)
            .putExtra(NotificationReceiver.EXTRA_USER_NAME, userName)
            .let { intent ->
                PendingIntent.getBroadcast(
                    context,
                    NotificationReceiver.NOTIFICATION_ID,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

    private fun nextTriggerMillis(time: ClassTime): Long = Calendar.getInstance()
        .apply {
            set(Calendar.HOUR_OF_DAY, time.hour)
            set(Calendar.MINUTE, time.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        .let { calendar ->
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.apply { add(Calendar.DAY_OF_YEAR, 1) }
            } else {
                calendar
            }
        }
        .timeInMillis
}
