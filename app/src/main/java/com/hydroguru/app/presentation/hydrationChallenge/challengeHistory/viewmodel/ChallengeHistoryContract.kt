package com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.viewmodel

import com.hydroguru.app.domain.models.Challenge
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