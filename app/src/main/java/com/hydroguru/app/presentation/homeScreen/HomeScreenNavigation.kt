package com.hydroguru.app.presentation.homeScreen

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import java.time.LocalDate

const val HOME_SCREEN_ROUTE = "home_screen"
const val INITIAL_TAB = "initialTab"
const val TAB_CALENDAR = "TABCALENDAR"
const val TAB_HISTORY = "TABHISTORY"
const val TAB_STATISTICS = "TABSTATISTICS"

fun NavController.navigateToHomeScreen(initialTab: String = TAB_CALENDAR) = navigate("home_screen")

fun NavGraphBuilder.homeScreen(
    mainActivityViewModel: MainActivityViewModel,
    onHistoryReminders: (LocalDate) -> Unit,
    onReminderScreen: (Boolean) -> Unit,
    onGetPro: () -> Unit,
    onTips: (TipInfo) -> Unit,
    onHydrationTrack: () -> Unit,
    onSetupDailyGoal: ()->Unit,
    onNotifications: ()->Unit,
    onAboutApp: () -> Unit
    ) {
    composable(
        route = HOME_SCREEN_ROUTE,
    ) {
        val activity = LocalContext.current as? Activity
       // val initialTab = it.arguments?.getString(INITIAL_TAB) ?: TAB_CALENDAR
        BackHandler {
            activity?.finish()
        }
        HomeScreen(
            mainActivityViewModel,
            onHistoryReminders,
            onReminderScreen,
            onGetPro,
            onTips,
            onHydrationTrack,
            onSetupDailyGoal,
            onNotifications,
            onAboutApp = onAboutApp
        )
    }
}