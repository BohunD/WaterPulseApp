package com.waterpulse.app.presentation.navigationBar

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.homeScreen.HOME_SCREEN_ROUTE
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import java.time.LocalDate

const val NAVIGATION_BAR_ROUTE = "navigation_bar/{start_route}/{previous_route}"
const val START_ROUTE = "start_route"
const val PREVIOUS_ROUTE = "previous_route"

fun NavController.navigateToNavigationBar(startRoute: String = HOME_SCREEN_ROUTE, previousDestination: String = "") {
    navigate("navigation_bar/$startRoute/$previousDestination")
}

fun NavGraphBuilder.navigationBarScreen(
    mainActivityViewModel: MainActivityViewModel,
    onSetupDailyGoal: () -> Unit,
    onProfileSettingsScreen: () -> Unit,
    onLogOut: () -> Unit,
    onRegistration: () -> Unit,
    onSounds: () -> Unit,
    onGetPro: (String) -> Unit,
    onAboutApp: ()->Unit,
    onHistoryReminders: (LocalDate)->Unit,
    onTips: (TipInfo)->Unit,
    onHydrationTrack: ()->Unit,
    onUnits: ()->Unit,
    onWidgetSettings: ()->Unit,
) {
    composable(
        route = NAVIGATION_BAR_ROUTE,
        arguments = listOf(
            navArgument(START_ROUTE) { defaultValue = HOME_SCREEN_ROUTE; type = NavType.StringType },
            navArgument(PREVIOUS_ROUTE) { defaultValue = ""; type = NavType.StringType }
        )
    ) {
        val startRoute = it.arguments?.getString(START_ROUTE) ?: HOME_SCREEN_ROUTE
        val previousRoute = it.arguments?.getString(PREVIOUS_ROUTE) ?: ""

        NavigationBarScreen(
            mainActivityViewModel,
            startRoute,
            previousRoute,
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
            onUnits,
            onWidgetSettings
        )
    }
}