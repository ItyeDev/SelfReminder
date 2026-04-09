package com.ittay.selfreminder.ui.recyclebin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ittay.selfreminder.data.model.TaskWithSubTasks
import com.ittay.selfreminder.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecycleBinUiState(
    val items: List<TaskWithSubTasks> = emptyList(),
    val restoreNeedNewReminderTaskId: Long? = null,
    val confirmEmptyBin: Boolean = false
)

@HiltViewModel
class RecycleBinViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    val uiState: StateFlow<RecycleBinUiState> = repository.observeDeletedTasks()
        .map { RecycleBinUiState(items = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RecycleBinUiState())

    private val _restoreNeedsNewReminder = MutableStateFlow<Long?>(null)
    private val _confirmEmptyBin = MutableStateFlow(false)

    val combinedState: StateFlow<RecycleBinUiState> = combine(
        repository.observeDeletedTasks(),
        _restoreNeedsNewReminder,
        _confirmEmptyBin
    ) { items, needsReminderId, confirmEmpty ->
        RecycleBinUiState(items, needsReminderId, confirmEmpty)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RecycleBinUiState())

    fun onRestore(taskId: Long) = viewModelScope.launch {
        val restored = repository.restoreTask(taskId)
        // If restored task had a past reminder, prompt user to set a new one
        if (restored != null && restored.reminderDateTimeMillis == null) {
            // Check if reminder was cleared during restore (past reminder case)
            val original = repository.getTask(taskId)
            if (original?.reminderDateTimeMillis == null) {
                _restoreNeedsNewReminder.value = taskId
            }
        }
    }

    fun onRestoreReminderDialogDismiss() { _restoreNeedsNewReminder.value = null }

    fun onPermanentDelete(taskId: Long) = viewModelScope.launch {
        repository.permanentlyDeleteTask(taskId)
    }

    fun onRequestEmptyBin() { _confirmEmptyBin.value = true }

    fun onConfirmEmptyBin() = viewModelScope.launch {
        repository.emptyRecycleBin()
        _confirmEmptyBin.value = false
    }

    fun onDismissEmptyBin() { _confirmEmptyBin.value = false }
}
