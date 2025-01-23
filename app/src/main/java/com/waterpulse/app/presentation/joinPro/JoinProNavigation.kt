package com.waterpulse.app.presentation.joinPro

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val JOIN_PRO_SCREEN_ROUTE = "join_pro_screen/{previous_route}"
const val PREVIOUS_ROUTE = "previous_route"

fun NavController.navigateToJoinProScreen(previousRoute: String) = navigate(
    "join_pro_screen/$previousRoute"
)

fun NavGraphBuilder.joinProScreen(
    onClose: () -> Unit,
    onStart: () -> Unit,
    onSetupDailyGoal: () -> Unit,
    onLogin: () -> Unit,
    onOnboarding: () -> Unit,

    ) {
    composable(
        route = JOIN_PRO_SCREEN_ROUTE,
        arguments = listOf(navArgument(PREVIOUS_ROUTE) { type = NavType.StringType })
    ) { backStackEntry ->
        val previousRoute = backStackEntry.arguments?.getString(PREVIOUS_ROUTE) ?: ""
        BackHandler {

        }
        JoinProScreen(
            previousRoute,
            onClose = { onClose() },
            onStart = { onStart() },
            onCalculateGoal = onSetupDailyGoal,
            onLogin = onLogin,
            onOnboarding = onOnboarding
        )
    }
}