package com.waterpulse.app.presentation.homeScreen.viewmodel

import com.waterpulse.app.domain.models.Record
import java.time.LocalDateTime
import javax.annotation.concurrent.Immutable

interface HomeScreenContract {
    @Immutable
    data class State (
        val dbHasRecords: Boolean = false,
        val currentIntake: String = "",
        val goalIntake: String = "",
        val animationPercentage: Float = 0f,
        val defaultIntakeVolume: Int = 0,
        val backButtonLocked: Boolean = true,
        val currentSessionSavedIntakes: MutableList<Int> = mutableListOf(),
        val todayIntakesList: List<Record> = mutableListOf(),
        val selectedRecordToDelete: Record? = null,
        val showRemoveRecordBottomSheet: Boolean = false,
        val showRemoveReminderBottomSheet: Boolean = false,
        val weekStatisticsList: MutableList<Pair<String, Int>> = mutableListOf(),
        val averageWeekVolume: Int = 0,
        val currentStatisticsDay: LocalDateTime? = null,
        val startAndEndOfWeek: Pair<LocalDateTime, LocalDateTime>?=null,
        val nextWeekBtnEnabled: Boolean = false,
        val showDataStoredDeeply: Boolean = false,
        val totalDrank: Int = 0,
        val selectedPeriod: String = DAILY,
        val showHalfGoalAchieved: Boolean? = null,
        val showFullGoalAchieved: Boolean? = null ,
        val nextReminderTime: String = "", //TODO add reminder after creating reminder screen
    )

    sealed interface Event {
        data class AddWaterIntake(val intake: Int) : Event
        data class LockDefaultWaterIntake(val intake: Int) : Event
        data class ShowRecordOptions(val record: Record) : Event
        data class ShowRemoveReminderBottomSheet(val visible:Boolean) : Event
        data class GetTotalDrank(val period: String) : Event
        data class SetHalfGoalAchievedVisibility(val visible: Boolean) : Event
        data class SetFullGoalAchievedVisibility(val visible: Boolean) : Event
        data object DeleteRecord : Event
        data object HideRecordOptions : Event
        data object ClickBack : Event
        data object GetInfoFromDB : Event
        data object ShowPreviousWeekStatistics : Event
        data object ShowNextWeekStatistics : Event
        data object ChangeDataStoredDeeplyVisibility : Event
        data object CancelNextReminder: Event
        data object UpdateNextReminder: Event

    }

    sealed interface Effect {
        data class ShowToast(val text: String): Effect
    }
}