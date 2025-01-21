package com.waterpulse.app.presentation.profileScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val PROFILE_SCREEN_ROUTE = "profile_screen"

fun NavController.navigateToProfileScreen() = navigate(PROFILE_SCREEN_ROUTE)

fun NavGraphBuilder.profileScreen(
    onSetupDailyGoal: () -> Unit,
    onProfileSettingsScreen: () -> Unit,
    onLogOut: () -> Unit,
    onRegistration: () -> Unit,
    onGetPro: () -> Unit,
    onAboutApp: () -> Unit,
) {
    composable(
        route = PROFILE_SCREEN_ROUTE,
    ) {
        ProfileScreen(
            onSetupDailyGoal = onSetupDailyGoal,
            onProfileSettingsScreen = onProfileSettingsScreen,
            onLogout = onLogOut,
            onRegistration = onRegistration,
            onGetPro = onGetPro,
            onAboutApp = onAboutApp
        )
    }
}