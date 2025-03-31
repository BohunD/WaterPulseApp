package com.waterpulse.app.presentation.login.viewmodel

import com.google.firebase.auth.AuthCredential
import com.waterpulse.app.domain.models.LoginSource
import javax.annotation.concurrent.Immutable

interface LoginContract {
    @Immutable
    data class State(
        val loggedIn: Boolean?=null,
        val isLoading: Boolean = false,
        val loginSource: LoginSource?=null
    )

    sealed interface Event{
        data class LogInWithCredential(val credential: AuthCredential): Event
        data object CompleteAsGuest: Event
        data class SetIsLoading(val isLoading: Boolean): Event
        data class SetLoginSource(val source: LoginSource): Event

    }

    sealed interface Effect{
        data class ShowToast(val message: String) : Effect
        data object OpenNextScreen : Effect
        data object OpenHomeScreen : Effect
    }
}