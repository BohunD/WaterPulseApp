package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.records.RecordEntity

data class Record(
    val id: Int = 0,
    val volume: Int = 0,
    val dateTime: String = ""
)

fun RecordEntity.toModel(): Record {
    return Record(
        id = id,
        volume = volume,
        dateTime = dateTime
    )
}

fun Record.toEntity(): RecordEntity {
    return RecordEntity(
        id = id,
        volume = volume,
        dateTime = dateTime
    )
}
