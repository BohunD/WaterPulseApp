package com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel

import com.hydroguru.app.domain.models.WaterMeasure
import javax.annotation.concurrent.Immutable

interface SetupDailyGoalContract {
    @Immutable
    data class State(
        val currentDailyGoal: String = "1000",
        val buttonEnabled: Boolean = true,
        val showDialog: Boolean = false,
        val recommendedDailyGoal: String = "",
        val waterMeasureName: String = WaterMeasure.LITERS.name,
        val goalStep: Int = GOAL_STEP,
        val goalMinValue: Int = GOAL_MIN_VALUE,
        val goalMaxValue: Int = GOAL_MAX_VALUE

    )

    sealed interface Event{
        data class SetDailyGoal(val dailyGoal: String): Event
        data class ChangeGoalDialogVisibility(val visible: Boolean): Event
        data class SaveDailyGoal(val goal: String?=null): Event
        data object IncrementDailyGoal: Event
        data object DecrementDailyGoal: Event
        data object SwitchWaterMeasure: Event

    }

    sealed interface Effect{

    }
}