package com.waterpulse.app.presentation.joinPro

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.waterpulse.app.domain.models.GetProPlace

const val JOIN_PRO_SCREEN_ROUTE = "join_pro_screen/{getProPlaceName}"
const val PREVIOUS_ROUTE = "getProPlaceName"

fun NavController.navigateToJoinProScreen(getProPlaceName: String) = navigate(
    "join_pro_screen/$getProPlaceName"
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
        val getProPlaceName = backStackEntry.arguments?.getString(PREVIOUS_ROUTE) ?: ""
        if(getProPlaceName.isNotEmpty()){
            val getProPlace = GetProPlace.valueOf(getProPlaceName)
            JoinProScreen(
                getProPlace,
                onClose = { onClose() },
                onStart = { onStart() },
                onCalculateGoal = onSetupDailyGoal,
                onLogin = onLogin,
                onOnboarding = onOnboarding
            )
        }
        BackHandler {

        }

    }
}