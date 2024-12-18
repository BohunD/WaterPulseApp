package com.waterpulse.app.presentation.homeScreen.viewmodel

import javax.annotation.concurrent.Immutable
import com.waterpulse.app.domain.models.Record

interface HomeScreenContract {
    @Immutable
    data class State(
        val currentIntake: String = "",
        val goalIntake: String = "",
        val animationPercentage: Float = 0f,
        val defaultIntakeVolume: Int = 0,
        val backButtonLocked: Boolean = true,
        val currentSessionSavedIntakes: MutableList<Int> = mutableListOf(),
        val todayIntakesList: List<Record> = mutableListOf(),
        val selectedRecordToDelete: Record? = null,
        val showRemoveRecordBottomSheet: Boolean = false,
        val nextReminder: String = "", //TODO add reminder after creating reminder screen
    )

    sealed interface Event {
        data class AddWaterIntake(val intake: Int) : Event
        data class LockDefaultWaterIntake(val intake: Int) : Event
        data class ShowRecordOptions(val record: Record) : Event
        data object DeleteRecord : Event
        data object HideRecordOptions : Event
        data object ClickBack : Event
        data object GetInfoFromDB : Event

    }

    sealed interface Effect {
    }
}