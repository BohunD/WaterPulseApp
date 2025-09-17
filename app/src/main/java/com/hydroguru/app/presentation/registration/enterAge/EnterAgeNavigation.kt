package com.hydroguru.app.presentation.registration.enterAge

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val ENTER_AGE_ROUTE = "enter_age"

fun NavController.navigateToEnterAge() = navigate(ENTER_AGE_ROUTE)

fun NavGraphBuilder.enterAgeScreen(
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    composable(
        route = ENTER_AGE_ROUTE,
    ) {
        EnterAgeScreen(onBack, onNext)
    }
}