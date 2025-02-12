package com.waterpulse.app.presentation.reminderScreen

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val REMINDER_SCREEN_ROUTE = "reminder_screen"

fun NavController.navigateToReminderScreen() = navigate(REMINDER_SCREEN_ROUTE)

fun NavGraphBuilder.reminderScreen(
    onSounds: ()->Unit,
    onHomeScreen:()->Unit,
    onJoinProScreen: ()->Unit
) {
    composable(
        route = REMINDER_SCREEN_ROUTE,
    ) {
        BackHandler {
            onHomeScreen()
        }
        ReminderScreen(/*mainActivityViewModel,*/onSounds = onSounds, onJoinProScreen)
    }
}