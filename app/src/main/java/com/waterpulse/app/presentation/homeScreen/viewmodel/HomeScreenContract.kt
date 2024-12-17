package com.waterpulse.app.presentation.homeScreen.viewmodel

import javax.annotation.concurrent.Immutable

interface HomeScreenContract {
    @Immutable
    data class State(
        val currentIntake: String = "",
        val goalIntake: String = "",
        val animationPercentage: Float = 0f,
        val defaultIntakeVolume: Int = 0,
        val backButtonLocked: Boolean = true,
        val currentSessionSavedIntakes: MutableList<Int> = mutableListOf(),
    )

    sealed interface Event{
        data class AddWaterIntake(val intake: Int): Event
        data class LockDefaultWaterIntake(val intake: Int): Event
        data object ClickBack: Event
        data object GetInfoFromDB: Event

    }

    sealed interface Effect{
    }
}