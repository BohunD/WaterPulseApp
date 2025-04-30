package com.waterpulse.app.presentation.reminderScreen

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val ARG_NEED_TO_ENABLE_NOTIFICATIONS = "needToEnableNotifications"
const val REMINDER_SCREEN_ROUTE = "reminder_screen"
const val REMINDER_SCREEN_ROUTE_WITH_ARG = "reminder_screen/{$ARG_NEED_TO_ENABLE_NOTIFICATIONS}"

fun NavController.navigateToReminderScreen(needToEnableNotifications: Boolean = false) {
    navigate("reminder_screen/$needToEnableNotifications")
}

fun NavGraphBuilder.reminderScreen(
    mainViewModel: MainActivityViewModel,
    onSounds: () -> Unit,
    onHomeScreen: () -> Unit,
    onJoinProScreen: () -> Unit
) {
    composable(
        route = REMINDER_SCREEN_ROUTE_WITH_ARG,
        arguments = listOf(navArgument(ARG_NEED_TO_ENABLE_NOTIFICATIONS) { type = NavType.BoolType })
    ) { backStackEntry ->
        val needToEnableNotifications =
            backStackEntry.arguments?.getBoolean(ARG_NEED_TO_ENABLE_NOTIFICATIONS) ?: false

        BackHandler {
            onHomeScreen()
        }

        ReminderScreen(
            mainViewModel = mainViewModel,
            onSounds = onSounds,
            onJoinPro = onJoinProScreen,
            needToEnableNotifications = needToEnableNotifications
        )
    }
}
