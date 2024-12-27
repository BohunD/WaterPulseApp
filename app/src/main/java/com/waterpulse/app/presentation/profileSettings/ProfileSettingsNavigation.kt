package com.waterpulse.app.presentation.profileSettings

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val PROFILE_SETTINGS_SCREEN_ROUTE = "profile_settings_screen"

fun NavController.navigateToProfileSettingsScreen() = navigate(PROFILE_SETTINGS_SCREEN_ROUTE)

fun NavGraphBuilder.profileSettingsScreen(
    onBackButton: ()->Unit,
    onLogin:()->Unit
) {
    composable(
        route = PROFILE_SETTINGS_SCREEN_ROUTE,
    ) {
        ProfileSettingsScreen(onBackButton = {onBackButton()},
            onLogin = {onLogin()})
    }
}