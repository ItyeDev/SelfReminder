package com.ittay.selfreminder.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateTimeMillis: Long? = null,
    /** Non-null only when the task has NO sub-tasks. */
    val reminderDateTimeMillis: Long? = null,
    val recurrence: Recurrence = Recurrence.NONE,
    /** Used only when recurrence == CUSTOM. */
    val recurrenceIntervalDays: Int = 0,
    val isCompleted: Boolean = false,
    /** true = item is in the Recycle Bin. */
    val isDeleted: Boolean = false,
    /** "completed" | "dismissed" | "swiped" */
    val deletedReason: String = "",
    val deletedAtMillis: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
