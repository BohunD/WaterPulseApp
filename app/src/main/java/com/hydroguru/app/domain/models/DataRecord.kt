package com.hydroguru.app.domain.models

data class DataRecord(
    val metricValue: String,
    val dataType :  DataType,
    val toDatetime: String,
    val fromDatetime: String,
    val intensity: Double? = null
)

enum class DataType{
    STEPS,MINS,DISTANCE,SLEEP,WEIGHT, HYDRATION, ACTIVE_CALORIES
}
