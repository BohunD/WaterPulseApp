package com.waterpulse.app.presentation.onboarding

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val ONBOARDING_ROUTE = "onboarding"

fun NavController.navigateToOnboarding() = navigate(ONBOARDING_ROUTE)

fun NavGraphBuilder.onboardingScreen(
    mainActivityViewModel: MainActivityViewModel,
    onGetPro: () -> Unit,
    onSkip: () -> Unit,
    onNavigationBarScreen: () -> Unit,
    onEnterNameScreen: () -> Unit, onEnterAgeScreen: () -> Unit,
    onEnterWeightScreen: () -> Unit, onEnterDailyGoalScreen: () -> Unit,
) {
    composable(
        route = ONBOARDING_ROUTE,
    ) {
        OnboardingScreen(
            mainActivityViewModel,
            onGetPro,
            onSkip,
            onNavigationBarScreen,
            onEnterNameScreen,
            onEnterAgeScreen,
            onEnterWeightScreen,
            onEnterDailyGoalScreen
        )
    }
}