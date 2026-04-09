package com.ittay.selfreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ittay.selfreminder.di.ReceiverEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Handles Dismiss action from a notification — moves task to the Recycle Bin. */
class DismissReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        val subTaskId = intent.getLongExtra(NotificationHelper.EXTRA_SUBTASK_ID, -1L)
        val isSubTask = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_SUBTASK, false)
        val notifId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, -1)
        if (taskId == -1L) return

        val repository = EntryPointAccessors.fromApplication(
            context.applicationContext, ReceiverEntryPoint::class.java
        ).taskRepository()

        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                // Subask dismissed → dismiss the whole parent task (same as task dismiss)
                repository.softDeleteTask(taskId, "dismissed")
                if (notifId != -1) NotificationHelper.cancelNotification(context, notifId)
            } finally {
                pending.finish()
            }
        }
    }
}
