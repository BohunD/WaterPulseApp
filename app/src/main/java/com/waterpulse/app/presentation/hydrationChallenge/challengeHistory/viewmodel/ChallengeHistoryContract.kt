package com.waterpulse.app.presentation.hydrationChallenge.challengeHistory.viewmodel

import com.waterpulse.app.domain.models.Challenge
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
    }

    sealed interface Effect {
    }
}