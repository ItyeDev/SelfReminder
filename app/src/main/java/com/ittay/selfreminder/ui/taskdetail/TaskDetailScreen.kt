package com.ittay.selfreminder.ui.taskdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ittay.selfreminder.R
import com.ittay.selfreminder.data.model.Recurrence
import com.ittay.selfreminder.ui.components.RecurrencePicker
import com.ittay.selfreminder.ui.components.ReminderPicker
import com.ittay.selfreminder.ui.components.SnoozeBottomSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: Long,
    onNavigateBack: () -> Unit,
    viewModel: TaskDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showReminderPicker by remember { mutableStateOf(false) }
    var showRecurrencePicker by remember { mutableStateOf(false) }
    var showDueDatePicker by remember { mutableStateOf(false) }
    var showSnoozePicker by remember { mutableStateOf(false) }
    var subTaskReminderPickerIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(state.savedAndExit) {
        if (state.savedAndExit) onNavigateBack()
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    if (state.showMigrateReminderDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onMigrateReminderToSubTasks(false) },
            title = { Text(stringResource(R.string.migrate_reminder_title)) },
            text = { Text(stringResource(R.string.migrate_reminder_body)) },
            confirmButton = {
                TextButton(onClick = { viewModel.onMigrateReminderToSubTasks(true) }) {
                    Text(stringResource(R.string.yes_move))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onMigrateReminderToSubTasks(false) }) {
                    Text(stringResource(R.string.keep_on_task))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (taskId == -1L) stringResource(R.string.new_task) else stringResource(R.string.edit_task))
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (taskId != -1L && state.reminderDateTimeMillis != null) {
                        IconButton(onClick = { showSnoozePicker = true },
                            modifier = Modifier.semantics { contentDescription = "Snooze reminder" }) {
                            Icon(Icons.Filled.Snooze, contentDescription = null)
                        }
                    }
                    IconButton(
                        onClick = viewModel::onSave,
                        modifier = Modifier.semantics { contentDescription = "Save task" }
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title
            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text(stringResource(R.string.title)) },
                modifier = Modifier.fillMaxWidth()
                    .semantics { contentDescription = "Task title" },
                singleLine = true,
                isError = state.title.isBlank() && state.errorMessage != null
            )

            // Description
            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text(stringResource(R.string.description)) },
                modifier = Modifier.fillMaxWidth()
                    .semantics { contentDescription = "Task description" },
                minLines = 2,
                maxLines = 4
            )

            // Due date
            SectionButton(
                icon = Icons.Filled.CalendarToday,
                label = if (state.dueDateTimeMillis != null)
                    formatDateTime(state.dueDateTimeMillis)
                else stringResource(R.string.set_due_date),
                onClear = if (state.dueDateTimeMillis != null) ({
                    viewModel.onDueDateChange(null)
                }) else null,
                onClick = { showDueDatePicker = true },
                contentDesc = "Set due date"
            )

            // Reminder (only if no sub-tasks)
            if (state.subTasks.isEmpty()) {
                SectionButton(
                    icon = Icons.Filled.Alarm,
                    label = if (state.reminderDateTimeMillis != null)
                        formatDateTime(state.reminderDateTimeMillis)
                    else stringResource(R.string.set_reminder),
                    onClear = if (state.reminderDateTimeMillis != null) ({
                        viewModel.onReminderChange(null)
                        viewModel.onRecurrenceChange(Recurrence.NONE)
                    }) else null,
                    onClick = { showReminderPicker = true },
                    contentDesc = "Set reminder"
                )

                if (state.reminderDateTimeMillis != null) {
                    SectionButton(
                        icon = Icons.Filled.Repeat,
                        label = recurrenceLabel(state.recurrence, state.recurrenceIntervalDays),
                        onClear = if (state.recurrence != Recurrence.NONE) ({
                            viewModel.onRecurrenceChange(Recurrence.NONE)
                        }) else null,
                        onClick = { showRecurrencePicker = true },
                        contentDesc = "Set recurrence"
                    )
                }
            }

            HorizontalDivider()

            // Sub-tasks section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.sub_tasks),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = viewModel::onAddSubTask,
                    modifier = Modifier.semantics { contentDescription = "Add sub-task" }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.add))
                }
            }

            state.subTasks.forEachIndexed { index, draft ->
                SubTaskRow(
                    draft = draft,
                    isEditing = state.editingSubTaskIndex == index,
                    onEdit = { viewModel.onEditSubTask(index) },
                    onDone = viewModel::onSubTaskEditDone,
                    onTitleChange = { viewModel.onSubTaskTitleChange(index, it) },
                    onReminderClick = { subTaskReminderPickerIndex = index },
                    onReminderClear = { viewModel.onSubTaskReminderChange(index, null) },
                    onComplete = { viewModel.onCompleteSubTask(index) },
                    onDelete = { viewModel.onDeleteSubTask(index) }
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // Pickers
    if (showDueDatePicker) {
        DateTimePickerDialog(
            initialMs = state.dueDateTimeMillis,
            onConfirm = { viewModel.onDueDateChange(it); showDueDatePicker = false },
            onDismiss = { showDueDatePicker = false }
        )
    }

    if (showReminderPicker) {
        ReminderPicker(
            initialMs = state.reminderDateTimeMillis,
            onConfirm = { viewModel.onReminderChange(it); showReminderPicker = false },
            onDismiss = { showReminderPicker = false }
        )
    }

    if (showRecurrencePicker) {
        RecurrencePicker(
            current = state.recurrence,
            intervalDays = state.recurrenceIntervalDays,
            onConfirm = { rec, days ->
                viewModel.onRecurrenceChange(rec)
                viewModel.onRecurrenceIntervalChange(days)
                showRecurrencePicker = false
            },
            onDismiss = { showRecurrencePicker = false }
        )
    }

    if (subTaskReminderPickerIndex >= 0) {
        val idx = subTaskReminderPickerIndex
        ReminderPicker(
            initialMs = state.subTasks.getOrNull(idx)?.reminderDateTimeMillis,
            onConfirm = {
                viewModel.onSubTaskReminderChange(idx, it)
                subTaskReminderPickerIndex = -1
            },
            onDismiss = { subTaskReminderPickerIndex = -1 }
        )
    }

    if (showSnoozePicker) {
        SnoozeBottomSheet(
            onSnoozeSelected = { _ -> showSnoozePicker = false },
            onDismiss = { showSnoozePicker = false }
        )
    }
}

@Composable
private fun SubTaskRow(
    draft: SubTaskDraft,
    isEditing: Boolean,
    onEdit: () -> Unit,
    onDone: () -> Unit,
    onTitleChange: (String) -> Unit,
    onReminderClick: () -> Unit,
    onReminderClear: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = draft.isCompleted,
                    onCheckedChange = { onComplete() },
                    modifier = Modifier.semantics { contentDescription = "Complete sub-task" }
                )
                if (isEditing) {
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = onTitleChange,
                        modifier = Modifier.weight(1f)
                            .semantics { contentDescription = "Sub-task title" },
                        placeholder = { Text(stringResource(R.string.sub_task_title_hint)) },
                        singleLine = true
                    )
                } else {
                    Text(
                        text = draft.title.ifBlank { stringResource(R.string.sub_task_title_hint) },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (draft.title.isBlank()) MaterialTheme.colorScheme.outline
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = if (isEditing) onDone else onEdit,
                    modifier = Modifier.semantics { contentDescription = if (isEditing) "Done editing" else "Edit sub-task" }) {
                    Icon(
                        if (isEditing) Icons.Filled.Done else Icons.Filled.Edit,
                        contentDescription = null
                    )
                }
                IconButton(onClick = onDelete,
                    modifier = Modifier.semantics { contentDescription = "Delete sub-task" }) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                }
            }
            // Reminder row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 48.dp)
            ) {
                Icon(
                    Icons.Filled.Alarm,
                    contentDescription = null,
                    tint = if (draft.reminderDateTimeMillis != null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                TextButton(
                    onClick = onReminderClick,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.semantics { contentDescription = "Set reminder for sub-task" }
                ) {
                    Text(
                        text = if (draft.reminderDateTimeMillis != null)
                            formatDateTime(draft.reminderDateTimeMillis)
                        else stringResource(R.string.set_reminder),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (draft.reminderDateTimeMillis != null) {
                    IconButton(onClick = onReminderClear, modifier = Modifier.size(20.dp)) {
                        Icon(
                            Icons.Filled.Clear, contentDescription = "Clear reminder",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClear: (() -> Unit)?,
    onClick: () -> Unit,
    contentDesc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = contentDesc }
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, maxLines = 1)
        }
        if (onClear != null) {
            IconButton(onClick = onClear) {
                Icon(Icons.Filled.Clear, contentDescription = "Clear $contentDesc")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateTimePickerDialog(
    initialMs: Long?,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val dateState = rememberDatePickerState(initialSelectedDateMillis = initialMs)
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedDateMs by remember { mutableStateOf(initialMs) }

    if (!showTimePicker) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMs = dateState.selectedDateMillis
                    showTimePicker = true
                }) { Text("Next") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        ) { DatePicker(state = dateState) }
    } else {
        val timeState = rememberTimePickerState()
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Select time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    val base = selectedDateMs ?: System.currentTimeMillis()
                    val ms = base + timeState.hour * 3_600_000L + timeState.minute * 60_000L
                    onConfirm(ms)
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        )
    }
}

private fun formatDateTime(ms: Long?): String {
    if (ms == null) return ""
    return SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault()).format(Date(ms))
}

@Composable
private fun recurrenceLabel(r: Recurrence, intervalDays: Int): String = when (r) {
    Recurrence.NONE -> stringResource(R.string.recurrence_none)
    Recurrence.DAILY -> stringResource(R.string.recurrence_daily)
    Recurrence.WEEKLY -> stringResource(R.string.recurrence_weekly)
    Recurrence.MONTHLY -> stringResource(R.string.recurrence_monthly)
    Recurrence.CUSTOM -> stringResource(R.string.recurrence_custom_days, intervalDays)
}
