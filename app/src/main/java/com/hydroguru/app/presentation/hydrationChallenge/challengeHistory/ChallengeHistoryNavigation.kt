package com.hydroguru.app.presentation.hydrationChallenge.challengeHistory

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable


const val CHALLENGE_HISTORY_ROUTE = "challenge_history"

fun NavController.navigateToChallengeHistory() = navigate(CHALLENGE_HISTORY_ROUTE)

fun NavGraphBuilder.challengeHistoryScreen(
    onBack: ()->Unit
) {
    composable(
        route = CHALLENGE_HISTORY_ROUTE,
    ) {

        ChallengeHistoryScreen(onBack)
    }
}