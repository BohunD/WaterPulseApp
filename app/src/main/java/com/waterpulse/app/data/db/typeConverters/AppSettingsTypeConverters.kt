package com.waterpulse.app.data.db.typeConverters

import androidx.room.TypeConverter

class AppSettingsTypeConverters {

    @TypeConverter
    fun fromLongList(list: List<Long>): String {
        return list.joinToString(separator = ",")
    }

    @TypeConverter
    fun toLongList(value: String): List<Long> {
        return if (value.isEmpty()) {
            emptyList()
        } else {
            value.split(",").map { it.toLong() }
        }
    }


}
