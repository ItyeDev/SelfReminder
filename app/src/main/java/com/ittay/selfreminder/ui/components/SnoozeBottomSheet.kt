package com.ittay.selfreminder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ittay.selfreminder.R
import java.util.Calendar

private data class SnoozeDuration(val labelRes: Int, val millisOffset: Long?)

private val SNOOZE_OPTIONS = listOf(
    SnoozeDuration(R.string.snooze_5min, 5 * 60 * 1000L),
    SnoozeDuration(R.string.snooze_10min, 10 * 60 * 1000L),
    SnoozeDuration(R.string.snooze_15min, 15 * 60 * 1000L),
    SnoozeDuration(R.string.snooze_30min, 30 * 60 * 1000L),
    SnoozeDuration(R.string.snooze_1hour, 60 * 60 * 1000L),
    SnoozeDuration(R.string.snooze_2hours, 2 * 60 * 60 * 1000L),
    SnoozeDuration(R.string.snooze_tomorrow, null),   // calculated at runtime
    SnoozeDuration(R.string.snooze_custom, -1L)       // sentinel = show picker
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnoozeBottomSheet(
    onSnoozeSelected: (triggerMs: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var showCustomPicker by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.snooze_for),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )

            SNOOZE_OPTIONS.forEach { option ->
                val optionLabel = stringResource(option.labelRes)
                Surface(
                    onClick = {
                        when {
                            option.millisOffset == -1L -> showCustomPicker = true
                            option.millisOffset == null -> {
                                // Tomorrow same time
                                val cal = Calendar.getInstance()
                                cal.add(Calendar.DAY_OF_YEAR, 1)
                                onSnoozeSelected(cal.timeInMillis)
                                onDismiss()
                            }
                            else -> {
                                onSnoozeSelected(System.currentTimeMillis() + option.millisOffset)
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Snooze $optionLabel" }
                ) {
                    ListItem(
                        headlineContent = { Text(optionLabel) },
                        leadingContent = { Icon(Icons.Filled.Alarm, contentDescription = null) }
                    )
                }
            }
        }
    }

    if (showCustomPicker) {
        CustomSnoozePicker(
            onConfirm = { ms ->
                onSnoozeSelected(ms)
                showCustomPicker = false
                onDismiss()
            },
            onDismiss = { showCustomPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomSnoozePicker(
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }
    val dateState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    var selectedDateMs by remember { mutableStateOf<Long?>(null) }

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
            text = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    TimePicker(state = timeState)
                }
            },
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
