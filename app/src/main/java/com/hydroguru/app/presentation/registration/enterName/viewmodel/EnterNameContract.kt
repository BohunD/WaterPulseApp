package com.hydroguru.app.presentation.registration.enterName.viewmodel

import javax.annotation.concurrent.Immutable

interface EnterNameContract {

    @Immutable
    data class State(
        val currentName: String = "",
        val userType: String = "",
        val buttonEnabled: Boolean = false
    )

    sealed interface Event{
        data class SetUserType(val userType: String): Event
        data class SetName(val name: String): Event
        data object SaveName: Event
        data object OnSetupLaterClick: Event
    }

    sealed interface Effect{

    }
}