package com.waterpulse.app.presentation.historyReminders

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import java.time.LocalDate


const val HISTORY_REMINDERS_SCREEN_ROUTE = "history_reminders_screen/{date}"
const val HISTORY_REMINDERS_SCREEN_ROUTE_WITHOUT_PARAM = "history_reminders_screen"
const val DATE = "date"

fun NavController.navigateToHistoryReminders(
    date: LocalDate
) = navigate("history_reminders_screen/$date")

fun NavGraphBuilder.historyRemindersScreen(
    onBack: ()->Unit,
    onReminderScreen: () -> Unit
) {
    composable(
        route = HISTORY_REMINDERS_SCREEN_ROUTE,
        arguments = listOf(navArgument(DATE) { type = NavType.StringType })
    ) {backStackEntry->
        val date = backStackEntry.arguments?.getString(DATE) ?: ""

        HistoryRemindersScreen( date, onBack, onReminderScreen)
    }
}