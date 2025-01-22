package com.waterpulse.app.presentation.homeScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val HOME_SCREEN_ROUTE = "home_screen"

fun NavController.navigateToHomeScreen() = navigate(HOME_SCREEN_ROUTE)

fun NavGraphBuilder.homeScreen(
    mainActivityViewModel: MainActivityViewModel
) {
    composable(
        route = HOME_SCREEN_ROUTE,
    ) {
        HomeScreen(mainActivityViewModel)
    }
}