package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity

object NotificationHelper {
    const val CHANNEL_ID_STUDY = "buglem_study_reminders"
    const val CHANNEL_NAME_STUDY = "Çalışma ve Ders Hatırlatıcıları"

    const val CHANNEL_ID_MOTIVATION = "buglem_motivation"
    const val CHANNEL_NAME_MOTIVATION = "Günlük Motivasyon Bildirimleri"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val studyChannel = NotificationChannel(
                CHANNEL_ID_STUDY,
                CHANNEL_NAME_STUDY,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Günlük çalışma saati ve planlanan ders hatırlatmaları"
                enableVibration(true)
            }

            val motivationChannel = NotificationChannel(
                CHANNEL_ID_MOTIVATION,
                CHANNEL_NAME_MOTIVATION,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Günlük motivasyon sözleri ve başarı tebrikleri"
            }

            notificationManager.createNotificationChannel(studyChannel)
            notificationManager.createNotificationChannel(motivationChannel)
        }
    }

    fun sendImmediateNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int = (System.currentTimeMillis() % 10000).toInt()
    ) {
        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_STUDY)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            // Permission not granted yet
        }
    }
}
