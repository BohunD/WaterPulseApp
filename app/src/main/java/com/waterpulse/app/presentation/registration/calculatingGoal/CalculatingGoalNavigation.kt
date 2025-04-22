package com.waterpulse.app.presentation.registration.calculatingGoal

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument


const val CALCULATING_GOAL_ROUTE = "calculating_goal/{text}"
const val TEXT = "text"

fun NavController.navigateToCalculatingGoal(text: String) = navigate(
    "calculating_goal/$text"
)

fun NavGraphBuilder.calculatingGoalScreen(
    onNext: (Boolean)->Unit,
    onCancel: ()->Unit
) {
    composable(
        route = CALCULATING_GOAL_ROUTE,
        arguments = listOf(
            navArgument(TEXT) { type = NavType.StringType },
        ),
    ) {backStackEntry->
        val text = backStackEntry.arguments?.getString(TEXT) ?: ""
        BackHandler(true) {

        }
        CalculatingGoalScreen( text = text, onNext=onNext, onCancel = onCancel)
    }
}