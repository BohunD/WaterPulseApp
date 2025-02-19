package com.waterpulse.app.presentation.selectMetrics.viewmodel

import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.models.WeightMeasure
import javax.annotation.concurrent.Immutable

interface SelectMetricsContract {
    @Immutable
    data class State(
        val selectedWaterMeasure: WaterMeasure = WaterMeasure.LITERS,
        val selectedWeightMeasure: WeightMeasure = WeightMeasure.KILOGRAMS,
        val selectedTimeFormat: TimeFormat = TimeFormat.TWENTY_FOUR
    )

    sealed interface Event{
        data class SelectWaterMeasure(val measure: WaterMeasure): Event
        data class SelectWeightMeasure(val measure: WeightMeasure): Event
        data class SelectTimeFormat(val timeFormat: TimeFormat): Event
        data object SaveData: Event
    }

    sealed interface Effect{
        data object OpenNextScreen: Effect
    }
}