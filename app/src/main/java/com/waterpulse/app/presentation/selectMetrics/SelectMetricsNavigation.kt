package com.waterpulse.app.presentation.selectMetrics

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable


const val SELECT_METRICS_SCREEN_ROUTE = "select_metrics_screen"

fun NavController.navigateToSelectMetricsScreen() = navigate(SELECT_METRICS_SCREEN_ROUTE)

fun NavGraphBuilder.selectMetricsScreen(
    onNext:()->Unit
) {
    composable(
        route = SELECT_METRICS_SCREEN_ROUTE,
    ) {
        SelectMetricsScreen("",onNext)
    }
}