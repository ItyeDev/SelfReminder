package com.ittay.selfreminder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderPicker(
    initialMs: Long?,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }
    val dateState = rememberDatePickerState(
        initialSelectedDateMillis = initialMs ?: System.currentTimeMillis()
    )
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
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        ) {
            DatePicker(state = dateState)
        }
    } else {
        val timeState = rememberTimePickerState(
            initialHour = if (initialMs != null) {
                java.util.Calendar.getInstance().apply { timeInMillis = initialMs }.get(java.util.Calendar.HOUR_OF_DAY)
            } else 9,
            initialMinute = if (initialMs != null) {
                java.util.Calendar.getInstance().apply { timeInMillis = initialMs }.get(java.util.Calendar.MINUTE)
            } else 0
        )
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
                    // Zero out time component of date, then add hours+minutes
                    val cal = java.util.Calendar.getInstance().apply {
                        timeInMillis = base
                        set(java.util.Calendar.HOUR_OF_DAY, timeState.hour)
                        set(java.util.Calendar.MINUTE, timeState.minute)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }
                    onConfirm(cal.timeInMillis)
                }) { Text("Set") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        )
    }
}
