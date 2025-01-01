package com.waterpulse.app.presentation.reminderScreen.soundsScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val SOUNDS_SCREEN_ROUTE = "sounds_screen"

fun NavController.navigateToSoundsScreen() = navigate(SOUNDS_SCREEN_ROUTE)

fun NavGraphBuilder.soundsScreen(
    onBackPressed: ()->Unit
) {
    composable(
        route = SOUNDS_SCREEN_ROUTE,
    ) {
        SoundsScreen(onBackPressed = {onBackPressed()})
    }
}