package com.waterpulse.app.presentation.historyReminders.viewmodel

import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.models.WaterMeasure
import javax.annotation.concurrent.Immutable

interface HistoryRemindersContract {
    @Immutable
    data class State (
        val todayIntakesList: List<Record> = mutableListOf(),
        val nextReminderTime: String = "",
        val showNextReminder: Boolean = false,
        val notificationsEnabled: Boolean = false,
        val showRemoveRecordBottomSheet: Boolean = false,
        val showRemoveReminderBottomSheet: Boolean = false,
        val selectedRecordToDelete: Record? = null,
        val waterMeasureName: String = WaterMeasure.LITERS.name,
        val timeFormatName: String = TimeFormat.TWENTY_FOUR.name,
        val showAd: Boolean = false,
        val date: String = ""
    )

    sealed interface Event {
        data class ShowRecordOptions(val record: Record) : Event
        data class ShowRemoveReminderBottomSheet(val visible:Boolean) : Event
        data object DeleteRecord : Event
        data object HideRecordOptions : Event
        data object CancelNextReminder: Event
        data class SetDate(val date: String): Event
    }

    sealed interface Effect {
        data class ShowToast(val text: String): Effect
    }
}