package com.waterpulse.app.presentation.registration.setupDailyGoal

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val SETUP_DAILY_GOAL_ROUTE = "setup_daily_goal/{is_calculated}"
const val IS_CALCULATED = "is_calculated"

fun NavController.navigateToSetupDailyGoal(isCalculated: Boolean) =
    navigate("setup_daily_goal/$isCalculated")

fun NavGraphBuilder.setupDailyGoalScreenScreen(
    onNext: () -> Unit,
) {
    composable(
        route = SETUP_DAILY_GOAL_ROUTE,
        arguments = listOf(navArgument(IS_CALCULATED) { type = NavType.BoolType }),
    ) { backStackEntry ->
        val isCalculated = backStackEntry.arguments?.getBoolean(IS_CALCULATED) ?: false
        SetupDailyGoalScreen(isCalculated, onNext)
    }
}