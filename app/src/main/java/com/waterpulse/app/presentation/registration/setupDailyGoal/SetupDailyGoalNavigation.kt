package com.waterpulse.app.presentation.registration.setupDailyGoal

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val SETUP_DAILY_GOAL_ROUTE = "setup_daily_goal/{is_calculated}/{from_profile}"
const val IS_CALCULATED = "is_calculated"
const val FROM_PROFILE = "from_profile"


fun NavController.navigateToSetupDailyGoal(isCalculated: Boolean, fromProfile: Boolean) =
    navigate("setup_daily_goal/$isCalculated/$fromProfile")

fun NavGraphBuilder.setupDailyGoalScreen(
    onNext: () -> Unit,
    onProfile: () -> Unit,
) {
    composable(
        route = SETUP_DAILY_GOAL_ROUTE,
        arguments = listOf(navArgument(IS_CALCULATED) { type = NavType.BoolType },
            navArgument(FROM_PROFILE) { type = NavType.BoolType }
        ),
    ) { backStackEntry ->
        val isCalculated = backStackEntry.arguments?.getBoolean(IS_CALCULATED) ?: false
        val fromProfile = backStackEntry.arguments?.getBoolean(FROM_PROFILE) ?: false
        Log.e("ON_PROFILE_FROM", fromProfile.toString())
        if (fromProfile) {
            SetupDailyGoalScreen(isCalculated, onProfile)
        } else {
            SetupDailyGoalScreen(isCalculated, onNext)
        }
    }
}