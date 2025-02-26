package com.waterpulse.app.presentation.navigationBar

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.homeScreen.HOME_SCREEN_ROUTE
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val NAVIGATION_BAR_ROUTE = "navigation_bar/{start_route}"
const val START_ROUTE = "start_route"

fun NavController.navigateToNavigationBar(startRoute: String = HOME_SCREEN_ROUTE) =
    navigate("navigation_bar/$startRoute")

fun NavGraphBuilder.navigationBarScreen(
    mainActivityViewModel: MainActivityViewModel,
    onSetupDailyGoal: () -> Unit,
    onProfileSettingsScreen: () -> Unit,
    onLogOut: () -> Unit,
    onRegistration: () -> Unit,
    onSounds: () -> Unit,
    onGetPro: (String) -> Unit,
    onAboutApp: ()->Unit,
    onHistoryReminders: ()->Unit,
    onTips: (TipInfo)->Unit,
    onHydrationTrack: ()->Unit,
    onUnits: ()->Unit,
) {
    composable(
        route = NAVIGATION_BAR_ROUTE,
        arguments = listOf(
            navArgument(START_ROUTE) { defaultValue = HOME_SCREEN_ROUTE; type = NavType.StringType }
        )
    ) {
        val startRoute = it.arguments?.getString(START_ROUTE) ?: HOME_SCREEN_ROUTE
        NavigationBarScreen(
            mainActivityViewModel,
            startRoute,
            onSetupDailyGoal,
            onProfileSettingsScreen,
            onLogOut,
            onRegistration,
            onSounds,
            onGetPro,
            onAboutApp,
            onHistoryReminders,
            onTips,
            onHydrationTrack,
            onUnits
        )
    }
}