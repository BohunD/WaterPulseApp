package com.hydroguru.app.domain.models

import com.hydroguru.app.R

data class DataRecord(
    val metricValue: String,
    val healthConnectDataType: HealthConnectDataType,
    val toDatetime: String,
    val fromDatetime: String,
    val intensity: Double? = null,
)

enum class HealthConnectDataType(val displayNameId: Int) {
    STEPS(R.string.health_connect_data_type_steps),
    MINS(R.string.health_connect_data_type_mins),
    DISTANCE(R.string.health_connect_data_type_distance),
    SLEEP(R.string.health_connect_data_type_sleep),
    WEIGHT(R.string.health_connect_data_type_weight),
    HYDRATION(R.string.health_connect_data_type_hydration),
    ACTIVE_CALORIES(R.string.health_connect_data_type_active_calories),
    TEMPERATURE(R.string.health_connect_data_type_temperature)
}
