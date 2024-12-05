package com.waterpulse.app.presentation.registration.enterName.viewmodel

import javax.annotation.concurrent.Immutable

interface EnterNameContract {

    @Immutable
    data class State(
        val currentName: String = "",
        val buttonEnabled: Boolean = false
    )

    sealed interface Event{
        data class SetName(val name: String): Event
        data object SaveName: Event

    }

    sealed interface Effect{

    }
}