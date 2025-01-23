package com.waterpulse.app.presentation.onboarding

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val ONBOARDING_ROUTE_WITH_PARAM = "onboarding/{page_index}"
const val ONBOARDING_ROUTE = "onboarding"
const val PAGE_INDEX = "page_index"

fun NavController.navigateToOnboarding(cardIndex: Int = 0) {
    Log.e("cardIndex:::",cardIndex.toString())
    navigate(
        "onboarding/$cardIndex"

    )
}

fun NavGraphBuilder.onboardingScreen(
    mainActivityViewModel: MainActivityViewModel,
    onGetPro: () -> Unit,
    onSkip: () -> Unit,
    onNavigationBarScreen: () -> Unit,
    onEnterNameScreen: () -> Unit, onEnterAgeScreen: () -> Unit,
    onEnterWeightScreen: () -> Unit, onEnterDailyGoalScreen: () -> Unit,
) {
    composable(
        route = ONBOARDING_ROUTE_WITH_PARAM,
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
            pageIndex,
            mainActivityViewModel,
            onGetPro,
            onSkip,
            onNavigationBarScreen,
            onEnterNameScreen,
            onEnterAgeScreen,
            onEnterWeightScreen,
            onEnterDailyGoalScreen
        )
    }
}