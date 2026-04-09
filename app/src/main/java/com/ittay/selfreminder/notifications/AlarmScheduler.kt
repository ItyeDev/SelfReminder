package com.ittay.selfreminder.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.ittay.selfreminder.data.model.SubTask
import com.ittay.selfreminder.data.model.Task
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_SUBTASK_ID = "extra_subtask_id"
        const val EXTRA_IS_SUBTASK = "extra_is_subtask"

        /** Sub-task PendingIntent request codes are offset from task codes. */
        const val SUBTASK_OFFSET = 1_000_000
    }

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true

    fun scheduleTaskAlarm(task: Task) {
        val triggerAt = task.reminderDateTimeMillis ?: return
        if (triggerAt <= System.currentTimeMillis()) return
        val pi = taskPendingIntent(task.id) ?: return
        scheduleExact(triggerAt, pi)
    }

    fun scheduleSubTaskAlarm(subTask: SubTask, parentTaskTitle: String) {
        val triggerAt = subTask.reminderDateTimeMillis ?: return
        if (triggerAt <= System.currentTimeMillis()) return
        val pi = subTaskPendingIntent(subTask.id, subTask.taskId) ?: return
        scheduleExact(triggerAt, pi)
    }

    fun cancelTaskAlarm(taskId: Long) {
        val pi = taskPendingIntent(taskId) ?: return
        alarmManager.cancel(pi)
        pi.cancel()
    }

    fun cancelSubTaskAlarm(subTaskId: Long) {
        val pi = subTaskPendingIntent(subTaskId, 0L) ?: return
        alarmManager.cancel(pi)
        pi.cancel()
    }

    fun scheduleAt(triggerAtMillis: Long, taskId: Long, subTaskId: Long, isSubTask: Boolean) {
        val pi = if (isSubTask) {
            subTaskPendingIntent(subTaskId, taskId)
        } else {
            taskPendingIntent(taskId)
        } ?: return
        scheduleExact(triggerAtMillis, pi)
    }

    private fun scheduleExact(triggerAt: Long, pi: PendingIntent) {
        if (canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun taskPendingIntent(taskId: Long): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_SUBTASK_ID, 0L)
            putExtra(EXTRA_IS_SUBTASK, false)
        }
        return PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun subTaskPendingIntent(subTaskId: Long, taskId: Long): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_SUBTASK_ID, subTaskId)
            putExtra(EXTRA_IS_SUBTASK, true)
        }
        return PendingIntent.getBroadcast(
            context,
            (subTaskId + SUBTASK_OFFSET).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
