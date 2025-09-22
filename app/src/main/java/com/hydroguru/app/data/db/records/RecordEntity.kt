package com.hydroguru.app.data.db.records

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "record")
data class RecordEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 1,
    val clientRecordId: String = "",
    val healthConnectRecordId: String = "",
    val volume: Int,
    val dateTime: String,

)