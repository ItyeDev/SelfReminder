package com.ittay.selfreminder.ui.recyclebin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ittay.selfreminder.R
import com.ittay.selfreminder.data.model.TaskWithSubTasks
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecycleBinScreen(
    onNavigateBack: () -> Unit,
    viewModel: RecycleBinViewModel = hiltViewModel()
) {
    val state by viewModel.combinedState.collectAsStateWithLifecycle()
    var deleteConfirmId by remember { mutableStateOf<Long?>(null) }

    if (state.confirmEmptyBin) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissEmptyBin,
            title = { Text(stringResource(R.string.empty_bin_title)) },
            text = { Text(stringResource(R.string.empty_bin_body)) },
            confirmButton = {
                TextButton(
                    onClick = viewModel::onConfirmEmptyBin,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.delete_all)) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissEmptyBin) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (deleteConfirmId != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmId = null },
            title = { Text(stringResource(R.string.delete_permanently_title)) },
            text = { Text(stringResource(R.string.delete_permanently_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onPermanentDelete(deleteConfirmId!!)
                        deleteConfirmId = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmId = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.recycle_bin)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.items.isNotEmpty()) {
                        TextButton(
                            onClick = viewModel::onRequestEmptyBin,
                            modifier = Modifier.semantics { contentDescription = "Empty Recycle Bin" }
                        ) {
                            Text(stringResource(R.string.empty_bin))
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outlineVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.recycle_bin_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(state.items, key = { it.task.id }) { tws ->
                    BinTaskRow(
                        tws = tws,
                        onRestore = { viewModel.onRestore(tws.task.id) },
                        onDeletePermanently = { deleteConfirmId = tws.task.id }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun BinTaskRow(
    tws: TaskWithSubTasks,
    onRestore: () -> Unit,
    onDeletePermanently: () -> Unit
) {
    val task = tws.task
    val dateStr = task.deletedAtMillis?.let {
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(it))
    } ?: ""
    val reasonStr = when (task.deletedReason) {
        "completed" -> "Completed"
        "dismissed" -> "Dismissed"
        "swiped" -> "Deleted"
        else -> ""
    }

    ListItem(
        headlineContent = {
            Text(task.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Text(
                buildString {
                    if (reasonStr.isNotEmpty()) append(reasonStr)
                    if (dateStr.isNotEmpty()) {
                        if (isNotEmpty()) append(" · ")
                        append(dateStr)
                    }
                    if (tws.subTasks.isNotEmpty()) append(" · ${tws.subTasks.size} sub-tasks")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingContent = {
            Row {
                IconButton(
                    onClick = onRestore,
                    modifier = Modifier.semantics { contentDescription = "Restore ${task.title}" }
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null)
                }
                IconButton(
                    onClick = onDeletePermanently,
                    modifier = Modifier.semantics { contentDescription = "Delete permanently ${task.title}" }
                ) {
                    Icon(
                        Icons.Filled.DeleteForever,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    )
}
