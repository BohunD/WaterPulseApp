package com.waterpulse.app.presentation.registration.setupDailyGoal.viewmodel

import javax.annotation.concurrent.Immutable

interface SetupDailyGoalContract {
    @Immutable
    data class State(
        val currentDailyGoal: String = "1000",
        val buttonEnabled: Boolean = true,
        val showDialog: Boolean = false,
        val recommendedDailyGoal: String = "",
    )

    sealed interface Event{
        data class SetDailyGoal(val dailyGoal: String): Event
        data class ChangeGoalDialogVisibility(val visible: Boolean): Event
        data class SaveDailyGoal(val goal: String?=null): Event
        data object IncrementDailyGoal: Event
        data object DecrementDailyGoal: Event

    }

    sealed interface Effect{

    }
}