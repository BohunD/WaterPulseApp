package com.waterpulse.app.presentation.registration.enterWeight.viewmodel

import javax.annotation.concurrent.Immutable

interface EnterWeightContract {
    @Immutable
    data class State(
        val currentWeight: String = "60",
        val buttonEnabled: Boolean = true
    )

    sealed interface Event{
        data class SetWeight(val age: String): Event
        data object SaveWeight: Event
        data object IncrementWeight: Event
        data object DecrementWeight: Event

    }

    sealed interface Effect{

    }
}