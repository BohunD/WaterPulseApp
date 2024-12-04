package com.waterpulse.app.presentation.registration.enterName

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.onboarding.OnboardingScreen

const val ENTER_NAME_ROUTE = "enter_name"

fun NavController.navigateToEnterName() = navigate(ENTER_NAME_ROUTE)

fun NavGraphBuilder.enterNameScreenScreen(
    onNext: ()->Unit
) {
    composable(
        route = ENTER_NAME_ROUTE,
    ) {
        EnterNameScreen(onNext)
    }
}