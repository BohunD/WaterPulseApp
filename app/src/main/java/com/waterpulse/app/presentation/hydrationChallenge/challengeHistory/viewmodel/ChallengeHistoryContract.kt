package com.waterpulse.app.presentation.hydrationChallenge.challengeHistory.viewmodel

import com.waterpulse.app.domain.models.Challenge
import com.waterpulse.app.domain.models.SharePlace
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import javax.annotation.concurrent.Immutable

interface ChallengeHistoryContract {
    @Immutable
    data class State (
        val allCompletedChallenges: List<Challenge> = listOf(),
        val completed3DaysChallenges: List<Challenge> = listOf(),
        val completed7DaysChallenges: List<Challenge> = listOf(),
        val completed30DaysChallenges: List<Challenge> = listOf(),

        )

    sealed interface Event {
        data object GetData: Event
        data object LogShareAnalytics: Event

    }

    sealed interface Effect {
    }
}