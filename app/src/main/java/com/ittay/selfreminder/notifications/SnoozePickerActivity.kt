package com.ittay.selfreminder.notifications

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ittay.selfreminder.data.repository.TaskRepository
import com.ittay.selfreminder.ui.components.SnoozeBottomSheet
import com.ittay.selfreminder.ui.theme.SelfReminderTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Transparent activity shown when the user taps "Snooze" on a reminder notification.
 * Immediately renders the snooze-duration picker bottom sheet and finishes on selection.
 */
@AndroidEntryPoint
class SnoozePickerActivity : ComponentActivity() {

    @Inject lateinit var repository: TaskRepository
    @Inject lateinit var alarmScheduler: AlarmScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        val subTaskId = intent.getLongExtra(NotificationHelper.EXTRA_SUBTASK_ID, -1L)
        val isSubTask = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_SUBTASK, false)
        val notifId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, -1)

        setContent {
            SelfReminderTheme {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    SnoozeBottomSheet(
                        onSnoozeSelected = { triggerMs ->
                            CoroutineScope(Dispatchers.IO).launch {
                                alarmScheduler.scheduleAt(triggerMs, taskId, subTaskId, isSubTask)
                            }
                            if (notifId != -1) {
                                NotificationHelper.cancelNotification(this@SnoozePickerActivity, notifId)
                            }
                            finish()
                        },
                        onDismiss = { finish() }
                    )
                }
            }
        }
    }
}
