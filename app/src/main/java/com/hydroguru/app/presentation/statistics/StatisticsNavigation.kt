package com.hydroguru.app.presentation.statistics

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.profileScreen.ProfileScreen

const val STATISTICS_SCREEN_ROUTE = "statistics_screen"

fun NavController.navigateToStatisticsScreen() = navigate(STATISTICS_SCREEN_ROUTE)

fun NavGraphBuilder.statisticsScreen(
    mainActivityViewModel: MainActivityViewModel,
    onHomeScreen: ()->Unit,
) {
    composable(
        route = STATISTICS_SCREEN_ROUTE,
    ) {
        BackHandler {
            onHomeScreen()
        }
        StatisticsRoute()
    }
}