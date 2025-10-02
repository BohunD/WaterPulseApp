package com.hydroguru.app.presentation.navigationBar

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.presentation.homeScreen.HOME_SCREEN_ROUTE
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import java.time.LocalDate

const val NAVIGATION_BAR_ROUTE = "navigation_bar/{start_route}/{previous_route}/{open_statistics}"
const val START_ROUTE = "start_route"
const val PREVIOUS_ROUTE = "previous_route"
const val OPEN_STATISTICS = "open_statistics"

fun NavController.navigateToNavigationBar(startRoute: String = HOME_SCREEN_ROUTE, openStatistics: Boolean = false, previousDestination: String = "") {
    navigate("navigation_bar/$startRoute/$previousDestination/$openStatistics")
}

fun NavGraphBuilder.navigationBarScreen(
    mainActivityViewModel: MainActivityViewModel,
    onSetupDailyGoal: () -> Unit,
    onEditDailyGoal: () -> Unit,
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
    onNotifications: ()->Unit,
) {
    composable(
        route = NAVIGATION_BAR_ROUTE,
        arguments = listOf(
            navArgument(START_ROUTE) { defaultValue = HOME_SCREEN_ROUTE; type = NavType.StringType },
            navArgument(PREVIOUS_ROUTE) { defaultValue = ""; type = NavType.StringType },
            navArgument(OPEN_STATISTICS) { defaultValue = false; type = NavType.BoolType },
        )
    ) {
        val startRoute = it.arguments?.getString(START_ROUTE) ?: HOME_SCREEN_ROUTE
        val previousRoute = it.arguments?.getString(PREVIOUS_ROUTE) ?: ""
        val openStatistics = it.arguments?.getBoolean(OPEN_STATISTICS) ?: false

        NavigationBarScreen(
            mainActivityViewModel,
            startRoute,
            previousRoute,
            openStatistics,
            onSetupDailyGoal,
            onEditDailyGoal,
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
            onWidgetSettings,
            onNotifications
        )
    }
}