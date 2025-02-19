package com.waterpulse.app.presentation.splashScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val SPLASH_SCREEN_ROUTE = "splash_screen"

fun NavController.navigateToSplashScreen() = navigate(SPLASH_SCREEN_ROUTE)

fun NavGraphBuilder.splashScreen(
    mainActivityViewModel: MainActivityViewModel,
    onOnboarding: () -> Unit,
    onWelcomePageScreen: ()->Unit,
    onNavigationBarScreen: () -> Unit,
    onSelectMetricsScreen:()->Unit,
    onEnterNameScreen: () -> Unit,
    onEnterAgeScreen: () -> Unit,
    onEnterWeightScreen: () -> Unit,
    onSetupDailyGoalScreen: () -> Unit,
) {
    composable(
        route = SPLASH_SCREEN_ROUTE,
    ) {

        SplashScreen(
            mainActivityViewModel,
            onOnboarding,
            onWelcomePageScreen,
            onNavigationBarScreen,
            onSelectMetricsScreen,
            onEnterNameScreen,
            onEnterAgeScreen,
            onEnterWeightScreen,
            onSetupDailyGoalScreen,

        )
    }
}