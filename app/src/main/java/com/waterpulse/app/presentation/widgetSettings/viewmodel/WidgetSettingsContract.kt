package com.waterpulse.app.presentation.widgetSettings.viewmodel

import com.waterpulse.app.domain.models.WaterMeasure
import javax.annotation.concurrent.Immutable


interface WidgetSettingsContract {
    @Immutable
    data class State(
        val isProUser: Boolean = false,
        val currentVolume: Int = 250,
        val waterMeasureName: String = WaterMeasure.LITERS.name
    )

    sealed interface Event {
        data object IncrementVolume: Event
        data object DecrementVolume: Event
        data object ConfirmChanges: Event

    }

    sealed interface Effect{
    }
}