package com.ittay.selfreminder

import com.ittay.selfreminder.data.db.SubTaskDao
import com.ittay.selfreminder.data.db.TaskDao
import com.ittay.selfreminder.data.model.Recurrence
import com.ittay.selfreminder.data.model.SubTask
import com.ittay.selfreminder.data.model.Task
import com.ittay.selfreminder.data.model.TaskWithSubTasks
import com.ittay.selfreminder.data.repository.TaskRepository
import com.ittay.selfreminder.notifications.AlarmScheduler
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskRepositoryTest {

    private lateinit var taskDao: TaskDao
    private lateinit var subTaskDao: SubTaskDao
    private lateinit var alarmScheduler: AlarmScheduler
    private lateinit var repository: TaskRepository

    @Before
    fun setup() {
        taskDao = mockk(relaxed = true)
        subTaskDao = mockk(relaxed = true)
        alarmScheduler = mockk(relaxed = true)
        repository = TaskRepository(taskDao, subTaskDao, alarmScheduler)
    }

    @Test
    fun `completeTask soft-deletes with reason completed and cancels alarms`() = runTest {
        val task = Task(id = 1L, title = "Test")
        val tws = TaskWithSubTasks(task, emptyList())
        coEvery { taskDao.getTaskWithSubTasks(1L) } returns tws

        repository.completeTask(1L)

        coVerify { alarmScheduler.cancelTaskAlarm(1L) }
        coVerify { taskDao.softDeleteTask(1L, "completed", any(), true) }
    }

    @Test
    fun `softDeleteTask with reason swiped cancels alarms`() = runTest {
        val sub = SubTask(id = 10L, taskId = 1L, title = "Sub")
        val task = Task(id = 1L, title = "Test")
        val tws = TaskWithSubTasks(task, listOf(sub))
        coEvery { taskDao.getTaskWithSubTasks(1L) } returns tws

        repository.softDeleteTask(1L, "swiped")

        coVerify { alarmScheduler.cancelTaskAlarm(1L) }
        coVerify { alarmScheduler.cancelSubTaskAlarm(10L) }
        coVerify { taskDao.softDeleteTask(1L, "swiped", any(), false) }
    }

    @Test
    fun `purgeOldDeletedTasks removes items older than 30 days`() = runTest {
        repository.purgeOldDeletedTasks()

        coVerify {
            taskDao.purgeOldDeletedTasks(
                withArg { threshold ->
                    val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000
                    assertTrue(
                        "Threshold should be ~30 days ago",
                        threshold < System.currentTimeMillis() - (thirtyDaysMs - 1000)
                    )
                }
            )
        }
    }

    @Test
    fun `deleteSubTask cancels alarm and removes from db`() = runTest {
        val sub = SubTask(id = 5L, taskId = 1L, title = "Sub")
        coEvery { subTaskDao.getSubTask(5L) } returns sub

        repository.deleteSubTask(5L)

        coVerify { alarmScheduler.cancelSubTaskAlarm(5L) }
        coVerify { subTaskDao.deleteSubTask(sub) }
    }

    @Test
    fun `restoreTask re-schedules future alarm`() = runTest {
        val futureMs = System.currentTimeMillis() + 60_000L
        val task = Task(id = 1L, title = "T", reminderDateTimeMillis = futureMs, recurrence = Recurrence.NONE)
        val tws = TaskWithSubTasks(task, emptyList())
        coEvery { taskDao.getTaskWithSubTasks(1L) } returns tws

        repository.restoreTask(1L)

        coVerify { taskDao.restoreTask(1L) }
        coVerify { alarmScheduler.scheduleTaskAlarm(task) }
    }

    @Test
    fun `restoreTask clears past reminder`() = runTest {
        val pastMs = System.currentTimeMillis() - 60_000L
        val task = Task(id = 1L, title = "T", reminderDateTimeMillis = pastMs, recurrence = Recurrence.NONE)
        val tws = TaskWithSubTasks(task, emptyList())
        coEvery { taskDao.getTaskWithSubTasks(1L) } returns tws

        val result = repository.restoreTask(1L)

        coVerify { taskDao.updateTask(match { it.reminderDateTimeMillis == null }) }
        assertNull(result?.reminderDateTimeMillis)
    }
}
