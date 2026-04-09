package com.ittay.selfreminder.data.repository

import com.ittay.selfreminder.data.db.SubTaskDao
import com.ittay.selfreminder.data.db.TaskDao
import com.ittay.selfreminder.data.model.Recurrence
import com.ittay.selfreminder.data.model.SubTask
import com.ittay.selfreminder.data.model.Task
import com.ittay.selfreminder.data.model.TaskWithSubTasks
import com.ittay.selfreminder.notifications.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val subTaskDao: SubTaskDao,
    private val alarmScheduler: AlarmScheduler
) {

    // ---- Observation ----

    fun observeActiveTasks(): Flow<List<TaskWithSubTasks>> = taskDao.observeActiveTasks()

    fun observeDeletedTasks(): Flow<List<TaskWithSubTasks>> = taskDao.observeDeletedTasks()

    // ---- Reads ----

    suspend fun getTask(id: Long): Task? = taskDao.getTask(id)

    suspend fun getTaskWithSubTasks(id: Long): TaskWithSubTasks? =
        taskDao.getTaskWithSubTasks(id)

    suspend fun getSubTask(id: Long): SubTask? = subTaskDao.getSubTask(id)

    suspend fun getSubTasksForTask(taskId: Long): List<SubTask> =
        subTaskDao.getSubTasks(taskId)

    // ---- Task CRUD ----

    suspend fun saveTask(task: Task): Long {
        return if (task.id == 0L) {
            taskDao.insertTask(task)
        } else {
            taskDao.updateTask(task)
            task.id
        }
    }

    suspend fun completeTask(id: Long) {
        val tws = taskDao.getTaskWithSubTasks(id) ?: return
        cancelAllAlarmsForTask(tws)
        taskDao.softDeleteTask(
            id = id,
            reason = "completed",
            now = System.currentTimeMillis(),
            isCompleted = true
        )
    }

    suspend fun softDeleteTask(id: Long, reason: String) {
        val tws = taskDao.getTaskWithSubTasks(id) ?: return
        cancelAllAlarmsForTask(tws)
        taskDao.softDeleteTask(id, reason, System.currentTimeMillis())
    }

    /**
     * Returns the restored task, or null if not found.
     * Re-schedules alarms if reminders are still in the future.
     * If a reminder has already passed, clears it (returns task with cleared reminder).
     */
    suspend fun restoreTask(id: Long): Task? {
        taskDao.restoreTask(id)
        val tws = taskDao.getTaskWithSubTasks(id) ?: return null
        val task = tws.task
        val now = System.currentTimeMillis()

        if (tws.subTasks.isEmpty()) {
            val reminder = task.reminderDateTimeMillis
            if (reminder != null) {
                if (reminder > now) {
                    alarmScheduler.scheduleTaskAlarm(task)
                } else {
                    // Past reminder — clear it
                    val cleared = task.copy(reminderDateTimeMillis = null, recurrence = Recurrence.NONE)
                    taskDao.updateTask(cleared)
                    return cleared
                }
            }
        } else {
            tws.subTasks.forEach { sub ->
                val reminder = sub.reminderDateTimeMillis
                if (reminder != null) {
                    if (reminder > now) {
                        alarmScheduler.scheduleSubTaskAlarm(sub, task.title)
                    } else {
                        subTaskDao.updateSubTask(sub.copy(reminderDateTimeMillis = null))
                    }
                }
            }
        }
        return task
    }

    suspend fun permanentlyDeleteTask(id: Long) {
        val task = taskDao.getTask(id) ?: return
        taskDao.deleteTask(task)
    }

    suspend fun purgeOldDeletedTasks() {
        val threshold = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        taskDao.purgeOldDeletedTasks(threshold)
    }

    suspend fun emptyRecycleBin() {
        taskDao.deleteAllFromBin()
    }

    // ---- SubTask CRUD ----

    suspend fun saveSubTask(subTask: SubTask): Long {
        return if (subTask.id == 0L) {
            subTaskDao.insertSubTask(subTask)
        } else {
            subTaskDao.updateSubTask(subTask)
            subTask.id
        }
    }

    suspend fun completeSubTask(id: Long) {
        val sub = subTaskDao.getSubTask(id) ?: return
        alarmScheduler.cancelSubTaskAlarm(sub.id)
        subTaskDao.updateSubTask(sub.copy(isCompleted = true, reminderDateTimeMillis = null))
    }

    suspend fun deleteSubTask(id: Long) {
        val sub = subTaskDao.getSubTask(id) ?: return
        alarmScheduler.cancelSubTaskAlarm(sub.id)
        subTaskDao.deleteSubTask(sub)
    }

    // ---- Alarm helpers ----

    suspend fun scheduleTaskAlarm(task: Task) = alarmScheduler.scheduleTaskAlarm(task)

    suspend fun cancelTaskAlarm(taskId: Long) = alarmScheduler.cancelTaskAlarm(taskId)

    suspend fun scheduleSubTaskAlarm(sub: SubTask, parentTitle: String) =
        alarmScheduler.scheduleSubTaskAlarm(sub, parentTitle)

    suspend fun cancelSubTaskAlarm(subTaskId: Long) =
        alarmScheduler.cancelSubTaskAlarm(subTaskId)

    /** Re-schedules all future alarms (called after device reboot). */
    suspend fun rescheduleAllAlarms() {
        val now = System.currentTimeMillis()
        val tasks = taskDao.getActiveTasksWithReminders()
        tasks.forEach { task ->
            val tws = taskDao.getTaskWithSubTasks(task.id) ?: return@forEach
            if (tws.subTasks.isEmpty()) {
                val r = task.reminderDateTimeMillis
                if (r != null && r > now) alarmScheduler.scheduleTaskAlarm(task)
            }
        }
        val subs = subTaskDao.getAllSubTasksWithReminders()
        subs.forEach { sub ->
            val r = sub.reminderDateTimeMillis
            if (r != null && r > now) {
                val parent = taskDao.getTask(sub.taskId)
                if (parent != null && !parent.isDeleted) {
                    alarmScheduler.scheduleSubTaskAlarm(sub, parent.title)
                }
            }
        }
    }

    // ---- Recurrence helpers ----

    fun computeNextOccurrence(task: Task): Long? {
        val base = task.reminderDateTimeMillis ?: return null
        return when (task.recurrence) {
            Recurrence.NONE -> null
            Recurrence.DAILY -> base + 24 * 60 * 60 * 1000L
            Recurrence.WEEKLY -> base + 7 * 24 * 60 * 60 * 1000L
            Recurrence.MONTHLY -> Calendar.getInstance().apply {
                timeInMillis = base; add(Calendar.MONTH, 1)
            }.timeInMillis
            Recurrence.CUSTOM -> {
                val days = task.recurrenceIntervalDays.coerceAtLeast(1)
                base + days * 24L * 60 * 60 * 1000
            }
        }
    }

    suspend fun advanceRecurringTask(taskId: Long) {
        val task = taskDao.getTask(taskId) ?: return
        val next = computeNextOccurrence(task) ?: return
        val updated = task.copy(reminderDateTimeMillis = next)
        taskDao.updateTask(updated)
        alarmScheduler.scheduleTaskAlarm(updated)
    }

    // ---- Private ----

    private suspend fun cancelAllAlarmsForTask(tws: TaskWithSubTasks) {
        alarmScheduler.cancelTaskAlarm(tws.task.id)
        tws.subTasks.forEach { alarmScheduler.cancelSubTaskAlarm(it.id) }
    }
}
