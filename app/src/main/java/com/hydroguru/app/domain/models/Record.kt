package com.hydroguru.app.domain.models

import com.hydroguru.app.data.db.records.RecordEntity

data class Record(
    val id: Int = 0,
    val clientRecordId: String = "",
    val healthConnectRecordId: String = "",
    val volume: Int = 0,
    val dateTime: String = ""
)

fun RecordEntity.toModel(): Record {
    return Record(
        id = id,
        clientRecordId = clientRecordId,
        healthConnectRecordId = healthConnectRecordId,
        volume = volume,
        dateTime = dateTime
    )
}

fun Record.toEntity(): RecordEntity {
    return RecordEntity(
        id = id,
        clientRecordId = clientRecordId,
        healthConnectRecordId = healthConnectRecordId,
        volume = volume,
        dateTime = dateTime
    )
}
