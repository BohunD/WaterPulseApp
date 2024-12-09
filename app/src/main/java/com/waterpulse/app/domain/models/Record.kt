package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.records.RecordEntity

data class Record(
    val id: Int,
    val dateTime: String
)

fun RecordEntity.toModel(): Record {
    return Record(
        id = id,
        dateTime = dateTime
    )
}

fun Record.toEntity(): RecordEntity {
    return RecordEntity(
        id = id,
        dateTime = dateTime
    )
}
