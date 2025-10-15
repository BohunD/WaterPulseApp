package com.hydroguru.app.presentation.dailygoalsettings.viewmodel

import com.hydroguru.app.data.healthconnect.GoalReason
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.GOAL_MAX_VALUE
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.GOAL_MIN_VALUE
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.GOAL_STEP
import javax.annotation.concurrent.Immutable

interface DailyGoalSettingsContract {
    @Immutable
    data class State(
        val baseDailyGoal: String = "0",
        val dynamicDailyGoal: String = "0",
        val currentBaseDailyGoal: String = "",
        val currentWaterMeasure: WaterMeasure = WaterMeasure.LITERS,
        val isHealthConnectEnabled: Boolean = false,
        val showEditGoalDialog: Boolean = false,
        val saveButtonEnabled: Boolean = true,
        val goalStep: Int = GOAL_STEP,
        val goalMinValue: Int = GOAL_MIN_VALUE,
        val goalMaxValue: Int = GOAL_MAX_VALUE,
        val goalReasons: List<GoalReason> = emptyList(),
        val isStepsChecked: Boolean = true,
        val isSleepChecked: Boolean = true,
        val isTemperatureChecked: Boolean = true,
        val isActiveCaloriesChecked: Boolean = true,
    )

    sealed interface Event {
        data class ChangeDialogVisibility(val visible: Boolean): Event
        data class SetCurrentBaseDailyGoal(val goal: String): Event
        data object ChangeWaterMeasure: Event
        data object OnPlusBtnClick: Event
        data object OnMinusBtnClick: Event
        data object OnSaveBtnClick: Event
        data class OnStepsCheck(val checked: Boolean): Event
        data class OnSleepCheck(val checked: Boolean): Event
        data class OnActiveCaloriesCheck(val checked: Boolean): Event
        data class OnTemperatureCheck(val checked: Boolean): Event
        data object GetInfoFromDb: Event
    }

    sealed interface Effect{
    }
}