package com.waterpulse.app.presentation.onboarding.viewmodel

import javax.annotation.concurrent.Immutable

interface OnBoardingContract {

    @Immutable
    data class State(
        val isGuestOrLoggedIn: Boolean? = null,
        val isLoading: Boolean = true,
    )

    sealed interface Event {
        data object CheckIfUserIsGuestOrLoggedIn : Event
        data object HideLoader : Event

    }

    sealed interface Effect{
        data object OpenHomeScreen: Effect
        data object OpenEnterNameScreen: Effect
        data object OpenEnterAgeScreen: Effect
        data object OpenEnterWeightScreen: Effect
        data object OpenEnterDailyGoalScreen: Effect
    }
}