package com.krivykh.animeapp.profile.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.krivykh.animeapp.profile.R

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val userName = intent.getStringExtra(EXTRA_USER_NAME).orEmpty().ifBlank { "Студент" }
        val notificationManager = context.getSystemService(NotificationManager::class.java)

        createChannel(notificationManager)
        notificationManager.notify(NOTIFICATION_ID, buildNotification(context, userName))
    }

    private fun createChannel(notificationManager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel(CHANNEL_ID, "Напоминания о парах", NotificationManager.IMPORTANCE_HIGH)
                .also(notificationManager::createNotificationChannel)
        }
    }

    private fun buildNotification(context: Context, userName: String) =
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_class)
            .setContentTitle("Время любимой пары!")
            .setContentText("$userName, пора заходить на пару по мобильной разработке!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(createContentIntent(context))
            .setAutoCancel(true)
            .build()

    private fun createContentIntent(context: Context): PendingIntent? = context.packageManager
        .getLaunchIntentForPackage(context.packageName)
        ?.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK }
        ?.let { launchIntent ->
            PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

    companion object {
        const val CHANNEL_ID = "favorite_class_channel"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_USER_NAME = "extra_user_name"
    }
}
