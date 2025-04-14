package com.waterpulse.app.presentation.homeScreen

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import java.time.LocalDate

const val HOME_SCREEN_ROUTE = "home_screen"

fun NavController.navigateToHomeScreen() = navigate(HOME_SCREEN_ROUTE)

fun NavGraphBuilder.homeScreen(
    mainActivityViewModel: MainActivityViewModel,
    onHistoryReminders: (LocalDate) -> Unit,
    onReminderScreen: (Boolean) -> Unit,
    onGetPro: () -> Unit,
    onTips: (TipInfo) -> Unit,
    onHydrationTrack: () -> Unit,
    onSetupDailyGoal: ()->Unit
) {
    composable(
        route = HOME_SCREEN_ROUTE,
    ) {
        val activity = LocalContext.current as? Activity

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
        )
    }
}