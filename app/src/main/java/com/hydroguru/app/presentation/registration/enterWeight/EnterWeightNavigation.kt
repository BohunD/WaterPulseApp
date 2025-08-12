package com.hydroguru.app.presentation.registration.enterWeight

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel

const val ENTER_WEIGHT_ROUTE = "enter_weight"

fun NavController.navigateToEnterWeight() = navigate(ENTER_WEIGHT_ROUTE)

fun NavGraphBuilder.enterWeightScreen(
    mainActivityViewModel: MainActivityViewModel, goBack: () -> Unit, onWatchAd: (String) -> Unit, onGetPro: () -> Unit
) {
    composable(
        route = ENTER_WEIGHT_ROUTE,
    ) {
        EnterWeightScreen(mainActivityViewModel, goBack, onWatchAd, onGetPro)
    }
}