package com.hydroguru.app.presentation.profileScreen

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel

const val PROFILE_SCREEN_ROUTE = "profile_screen"

fun NavController.navigateToProfileScreen() = navigate(PROFILE_SCREEN_ROUTE)

fun NavGraphBuilder.profileScreen(
    mainActivityViewModel: MainActivityViewModel,
    onSetupDailyGoal: () -> Unit,
    onProfileSettingsScreen: () -> Unit,
    onLogOut: () -> Unit,
    onRegistration: () -> Unit,
    onGetPro: () -> Unit,
    onAboutApp: () -> Unit,
    onHomeScreen: ()->Unit,
    onUnits: ()->Unit,
    onWidgetSettings: ()->Unit,
    goBack: () -> Unit
) {
    composable(
        route = PROFILE_SCREEN_ROUTE,
    ) {
        BackHandler {
            onHomeScreen()
        }
        ProfileScreen(
            mainViewModel = mainActivityViewModel,
            onSetupDailyGoal = onSetupDailyGoal,
            onProfileSettingsScreen = onProfileSettingsScreen,
            onLogout = onLogOut,
            onRegistration = onRegistration,
            onGetPro = onGetPro,
            onAboutApp = onAboutApp,
            onUnits = onUnits,
            onWidgetSettings = onWidgetSettings,
            goBack = goBack
        )
    }
}