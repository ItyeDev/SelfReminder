package com.ittay.selfreminder.data.db

import androidx.room.*
import com.ittay.selfreminder.data.model.Task
import com.ittay.selfreminder.data.model.TaskWithSubTasks
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Transaction
    @Query("SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeActiveTasks(): Flow<List<TaskWithSubTasks>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE isDeleted = 1 ORDER BY deletedAtMillis DESC")
    fun observeDeletedTasks(): Flow<List<TaskWithSubTasks>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskWithSubTasks(id: Long): TaskWithSubTasks?

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTask(id: Long): Task?

    @Query("SELECT * FROM tasks WHERE isDeleted = 0 AND reminderDateTimeMillis IS NOT NULL")
    suspend fun getActiveTasksWithReminders(): List<Task>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query(
        "UPDATE tasks SET isDeleted = 1, isCompleted = :isCompleted, " +
            "deletedReason = :reason, deletedAtMillis = :now WHERE id = :id"
    )
    suspend fun softDeleteTask(id: Long, reason: String, now: Long, isCompleted: Boolean = false)

    @Query(
        "UPDATE tasks SET isDeleted = 0, isCompleted = 0, " +
            "deletedReason = '', deletedAtMillis = NULL WHERE id = :id"
    )
    suspend fun restoreTask(id: Long)

    @Query("DELETE FROM tasks WHERE isDeleted = 1 AND deletedAtMillis < :thresholdMillis")
    suspend fun purgeOldDeletedTasks(thresholdMillis: Long)

    @Query("DELETE FROM tasks WHERE isDeleted = 1")
    suspend fun deleteAllFromBin()
}
