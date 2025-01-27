package com.waterpulse.app.presentation.onboarding.viewmodel

import javax.annotation.concurrent.Immutable

interface OnBoardingContract {

    @Immutable
    data class State(
        val isGuestOrLoggedIn: Boolean? = null,
        val isLoading: Boolean = true,
        val notificationsEnabled: Boolean = false,
        val permissionChecked: Boolean = false,
        val welcomeAdShowed: Boolean = false,
        val isProUser: Boolean = false
    )

    sealed interface Event {
        data object CheckIfUserIsGuestOrLoggedIn : Event
        data object HideLoader : Event
        data object CheckIfUserHasAllData : Event
        data class EnableNotifications(val enabled: Boolean) : Event
        data class SetWelcomeAdShowed(val showed: Boolean) : Event

    }

    sealed interface Effect{
        data object OpenHomeScreen: Effect
        data object OpenEnterNameScreen: Effect
        data object OpenEnterAgeScreen: Effect
        data object OpenEnterWeightScreen: Effect
        data object OpenEnterDailyGoalScreen: Effect
        data object RequestPermission: Effect
    }
}