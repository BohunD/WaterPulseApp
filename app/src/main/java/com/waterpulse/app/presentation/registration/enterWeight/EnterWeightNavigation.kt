package com.waterpulse.app.presentation.registration.enterWeight

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val ENTER_WEIGHT_ROUTE = "enter_weight"

fun NavController.navigateToEnterWeight() = navigate(ENTER_WEIGHT_ROUTE)

fun NavGraphBuilder.enterWeightScreenScreen(
    onWatchAd: () -> Unit, onGetPro: () -> Unit, onEnterManually: () -> Unit
) {
    composable(
        route = ENTER_WEIGHT_ROUTE,
    ) {
        EnterWeightScreen(onWatchAd, onGetPro, onEnterManually)
    }
}