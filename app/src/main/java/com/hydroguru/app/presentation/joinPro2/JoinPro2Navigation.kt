package com.hydroguru.app.presentation.joinPro2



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

const val JOIN_PRO2_SCREEN_ROUTE = "join_pro2_screen/{getProPlaceName}/{showLifetime}"
const val PREVIOUS_ROUTE = "getProPlaceName"
const val SHOW_LIFETIME_ARG = "showLifetime"


fun NavController.navigateToJoinPro2Screen(getProPlaceName: String, showLifetime: Boolean = true) = navigate(
    "join_pro2_screen/$getProPlaceName/$showLifetime"
)


fun NavGraphBuilder.joinPro2Screen(
    mainActivityViewModel: MainActivityViewModel,
    onClose: () -> Unit,
    onStart: () -> Unit,
) {
    composable(
        route = JOIN_PRO2_SCREEN_ROUTE,
        arguments = listOf(
            navArgument(PREVIOUS_ROUTE) { type = NavType.StringType },
            navArgument(SHOW_LIFETIME_ARG) { type = NavType.BoolType }
        ),
        enterTransition = {
            slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(600))
        },
    ) { backStackEntry ->
        val getProPlaceName = backStackEntry.arguments?.getString(PREVIOUS_ROUTE) ?: ""
        val showLifetime = backStackEntry.arguments?.getBoolean(SHOW_LIFETIME_ARG) ?: false

        if (getProPlaceName.isNotEmpty()) {
            val getProPlace = GetProPlace.valueOf(getProPlaceName)
            JoinPro2Screen(
                mainActivityViewModel = mainActivityViewModel,
                getProPlace = getProPlace,
                showLifetime = showLifetime,
                onClose = { onClose() },
                onNext = { onStart() }
            )
        }
    }
}
