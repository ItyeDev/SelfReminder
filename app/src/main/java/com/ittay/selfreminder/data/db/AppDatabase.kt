package com.ittay.selfreminder.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ittay.selfreminder.data.model.SubTask
import com.ittay.selfreminder.data.model.Task

@Database(
    entities = [Task::class, SubTask::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun subTaskDao(): SubTaskDao

    companion object {
        const val DATABASE_NAME = "selfreminder.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Used only from non-Hilt contexts (e.g. BroadcastReceivers via EntryPointAccessors). */
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build().also { INSTANCE = it }
            }
    }
}
