package com.waterpulse.app.presentation.joinPro2



import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val JOIN_PRO2_SCREEN_ROUTE = "join_pro2_screen/{previous_route}"
const val PREVIOUS_ROUTE = "previous_route"

fun NavController.navigateToJoinPro2Screen(previousRoute: String) = navigate(
    "join_pro2_screen/$previousRoute"
)

fun NavGraphBuilder.joinPro2Screen(
    onClose: () -> Unit,
    onStart: () -> Unit,
    onSetupDailyGoal: () -> Unit,
    onLogin: () -> Unit,
    onOnboarding: () -> Unit,

    ) {
    composable(
        route = JOIN_PRO2_SCREEN_ROUTE,
        arguments = listOf(navArgument(PREVIOUS_ROUTE) { type = NavType.StringType }),
        enterTransition = {
            slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(600))
        },
    ) { backStackEntry ->
        val previousRoute = backStackEntry.arguments?.getString(PREVIOUS_ROUTE) ?: ""

        JoinPro2Screen(
            previousRoute = previousRoute,
            onClose = { onClose() },
            onNext = {onStart()}
        )
    }
}