package com.ittay.selfreminder.data.db

import androidx.room.*
import com.ittay.selfreminder.data.model.SubTask
import kotlinx.coroutines.flow.Flow

@Dao
interface SubTaskDao {

    @Query("SELECT * FROM sub_tasks WHERE taskId = :taskId ORDER BY id ASC")
    fun observeSubTasks(taskId: Long): Flow<List<SubTask>>

    @Query("SELECT * FROM sub_tasks WHERE taskId = :taskId ORDER BY id ASC")
    suspend fun getSubTasks(taskId: Long): List<SubTask>

    @Query("SELECT * FROM sub_tasks WHERE id = :id")
    suspend fun getSubTask(id: Long): SubTask?

    @Query("SELECT * FROM sub_tasks WHERE reminderDateTimeMillis IS NOT NULL")
    suspend fun getAllSubTasksWithReminders(): List<SubTask>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubTask(subTask: SubTask): Long

    @Update
    suspend fun updateSubTask(subTask: SubTask)

    @Delete
    suspend fun deleteSubTask(subTask: SubTask)

    @Query("DELETE FROM sub_tasks WHERE taskId = :taskId")
    suspend fun deleteSubTasksForTask(taskId: Long)
}
