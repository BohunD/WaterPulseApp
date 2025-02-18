package com.waterpulse.app.presentation.onboarding_2.welcomePage

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.profileSettings.ProfileSettingsScreen

const val WELCOME_PAGE_ROUTE = "welcome_page"

fun NavController.navigateToWelcomePage() = navigate(WELCOME_PAGE_ROUTE)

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