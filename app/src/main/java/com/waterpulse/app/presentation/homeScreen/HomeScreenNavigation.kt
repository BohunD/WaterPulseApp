package com.waterpulse.app.presentation.homeScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val HOME_SCREEN_ROUTE = "home_screen"

fun NavController.navigateToHomeScreen() = navigate(HOME_SCREEN_ROUTE)

fun NavGraphBuilder.homeScreen(

) {
    composable(
        route = HOME_SCREEN_ROUTE,
    ) {
        HomeScreen()
    }
}