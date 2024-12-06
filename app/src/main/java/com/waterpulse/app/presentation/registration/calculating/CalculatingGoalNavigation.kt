package com.waterpulse.app.presentation.registration.calculating

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.registration.enterAge.EnterAgeScreen

const val CALCULATING_GOAL_ROUTE = "calculating_goal"

fun NavController.navigateToCalculatingGoal() = navigate(CALCULATING_GOAL_ROUTE)

fun NavGraphBuilder.calculatingGoalScreenScreen(
    onNext: ()->Unit,
    onCancel: ()->Unit
) {
    composable(
        route = CALCULATING_GOAL_ROUTE,
    ) {
        CalculatingGoalScreen(onNext=onNext, onCancel = onCancel)
    }
}