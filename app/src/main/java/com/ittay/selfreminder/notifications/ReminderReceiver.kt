package com.ittay.selfreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ittay.selfreminder.data.model.Recurrence
import com.ittay.selfreminder.di.ReceiverEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar

/** Fires when an alarm goes off. Posts the reminder notification. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(AlarmScheduler.EXTRA_TASK_ID, -1L)
        val subTaskId = intent.getLongExtra(AlarmScheduler.EXTRA_SUBTASK_ID, -1L)
        val isSubTask = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_SUBTASK, false)
        if (taskId == -1L) return

        val entry = EntryPointAccessors.fromApplication(
            context.applicationContext, ReceiverEntryPoint::class.java
        )
        val repository = entry.taskRepository()

        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (isSubTask && subTaskId != -1L) {
                    handleSubTaskAlarm(context, repository, taskId, subTaskId)
                } else {
                    handleTaskAlarm(context, repository, entry.alarmScheduler(), taskId)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handleSubTaskAlarm(
        context: Context,
        repository: com.ittay.selfreminder.data.repository.TaskRepository,
        taskId: Long,
        subTaskId: Long
    ) {
        val sub = repository.getSubTask(subTaskId) ?: return
        val parent = repository.getTask(taskId) ?: return
        if (parent.isDeleted || sub.isCompleted) return

        NotificationHelper.showReminderNotification(
            context = context,
            notificationId = NotificationHelper.subTaskNotificationId(subTaskId),
            taskId = taskId,
            subTaskId = subTaskId,
            isSubTask = true,
            title = parent.title,
            text = sub.title
        )
    }

    private suspend fun handleTaskAlarm(
        context: Context,
        repository: com.ittay.selfreminder.data.repository.TaskRepository,
        alarmScheduler: AlarmScheduler,
        taskId: Long
    ) {
        val task = repository.getTask(taskId) ?: return
        if (task.isDeleted || task.isCompleted) return

        NotificationHelper.showReminderNotification(
            context = context,
            notificationId = NotificationHelper.taskNotificationId(taskId),
            taskId = taskId,
            subTaskId = -1L,
            isSubTask = false,
            title = task.title,
            text = task.description.ifBlank {
                context.getString(com.ittay.selfreminder.R.string.reminder_notification_text)
            }
        )

        // Advance recurring task
        if (task.recurrence != Recurrence.NONE) {
            val next = computeNextOccurrence(task)
            if (next != null) {
                val updated = task.copy(reminderDateTimeMillis = next)
                repository.saveTask(updated)
                alarmScheduler.scheduleTaskAlarm(updated)
            }
        }
    }

    private fun computeNextOccurrence(task: com.ittay.selfreminder.data.model.Task): Long? {
        val base = task.reminderDateTimeMillis ?: return null
        return when (task.recurrence) {
            Recurrence.NONE -> null
            Recurrence.DAILY -> base + 24 * 60 * 60 * 1000L
            Recurrence.WEEKLY -> base + 7 * 24 * 60 * 60 * 1000L
            Recurrence.MONTHLY -> Calendar.getInstance()
                .apply { timeInMillis = base; add(Calendar.MONTH, 1) }.timeInMillis
            Recurrence.CUSTOM -> {
                val days = task.recurrenceIntervalDays.coerceAtLeast(1)
                base + days * 24L * 60 * 60 * 1000
            }
        }
    }
}
