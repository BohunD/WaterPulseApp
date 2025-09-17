package com.hydroguru.app.presentation.splashScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel

const val SPLASH_SCREEN_ROUTE = "splash_screen"

fun NavController.navigateToSplashScreen() = navigate(SPLASH_SCREEN_ROUTE)

fun NavGraphBuilder.splashScreen(
    mainActivityViewModel: MainActivityViewModel,
    onOnboarding: () -> Unit,
    onWelcomePageScreen: ()->Unit,
    onNavigationBarScreen: () -> Unit,
) {
    composable(
        route = SPLASH_SCREEN_ROUTE,
    ) {
        SplashScreen(
            mainActivityViewModel,
            onOnboarding,
            onWelcomePageScreen,
            onNavigationBarScreen,

        )
    }
}