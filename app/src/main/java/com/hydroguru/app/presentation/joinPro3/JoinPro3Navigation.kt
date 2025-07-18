package com.hydroguru.app.presentation.joinPro3

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel

const val JOIN_PRO3_SCREEN_ROUTE = "join_pro3_screen/{getProPlaceName}"
const val PREVIOUS_ROUTE = "getProPlaceName"

fun NavController.navigateToJoinPro3Screen(getProPlaceName: String) = navigate(
    "join_pro3_screen/$getProPlaceName"
)

fun NavGraphBuilder.joinPro3Screen(
    onClose: () -> Unit,
    onStart: () -> Unit,
    onCalculatingScreen: (String) -> Unit,
    mainActivityViewModel: MainActivityViewModel,
    ) {
    composable(
        route = JOIN_PRO3_SCREEN_ROUTE,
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
            JoinPro3Screen(
                getProPlace = getProPlace,
                mainActivityViewModel = mainActivityViewModel,
                onCalculatingScreen = onCalculatingScreen,
                onClose = { onClose() },
                onNext = { onStart() }
            )
        }
    }
}