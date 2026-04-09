package com.ittay.selfreminder.ui.tasklist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ittay.selfreminder.R
import com.ittay.selfreminder.data.model.TaskWithSubTasks
import com.ittay.selfreminder.ui.components.FilterSortSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToRecycleBin: () -> Unit,
    viewModel: TaskListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showFilterSheet by remember { mutableStateOf(false) }

    // Show undo snackbar
    LaunchedEffect(uiState.undoTaskId) {
        val id = uiState.undoTaskId ?: return@LaunchedEffect
        val title = uiState.undoTaskTitle.orEmpty()
        val result = snackbarHostState.showSnackbar(
            message = "\"$title\" moved to Recycle Bin",
            actionLabel = "Undo",
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete()
        else viewModel.clearUndo()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier.semantics { contentDescription = "Filter and sort" }
                    ) {
                        Icon(Icons.Filled.FilterList, contentDescription = null)
                    }
                    IconButton(
                        onClick = onNavigateToRecycleBin,
                        modifier = Modifier.semantics { contentDescription = "Recycle Bin" }
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToDetail(-1L) },
                modifier = Modifier.semantics { contentDescription = "Add new task" }
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { contentDescription = "Search tasks" },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true
            )

            if (uiState.tasks.isEmpty()) {
                EmptyState(modifier = Modifier.fillMaxSize())
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.tasks, key = { it.task.id }) { tws ->
                        SwipeToDeleteTaskItem(
                            tws = tws,
                            onTap = { onNavigateToDetail(tws.task.id) },
                            onComplete = { viewModel.onCompleteTask(tws.task.id) },
                            onSwipeDelete = {
                                viewModel.onSwipeDelete(tws.task.id, tws.task.title)
                            }
                        )
                        HorizontalDivider()
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        if (showFilterSheet) {
            FilterSortSheet(
                currentSort = uiState.sortOrder,
                currentFilter = uiState.filter,
                onSortChange = viewModel::onSortOrderChange,
                onFilterChange = viewModel::onFilterChange,
                onDismiss = { showFilterSheet = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteTaskItem(
    tws: TaskWithSubTasks,
    onTap: () -> Unit,
    onComplete: () -> Unit,
    onSwipeDelete: () -> Unit
) {
    var removed by remember { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                removed = true
                true
            } else false
        }
    )

    AnimatedVisibility(
        visible = !removed,
        exit = shrinkVertically() + fadeOut()
    ) {
        SwipeToDismissBox(
            state = dismissState,
            enableDismissFromStartToEnd = false,
            backgroundContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(end = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        ) {
            TaskRow(tws = tws, onTap = onTap, onComplete = onComplete)
        }
    }

    LaunchedEffect(removed) {
        if (removed) onSwipeDelete()
    }
}

@Composable
private fun TaskRow(
    tws: TaskWithSubTasks,
    onTap: () -> Unit,
    onComplete: () -> Unit
) {
    val task = tws.task
    val hasReminder = task.reminderDateTimeMillis != null ||
        tws.subTasks.any { it.reminderDateTimeMillis != null }
    val isRecurring = task.recurrence != com.ittay.selfreminder.data.model.Recurrence.NONE

    Surface(
        onClick = onTap,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onComplete() },
                modifier = Modifier.semantics { contentDescription = "Complete task ${task.title}" }
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildList {
                    if (task.dueDateTimeMillis != null) {
                        add(
                            SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
                                .format(Date(task.dueDateTimeMillis))
                        )
                    }
                    if (tws.subTasks.isNotEmpty()) add("${tws.subTasks.size} sub-tasks")
                }.joinToString(" · ")
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isRecurring) {
                    Icon(
                        Icons.Filled.Repeat,
                        contentDescription = "Recurring reminder",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (hasReminder) {
                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = "Has reminder",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.outlineVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.no_tasks),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.no_tasks_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
