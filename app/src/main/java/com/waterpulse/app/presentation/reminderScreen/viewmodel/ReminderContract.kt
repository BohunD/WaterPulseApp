package com.waterpulse.app.presentation.reminderScreen.viewmodel


import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenContract.Event
import javax.annotation.concurrent.Immutable

interface ReminderContract {
    @Immutable
    data class State(
        val isProUser: Boolean = false,
        val currentAppSettings: AppSettings?=null,
        val notificationsEnabled: Boolean = false,
        val selectedStartTime: String = "08:00",
        val isStartTimeMenuExpanded: Boolean = false,
        val selectedEndTime: String = "22:00",
        val isEndTimeMenuExpanded: Boolean = false,
        val selectedInterval: Float = 3600000f,
        val isIntervalMenuExpanded: Boolean = false,
        val showEditMessageDialog: Boolean = false,
        val currentMessage: String = "It’s time to drink water",
        val tempMessage: String = "It’s time to drink water",
        val selectedSound: Sound?=null,
        val isPlaying: Boolean = false,
        val showTurnOnNotificationsDialog: Boolean = false,
        val saveBtnEnabled: Boolean = false,
        val timeFormat: TimeFormat = TimeFormat.TWENTY_FOUR,
        val showDisableEnergySavingToggle: Boolean = false,
        val showDisableEnergySavingMessage: Boolean = false,
        val disableEnergySavingChecked: Boolean = false,
        val showMuteNotificationsDialog: Boolean = false,
        val muteDuration: String = ""
    )

    sealed interface Event {
        data object GetInfoFromDb : Event
        data class EnableNotifications(val enabled: Boolean) : Event
        data class SelectStartTime(val time: String) : Event
        data class SelectEndTime(val time: String) : Event
        data class SelectInterval(val interval: Float) : Event
        data object ChangeStartTimeMenuExpanded: Event
        data object ChangeEndTimeMenuExpanded: Event
        data object ChangeIntervalMenuExpanded: Event
        data object SaveMessage: Event
        data class ChangeEditMessageDialogVisibility(val visible:Boolean): Event
        data class EditMessage(val message:String): Event
        data object ResetTempMessage: Event
        data class SetIsPlaying(val playing:Boolean): Event
        data class ChangeTurnOnNotificationsDialogVisibility(val visible:Boolean): Event
        data object SaveAndApply: Event
        data class SetDisableEnergySavingChecked(val checked: Boolean): Event
        data class SetIsEnergySavingModeActive(val active:Boolean): Event
        data class ChangeMuteNotificationsDialogVisibility(val visible:Boolean): Event
        data class MuteNotificationsFor(val hours: Long): Event
        data object HideDisableEnergySavingMessage: Event
        data class LogPermissionGranted(val granted: Boolean):Event

    }

    sealed interface Effect{

    }
}