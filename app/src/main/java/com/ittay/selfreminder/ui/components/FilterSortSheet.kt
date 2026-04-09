package com.ittay.selfreminder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ittay.selfreminder.R
import com.ittay.selfreminder.ui.tasklist.FilterState
import com.ittay.selfreminder.ui.tasklist.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSortSheet(
    currentSort: SortOrder,
    currentFilter: FilterState,
    onSortChange: (SortOrder) -> Unit,
    onFilterChange: (FilterState) -> Unit,
    onDismiss: () -> Unit
) {
    var sort by remember { mutableStateOf(currentSort) }
    var filterReminder by remember { mutableStateOf(currentFilter.hasReminder) }
    var filterSubTasks by remember { mutableStateOf(currentFilter.hasSubTasks) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.sort_by), style = MaterialTheme.typography.titleMedium)

            listOf(
                SortOrder.CREATED_DATE_DESC to stringResource(R.string.sort_created_date),
                SortOrder.DUE_DATE to stringResource(R.string.sort_due_date),
                SortOrder.TITLE to stringResource(R.string.sort_title)
            ).forEach { (order, label) ->
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(selected = sort == order, onClick = { sort = order })
                    Text(label, modifier = Modifier.weight(1f))
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(stringResource(R.string.filter_by), style = MaterialTheme.typography.titleMedium)

            // Has reminder toggle
            FilterToggle(
                label = stringResource(R.string.filter_has_reminder),
                state = filterReminder,
                onChange = { filterReminder = it }
            )

            // Has sub-tasks toggle
            FilterToggle(
                label = stringResource(R.string.filter_has_subtasks),
                state = filterSubTasks,
                onChange = { filterSubTasks = it }
            )

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        sort = SortOrder.CREATED_DATE_DESC
                        filterReminder = null
                        filterSubTasks = null
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.reset)) }

                Button(
                    onClick = {
                        onSortChange(sort)
                        onFilterChange(FilterState(filterReminder, filterSubTasks))
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.apply)) }
            }
        }
    }
}

@Composable
private fun FilterToggle(
    label: String,
    state: Boolean?,
    onChange: (Boolean?) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null to "All", true to "Yes", false to "No").forEach { (v, lbl) ->
                FilterChip(
                    selected = state == v,
                    onClick = { onChange(v) },
                    label = { Text(lbl) }
                )
            }
        }
    }
}
