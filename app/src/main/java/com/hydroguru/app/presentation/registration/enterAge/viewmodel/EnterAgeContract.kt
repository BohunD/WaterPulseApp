package com.hydroguru.app.presentation.registration.enterAge.viewmodel

import javax.annotation.concurrent.Immutable

interface EnterAgeContract {
    @Immutable
    data class State(
        val currentAge: String = "20",
        val buttonEnabled: Boolean = true,
        val bodyText: String = "This helps us calculate your optimal hydration goal"
    )

    sealed interface Event{
        data class SetAge(val age: String): Event
        data object SaveAge: Event
        data object IncrementAge: Event
        data object DecrementAge: Event
        data object OnDontWantToAnswerClick: Event

    }

    sealed interface Effect{

    }
}