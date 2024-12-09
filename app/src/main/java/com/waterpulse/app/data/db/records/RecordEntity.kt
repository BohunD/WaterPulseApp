package com.waterpulse.app.data.db.records

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "record")
data class RecordEntity (
    @PrimaryKey(autoGenerate = false)
    val id: Int = 1,
    val dateTime: String,

)