package com.hydroguru.app.presentation.welcomePage

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val WELCOME_PAGE_ROUTE = "welcome_page"

fun NavController.navigateToWelcomePage() = navigate(WELCOME_PAGE_ROUTE)

fun NavGraphBuilder.welcomePage(
    onHomeScreen: () ->Unit,
    onStart:()->Unit
) {
    composable(
        route = WELCOME_PAGE_ROUTE,
    ) {
        WelcomePageScreen(onStart = onStart, onHomeScreen = onHomeScreen)
    }
}