package com.waterpulse.app.presentation.historyReminders

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel


const val HISTORY_REMINDERS_SCREEN_ROUTE = "history_reminders_screen"

fun NavController.navigateToHistoryReminders() = navigate(HISTORY_REMINDERS_SCREEN_ROUTE)

fun NavGraphBuilder.historyRemindersScreen(
    mainActivityViewModel: MainActivityViewModel,
    onBack: ()->Unit,
    onReminderScreen: () -> Unit
) {
    composable(
        route = HISTORY_REMINDERS_SCREEN_ROUTE,
    ) {
        HistoryRemindersScreen(mainActivityViewModel, onBack, onReminderScreen)
    }
}