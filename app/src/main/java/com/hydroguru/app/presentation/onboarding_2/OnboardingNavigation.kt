package com.hydroguru.app.presentation.onboarding_2

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val ONBOARDING2_ROUTE = "onboarding"

fun NavController.navigateToSelectOnboardingType() {
    navigate(ONBOARDING2_ROUTE)
}

fun NavGraphBuilder.onboardingScreen(
    goToEnterWeightScreen: () -> Unit, goToEnterNameScreen: () -> Unit
) {
    composable(
        route = ONBOARDING2_ROUTE,
    ) {
        SelectOnboardingTypeRoute(
            goToEnterNameScreen = goToEnterNameScreen,
            goToEnterWeightScreen = goToEnterWeightScreen
        )
    }
}