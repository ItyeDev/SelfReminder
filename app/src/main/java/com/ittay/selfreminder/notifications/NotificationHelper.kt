package com.ittay.selfreminder.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ittay.selfreminder.MainActivity
import com.ittay.selfreminder.R

object NotificationHelper {

    const val CHANNEL_ID = "reminders"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_SUBTASK_ID = "extra_subtask_id"
    const val EXTRA_IS_SUBTASK = "extra_is_subtask"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            enableVibration(true)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    fun showReminderNotification(
        context: Context,
        notificationId: Int,
        taskId: Long,
        subTaskId: Long,
        isSubTask: Boolean,
        title: String,
        text: String
    ) {
        // Tap → open app
        val tapPi = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TASK_ID, taskId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze → transparent SnoozePickerActivity
        val snoozePi = PendingIntent.getActivity(
            context,
            notificationId + 10_000,
            Intent(context, SnoozePickerActivity::class.java).apply {
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_SUBTASK_ID, subTaskId)
                putExtra(EXTRA_IS_SUBTASK, isSubTask)
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Dismiss → BroadcastReceiver (moves task to recycle bin)
        val dismissPi = PendingIntent.getBroadcast(
            context,
            notificationId + 20_000,
            Intent(context, DismissReceiver::class.java).apply {
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_SUBTASK_ID, subTaskId)
                putExtra(EXTRA_IS_SUBTASK, isSubTask)
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(tapPi)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(
                R.drawable.ic_snooze,
                context.getString(R.string.action_snooze),
                snoozePi
            )
            .addAction(
                R.drawable.ic_dismiss,
                context.getString(R.string.action_dismiss),
                dismissPi
            )
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun cancelNotification(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }

    fun taskNotificationId(taskId: Long): Int = taskId.toInt()

    fun subTaskNotificationId(subTaskId: Long): Int =
        (subTaskId + AlarmScheduler.SUBTASK_OFFSET).toInt()
}
