package com.example.carepal.data.database

import androidx.room.TypeConverter

class TimeListConverter {
    @TypeConverter
    fun fromString(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(",").map { it.trim() }

    @TypeConverter
    fun listToPersistedString(list: List<String>): String = list.joinToString(",")
}
