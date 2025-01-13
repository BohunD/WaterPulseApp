package com.waterpulse.app.presentation.aboutApp

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable


const val ABOUT_APP_ROUTE = "about_app_screen"

fun NavController.navigateToAboutAppScreen() = navigate(ABOUT_APP_ROUTE)

fun NavGraphBuilder.aboutAppScreen(
    onBackPressed: ()->Unit
) {
    composable(
        route = ABOUT_APP_ROUTE,
    ) {
        AboutAppScreen { onBackPressed() }
    }
}