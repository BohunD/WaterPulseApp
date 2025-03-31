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
import com.waterpulse.app.domain.models.GetProPlace

const val JOIN_PRO2_SCREEN_ROUTE = "join_pro2_screen/{getProPlaceName}"
const val PREVIOUS_ROUTE = "getProPlaceName"

fun NavController.navigateToJoinPro2Screen(getProPlaceName: String) = navigate(
    "join_pro2_screen/$getProPlaceName"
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
        val getProPlaceName = backStackEntry.arguments?.getString(PREVIOUS_ROUTE) ?: ""
        if(getProPlaceName.isNotEmpty()) {
            val getProPlace = GetProPlace.valueOf(getProPlaceName)
            JoinPro2Screen(
                getProPlace = getProPlace,
                onClose = { onClose() },
                onNext = { onStart() }
            )
        }
    }
}