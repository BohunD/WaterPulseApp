package com.hydroguru.app.presentation.registration.enterName

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val ENTER_NAME_ROUTE = "enter_name"

fun NavController.navigateToEnterName() = navigate(ENTER_NAME_ROUTE){
    launchSingleTop = true
}

fun NavGraphBuilder.enterNameScreen(
    onBack: () -> Unit,
    onNext: ()->Unit
) {
    composable(
        route = ENTER_NAME_ROUTE,
    ) {
        EnterNameScreen(goBack = onBack, onNext = onNext)
    }
}