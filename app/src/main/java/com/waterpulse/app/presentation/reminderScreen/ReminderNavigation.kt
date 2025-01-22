package com.waterpulse.app.presentation.reminderScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val REMINDER_SCREEN_ROUTE = "reminder_screen"

fun NavController.navigateToReminderScreen() = navigate(REMINDER_SCREEN_ROUTE)

fun NavGraphBuilder.reminderScreen(
    mainActivityViewModel: MainActivityViewModel,
    onSounds: ()->Unit
) {
    composable(
        route = REMINDER_SCREEN_ROUTE,
    ) {
        ReminderScreen(mainActivityViewModel,onSounds = onSounds)
    }
}