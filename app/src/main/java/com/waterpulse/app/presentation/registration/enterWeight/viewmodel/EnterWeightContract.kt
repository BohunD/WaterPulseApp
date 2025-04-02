package com.waterpulse.app.presentation.registration.enterWeight.viewmodel

import com.waterpulse.app.domain.models.WeightMeasure
import javax.annotation.concurrent.Immutable

interface EnterWeightContract {
    @Immutable
    data class State(
        val currentWeight: String = "60",
        val buttonEnabled: Boolean = true,
        var showDialog: Boolean = false,
        val weightUnit: String = "kg",
        val weightMeasureName : String = WeightMeasure.KILOGRAMS.name,
        val weightMinValue: Int = 30,
        val weightMaxValue: Int = 255,
        val showAd: Boolean = false,
    )

    sealed interface Event{
        data class SetWeight(val age: String): Event
        data class ChangeDialogVisibility(val visible: Boolean): Event
        data object SaveWeight: Event
        data object IncrementWeight: Event
        data object DecrementWeight: Event

    }

    sealed interface Effect{

    }
}