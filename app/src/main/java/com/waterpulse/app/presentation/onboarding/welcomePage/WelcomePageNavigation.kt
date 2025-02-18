package com.waterpulse.app.presentation.onboarding.welcomePage

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val WELCOME_PAGE_ROUTE = "welcome_page"

fun NavController.navigateToWelcomePage() = navigate(com.waterpulse.app.presentation.onboarding_2.welcomePage.WELCOME_PAGE_ROUTE)

fun NavGraphBuilder.welcomePage(
    onStart:()->Unit
) {
    composable(
        route = WELCOME_PAGE_ROUTE,
    ) {
        WelcomePageScreen {
            onStart()
        }
    }
}