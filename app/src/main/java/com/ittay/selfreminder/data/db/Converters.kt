package com.ittay.selfreminder.data.db

import androidx.room.TypeConverter
import com.ittay.selfreminder.data.model.Recurrence

class Converters {
    @TypeConverter
    fun fromRecurrence(value: Recurrence): String = value.name

    @TypeConverter
    fun toRecurrence(value: String): Recurrence =
        runCatching { Recurrence.valueOf(value) }.getOrDefault(Recurrence.NONE)
}
