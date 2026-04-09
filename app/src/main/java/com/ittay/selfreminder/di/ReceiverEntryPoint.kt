package com.ittay.selfreminder.di

import com.ittay.selfreminder.data.repository.TaskRepository
import com.ittay.selfreminder.notifications.AlarmScheduler
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Entry point used by BroadcastReceivers to obtain Hilt-managed dependencies
 * via [dagger.hilt.android.EntryPointAccessors.fromApplication].
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReceiverEntryPoint {
    fun taskRepository(): TaskRepository
    fun alarmScheduler(): AlarmScheduler
}
