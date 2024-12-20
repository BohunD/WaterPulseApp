package com.waterpulse.app.presentation.navigationBar

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val NAVIGATION_BAR_ROUTE = "navigation_bar"

fun NavController.navigateToNavigationBar() = navigate(NAVIGATION_BAR_ROUTE)

fun NavGraphBuilder.navigationBarScreen(

) {
    composable(
        route = NAVIGATION_BAR_ROUTE,
    ) {
        NavigationBarScreen()
    }
}