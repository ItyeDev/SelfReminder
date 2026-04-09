package com.ittay.selfreminder.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ittay.selfreminder.data.model.TaskWithSubTasks
import com.ittay.selfreminder.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOrder { CREATED_DATE_DESC, DUE_DATE, TITLE }

data class FilterState(
    val hasReminder: Boolean? = null,
    val hasSubTasks: Boolean? = null
)

data class TaskListUiState(
    val tasks: List<TaskWithSubTasks> = emptyList(),
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.CREATED_DATE_DESC,
    val filter: FilterState = FilterState(),
    val undoTaskId: Long? = null,
    val undoTaskTitle: String? = null
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _sortOrder = MutableStateFlow(SortOrder.CREATED_DATE_DESC)
    private val _filter = MutableStateFlow(FilterState())
    private val _undoTaskId = MutableStateFlow<Long?>(null)
    private val _undoTaskTitle = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TaskListUiState> = combine(
        repository.observeActiveTasks(),
        _searchQuery,
        _sortOrder,
        _filter,
        _undoTaskId
    ) { tasks, query, sort, filter, undoId ->
        val filtered = tasks
            .filter { tws ->
                val q = query.trim()
                val matchQuery = q.isEmpty() ||
                    tws.task.title.contains(q, ignoreCase = true) ||
                    tws.subTasks.any { it.title.contains(q, ignoreCase = true) }

                val matchReminder = when (filter.hasReminder) {
                    true -> tws.task.reminderDateTimeMillis != null ||
                        tws.subTasks.any { it.reminderDateTimeMillis != null }
                    false -> tws.task.reminderDateTimeMillis == null &&
                        tws.subTasks.none { it.reminderDateTimeMillis != null }
                    null -> true
                }

                val matchSubTasks = when (filter.hasSubTasks) {
                    true -> tws.subTasks.isNotEmpty()
                    false -> tws.subTasks.isEmpty()
                    null -> true
                }

                matchQuery && matchReminder && matchSubTasks
            }
            .let { list ->
                when (sort) {
                    SortOrder.CREATED_DATE_DESC -> list.sortedByDescending { it.task.createdAt }
                    SortOrder.DUE_DATE -> list.sortedBy { it.task.dueDateTimeMillis ?: Long.MAX_VALUE }
                    SortOrder.TITLE -> list.sortedBy { it.task.title.lowercase() }
                }
            }

        TaskListUiState(
            tasks = filtered,
            searchQuery = query,
            sortOrder = sort,
            filter = filter,
            undoTaskId = undoId,
            undoTaskTitle = _undoTaskTitle.value
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TaskListUiState())

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun onSortOrderChange(sort: SortOrder) { _sortOrder.value = sort }

    fun onFilterChange(filter: FilterState) { _filter.value = filter }

    fun onCompleteTask(taskId: Long) = viewModelScope.launch {
        repository.completeTask(taskId)
    }

    fun onSwipeDelete(taskId: Long, title: String) = viewModelScope.launch {
        repository.softDeleteTask(taskId, "swiped")
        _undoTaskId.value = taskId
        _undoTaskTitle.value = title
    }

    fun onUndoDelete() = viewModelScope.launch {
        val id = _undoTaskId.value ?: return@launch
        repository.restoreTask(id)
        clearUndo()
    }

    fun clearUndo() {
        _undoTaskId.value = null
        _undoTaskTitle.value = null
    }

    fun onDismissTask(taskId: Long) = viewModelScope.launch {
        repository.softDeleteTask(taskId, "dismissed")
    }

    init {
        // Purge old bin items and clean up passed reminders on startup
        viewModelScope.launch { repository.purgeOldDeletedTasks() }
    }
}
