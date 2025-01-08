package com.waterpulse.app.presentation.onboarding

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val ONBOARDING_ROUTE = "onboarding"

fun NavController.navigateToOnboarding() = navigate(ONBOARDING_ROUTE)

fun NavGraphBuilder.onboardingScreen(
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