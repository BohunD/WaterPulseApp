package com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.viewmodel

import javax.annotation.concurrent.Immutable


interface HydrationTrackContract {
    @Immutable
    data class State (

        val daysOfChallenge: Int = 0,
        val challengeTargetDays: Int = 0,
        val completedChallenges: Int = 0

    )

    sealed interface Event {
        data object GetData: Event
        data object StopChallenge: Event
    }

    sealed interface Effect {
    }
}