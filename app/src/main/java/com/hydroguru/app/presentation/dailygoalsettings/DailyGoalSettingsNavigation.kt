package com.hydroguru.app.presentation.dailygoalsettings

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val DAILY_GOAL_SETTINGS_ROUTE = "daily_goal_settings_screen"

fun NavController.navigateToDailyGoalSettingsRoute() = navigate(DAILY_GOAL_SETTINGS_ROUTE)

fun NavGraphBuilder.dailyGoalSettingsScreen(
    onBackPressed: ()->Unit
) {
    composable(
        route = DAILY_GOAL_SETTINGS_ROUTE,
    ) {
        DailyGoalSettingsRoute { onBackPressed() }
    }
}