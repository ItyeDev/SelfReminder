package com.ittay.selfreminder.ui.taskdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ittay.selfreminder.data.model.Recurrence
import com.ittay.selfreminder.data.model.SubTask
import com.ittay.selfreminder.data.model.Task
import com.ittay.selfreminder.data.repository.TaskRepository
import com.ittay.selfreminder.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubTaskDraft(
    val id: Long = 0L,
    val title: String = "",
    val reminderDateTimeMillis: Long? = null,
    val isCompleted: Boolean = false
)

data class TaskDetailUiState(
    val isLoading: Boolean = true,
    val title: String = "",
    val description: String = "",
    val dueDateTimeMillis: Long? = null,
    val reminderDateTimeMillis: Long? = null,
    val recurrence: Recurrence = Recurrence.NONE,
    val recurrenceIntervalDays: Int = 1,
    val subTasks: List<SubTaskDraft> = emptyList(),
    val showMigrateReminderDialog: Boolean = false,
    val savedAndExit: Boolean = false,
    val errorMessage: String? = null,
    /** ID of sub-task being edited (null = none) */
    val editingSubTaskIndex: Int? = null
)

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val repository: TaskRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val taskId: Long = savedStateHandle[Screen.TaskDetail.ARG] ?: -1L
    private val isNew get() = taskId == -1L

    private val _state = MutableStateFlow(TaskDetailUiState())
    val state: StateFlow<TaskDetailUiState> = _state.asStateFlow()

    init {
        if (!isNew) loadTask()
        else _state.update { it.copy(isLoading = false) }
    }

    private fun loadTask() = viewModelScope.launch {
        val tws = repository.getTaskWithSubTasks(taskId)
        if (tws == null) {
            _state.update { it.copy(isLoading = false, errorMessage = "Task not found") }
            return@launch
        }
        _state.update { _ ->
            TaskDetailUiState(
                isLoading = false,
                title = tws.task.title,
                description = tws.task.description,
                dueDateTimeMillis = tws.task.dueDateTimeMillis,
                reminderDateTimeMillis = tws.task.reminderDateTimeMillis,
                recurrence = tws.task.recurrence,
                recurrenceIntervalDays = tws.task.recurrenceIntervalDays.coerceAtLeast(1),
                subTasks = tws.subTasks.map { sub ->
                    SubTaskDraft(sub.id, sub.title, sub.reminderDateTimeMillis, sub.isCompleted)
                }
            )
        }
    }

    fun onTitleChange(v: String) = _state.update { it.copy(title = v) }
    fun onDescriptionChange(v: String) = _state.update { it.copy(description = v) }
    fun onDueDateChange(ms: Long?) = _state.update { it.copy(dueDateTimeMillis = ms) }
    fun onReminderChange(ms: Long?) = _state.update { it.copy(reminderDateTimeMillis = ms) }
    fun onRecurrenceChange(r: Recurrence) = _state.update { it.copy(recurrence = r) }
    fun onRecurrenceIntervalChange(days: Int) =
        _state.update { it.copy(recurrenceIntervalDays = days.coerceAtLeast(1)) }

    fun onAddSubTask() {
        val cur = _state.value
        // If task has a reminder and this is the first sub-task, ask to migrate
        if (cur.subTasks.isEmpty() && cur.reminderDateTimeMillis != null) {
            _state.update { it.copy(showMigrateReminderDialog = true) }
        } else {
            _state.update {
                it.copy(
                    subTasks = it.subTasks + SubTaskDraft(),
                    editingSubTaskIndex = it.subTasks.size
                )
            }
        }
    }

    fun onMigrateReminderToSubTasks(migrate: Boolean) {
        _state.update { s ->
            val newSubTasks = s.subTasks + SubTaskDraft(
                reminderDateTimeMillis = if (migrate) s.reminderDateTimeMillis else null
            )
            s.copy(
                showMigrateReminderDialog = false,
                reminderDateTimeMillis = if (migrate) null else s.reminderDateTimeMillis,
                recurrence = if (migrate) Recurrence.NONE else s.recurrence,
                subTasks = newSubTasks,
                editingSubTaskIndex = newSubTasks.lastIndex
            )
        }
    }

    fun onEditSubTask(index: Int) = _state.update { it.copy(editingSubTaskIndex = index) }

    fun onSubTaskTitleChange(index: Int, title: String) = _state.update {
        it.copy(subTasks = it.subTasks.toMutableList().also { list -> list[index] = list[index].copy(title = title) })
    }

    fun onSubTaskReminderChange(index: Int, ms: Long?) = _state.update {
        it.copy(subTasks = it.subTasks.toMutableList().also { list -> list[index] = list[index].copy(reminderDateTimeMillis = ms) })
    }

    fun onSubTaskEditDone() = _state.update { it.copy(editingSubTaskIndex = null) }

    fun onDeleteSubTask(index: Int) = viewModelScope.launch {
        val draft = _state.value.subTasks[index]
        if (draft.id != 0L) {
            repository.deleteSubTask(draft.id)
        }
        _state.update {
            it.copy(subTasks = it.subTasks.toMutableList().also { list -> list.removeAt(index) })
        }
    }

    fun onCompleteSubTask(index: Int) = viewModelScope.launch {
        val draft = _state.value.subTasks[index]
        if (draft.id != 0L) {
            repository.completeSubTask(draft.id)
        }
        _state.update {
            it.copy(
                subTasks = it.subTasks.toMutableList().also { list ->
                    list[index] = list[index].copy(isCompleted = true, reminderDateTimeMillis = null)
                }
            )
        }
    }

    fun onSave() = viewModelScope.launch {
        val s = _state.value
        if (s.title.isBlank()) {
            _state.update { it.copy(errorMessage = "Title is required") }
            return@launch
        }

        val task = Task(
            id = if (isNew) 0L else taskId,
            title = s.title.trim(),
            description = s.description.trim(),
            dueDateTimeMillis = s.dueDateTimeMillis,
            reminderDateTimeMillis = if (s.subTasks.isEmpty()) s.reminderDateTimeMillis else null,
            recurrence = if (s.subTasks.isEmpty()) s.recurrence else Recurrence.NONE,
            recurrenceIntervalDays = s.recurrenceIntervalDays
        )

        val savedId = repository.saveTask(task)

        // Persist sub-tasks
        val existingIds = s.subTasks.filter { it.id != 0L }.map { it.id }.toSet()
        if (!isNew) {
            val dbSubs = repository.getSubTasksForTask(taskId)
            dbSubs.filter { it.id !in existingIds }.forEach { repository.deleteSubTask(it.id) }
        }

        s.subTasks.forEach { draft ->
            if (draft.title.isBlank()) return@forEach
            val sub = SubTask(
                id = draft.id,
                taskId = savedId,
                title = draft.title.trim(),
                reminderDateTimeMillis = draft.reminderDateTimeMillis,
                isCompleted = draft.isCompleted
            )
            val subId = repository.saveSubTask(sub)
            // Schedule sub-task alarm
            if (draft.reminderDateTimeMillis != null &&
                draft.reminderDateTimeMillis > System.currentTimeMillis()
            ) {
                repository.scheduleSubTaskAlarm(sub.copy(id = subId), task.title)
            }
        }

        // Schedule / cancel task-level alarm
        if (s.subTasks.isEmpty() && s.reminderDateTimeMillis != null &&
            s.reminderDateTimeMillis > System.currentTimeMillis()
        ) {
            repository.scheduleTaskAlarm(task.copy(id = savedId))
        } else {
            repository.cancelTaskAlarm(savedId)
        }

        _state.update { it.copy(savedAndExit = true) }
    }

    fun clearError() = _state.update { it.copy(errorMessage = null) }
}
