package com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable


const val HYDRATION_TRACK_ROUTE = "hydration_track"

fun NavController.navigateToHydrationTrackScreen() = navigate(HYDRATION_TRACK_ROUTE)

fun NavGraphBuilder.hydrationTrackScreen(
    onHistory: ()->Unit,
    onBack: ()->Unit
) {
    composable(
        route = HYDRATION_TRACK_ROUTE,
    ) {

        HydrationTrackScreen(onHistory, onBack)
    }
}