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

/** Re-schedules all active alarms after device reboot. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val repository = EntryPointAccessors.fromApplication(
            context.applicationContext, ReceiverEntryPoint::class.java
        ).taskRepository()

        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                repository.rescheduleAllAlarms()
            } finally {
                pending.finish()
            }
        }
    }
}
