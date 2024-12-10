package com.waterpulse.app.presentation.login.viewmodel

import androidx.credentials.Credential
import javax.annotation.concurrent.Immutable

interface LoginContract {
    @Immutable
    data class State(
        val loggedIn: Boolean?=null,
        val isLoading: Boolean = false,
    )

    sealed interface Event{
        data class LogInWithGoogle(val credential: Credential): Event
        data object CompleteAsGuest: Event

    }

    sealed interface Effect{
        data class ShowToast(val message: String) : Effect
        data object OpenNextScreen : Effect
    }
}