package com.ittay.selfreminder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ittay.selfreminder.R
import com.ittay.selfreminder.data.model.Recurrence

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurrencePicker(
    current: Recurrence,
    intervalDays: Int,
    onConfirm: (Recurrence, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(current) }
    var customDays by remember { mutableStateOf(intervalDays.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.recurrence_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    Recurrence.NONE to stringResource(R.string.recurrence_none),
                    Recurrence.DAILY to stringResource(R.string.recurrence_daily),
                    Recurrence.WEEKLY to stringResource(R.string.recurrence_weekly),
                    Recurrence.MONTHLY to stringResource(R.string.recurrence_monthly),
                    Recurrence.CUSTOM to stringResource(R.string.recurrence_custom)
                ).forEach { (rec, label) ->
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = selected == rec,
                            onClick = { selected = rec }
                        )
                        Text(label, modifier = Modifier.weight(1f))
                    }
                }

                if (selected == Recurrence.CUSTOM) {
                    OutlinedTextField(
                        value = customDays,
                        onValueChange = { customDays = it.filter { c -> c.isDigit() } },
                        label = { Text(stringResource(R.string.recurrence_interval_days)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val days = customDays.toIntOrNull()?.coerceAtLeast(1) ?: 1
                onConfirm(selected, days)
            }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
