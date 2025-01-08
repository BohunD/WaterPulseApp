package com.waterpulse.app.presentation.registration.enterName

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val ENTER_NAME_ROUTE = "enter_name"

fun NavController.navigateToEnterName() = navigate(ENTER_NAME_ROUTE){
    popUpTo(0) { inclusive = true }
    launchSingleTop = true
}

fun NavGraphBuilder.enterNameScreen(
    onNext: ()->Unit
) {
    composable(
        route = ENTER_NAME_ROUTE,
    ) {
        EnterNameScreen(onNext)
    }
}