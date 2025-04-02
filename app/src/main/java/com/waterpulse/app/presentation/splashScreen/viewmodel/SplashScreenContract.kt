package com.waterpulse.app.presentation.splashScreen.viewmodel

import javax.annotation.concurrent.Immutable

interface SplashScreenContract {
    @Immutable
    data class State(
        val isGuestOrLoggedIn: Boolean? = null,
        val isLoading: Boolean = true,
        val notificationsEnabled: Boolean = false,
        val permissionChecked: Boolean = false,
        val showAd: Boolean = false,
        val welcomeAdShowed: Boolean = false,
        val isProUser: Boolean? = null,

    )

    sealed interface Event {
        data object CheckIfUserIsGuestOrLoggedIn : Event
        data object HideLoader : Event
        data object CheckIfUserHasAllData : Event
        data class EnableNotifications(val enabled: Boolean) : Event
        data class SetWelcomeAdShowed(val showed: Boolean) : Event

    }

    sealed interface Effect{
        data object OpenOnboardingScreen: Effect
        data object OpenWelcomePageScreen: Effect
        data object OpenSelectMetricsScreen: Effect
        data object OpenHomeScreen: Effect
        data object OpenEnterNameScreen: Effect
        data object OpenEnterAgeScreen: Effect
        data object OpenEnterWeightScreen: Effect
        data object OpenEnterDailyGoalScreen: Effect
        data object RequestPermission: Effect
    }
}