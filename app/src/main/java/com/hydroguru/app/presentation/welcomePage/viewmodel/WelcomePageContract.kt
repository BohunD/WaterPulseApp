package com.hydroguru.app.presentation.welcomePage.viewmodel

import androidx.compose.runtime.Immutable
import com.google.firebase.auth.AuthCredential
import com.hydroguru.app.domain.models.LoginSource

interface WelcomePageContract {

    @Immutable
    data class State(
        val isLoading: Boolean = false,
        val loginSource: LoginSource?=null
    )

    sealed interface Event{
        data class LogInWithCredential(val credential: AuthCredential): Event
        data class SetLoginSource(val source: LoginSource): Event
        data class SetIsLoading(val isLoading: Boolean): Event
    }

    sealed interface Effect{
        data class ShowToast(val message: String) : Effect
        data object OpenHomeScreen : Effect
        data object OpenSelectOnboardingTypeScreen : Effect
    }
}