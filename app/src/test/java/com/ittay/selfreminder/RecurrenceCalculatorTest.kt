package com.ittay.selfreminder

import com.ittay.selfreminder.data.model.Recurrence
import com.ittay.selfreminder.data.model.Task
import com.ittay.selfreminder.notifications.AlarmScheduler
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class RecurrenceCalculatorTest {

    private val alarmScheduler = mockk<AlarmScheduler>(relaxed = true)

    private fun makeRepo() = com.ittay.selfreminder.data.repository.TaskRepository(
        taskDao = mockk(relaxed = true),
        subTaskDao = mockk(relaxed = true),
        alarmScheduler = alarmScheduler
    )

    @Test
    fun `NONE recurrence returns null`() {
        val repo = makeRepo()
        val task = Task(title = "T", reminderDateTimeMillis = 1_000_000L, recurrence = Recurrence.NONE)
        assertNull(repo.computeNextOccurrence(task))
    }

    @Test
    fun `DAILY adds 24 hours`() {
        val repo = makeRepo()
        val base = 1_000_000L
        val task = Task(title = "T", reminderDateTimeMillis = base, recurrence = Recurrence.DAILY)
        assertEquals(base + 24 * 60 * 60 * 1000L, repo.computeNextOccurrence(task))
    }

    @Test
    fun `WEEKLY adds 7 days`() {
        val repo = makeRepo()
        val base = 1_000_000L
        val task = Task(title = "T", reminderDateTimeMillis = base, recurrence = Recurrence.WEEKLY)
        assertEquals(base + 7 * 24 * 60 * 60 * 1000L, repo.computeNextOccurrence(task))
    }

    @Test
    fun `MONTHLY adds one calendar month`() {
        val repo = makeRepo()
        val cal = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 15, 9, 0, 0) }
        val base = cal.timeInMillis
        val task = Task(title = "T", reminderDateTimeMillis = base, recurrence = Recurrence.MONTHLY)
        val next = repo.computeNextOccurrence(task)!!
        val nextCal = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(Calendar.FEBRUARY, nextCal.get(Calendar.MONTH))
        assertEquals(15, nextCal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `CUSTOM adds correct number of days`() {
        val repo = makeRepo()
        val base = 1_000_000L
        val task = Task(title = "T", reminderDateTimeMillis = base, recurrence = Recurrence.CUSTOM, recurrenceIntervalDays = 3)
        assertEquals(base + 3 * 24 * 60 * 60 * 1000L, repo.computeNextOccurrence(task))
    }

    @Test
    fun `CUSTOM with 0 interval defaults to 1 day`() {
        val repo = makeRepo()
        val base = 1_000_000L
        val task = Task(title = "T", reminderDateTimeMillis = base, recurrence = Recurrence.CUSTOM, recurrenceIntervalDays = 0)
        assertEquals(base + 24 * 60 * 60 * 1000L, repo.computeNextOccurrence(task))
    }

    @Test
    fun `null reminderDateTimeMillis always returns null`() {
        val repo = makeRepo()
        Recurrence.values().forEach { rec ->
            val task = Task(title = "T", reminderDateTimeMillis = null, recurrence = rec)
            assertNull("Expected null for $rec", repo.computeNextOccurrence(task))
        }
    }
}
