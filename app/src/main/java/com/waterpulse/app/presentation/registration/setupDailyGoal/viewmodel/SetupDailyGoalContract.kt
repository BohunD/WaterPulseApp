package com.waterpulse.app.presentation.registration.setupDailyGoal.viewmodel

import javax.annotation.concurrent.Immutable

interface SetupDailyGoalContract {
    @Immutable
    data class State(
        val currentDailyGoal: String = "1000",
        val buttonEnabled: Boolean = true,
        val showDialog: Boolean = false
    )

    sealed interface Event{
        data class SetDailyGoal(val dailyGoal: String): Event
        data class ChangeGoalDialogVisibility(val visible: Boolean): Event
        data object SaveDailyGoal: Event
        data object IncrementDailyGoal: Event
        data object DecrementDailyGoal: Event

    }

    sealed interface Effect{

    }
}