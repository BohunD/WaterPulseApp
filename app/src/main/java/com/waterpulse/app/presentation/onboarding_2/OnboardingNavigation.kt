package com.waterpulse.app.presentation.onboarding_2

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val ONBOARDING2_ROUTE_WITH_PARAM = "onboarding/{page_index}"
const val ONBOARDING2_ROUTE = "onboarding"
const val PAGE_INDEX = "page_index"

fun NavController.navigateToOnboarding(cardIndex: Int = 0) {
    navigate(
        "onboarding/$cardIndex"

    )
}

fun NavGraphBuilder.onboardingScreen(
    mainActivityViewModel: MainActivityViewModel,
    onBack: ()->Unit, onGetStarted: () -> Unit
) {
    composable(
        route = ONBOARDING2_ROUTE_WITH_PARAM,
        arguments = try {
            listOf(navArgument(PAGE_INDEX) {
                type = NavType.IntType
                defaultValue = 0
            })
        } catch (e: Exception) {
            listOf()
        }
    ) { backStackEntry ->

        val pageIndex = if (backStackEntry.arguments != null && !backStackEntry.arguments!!.isEmpty)
            backStackEntry.arguments?.getInt(PAGE_INDEX) ?: 0
        else 0
        OnboardingScreen(
            //mainActivityViewModel,
            onBack,
            onGetStarted
        )
    }
}