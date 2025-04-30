package com.waterpulse.app.presentation.notificationsCenter.viewmodel

import androidx.compose.runtime.Immutable
import com.waterpulse.app.domain.models.Notification

interface NotificationsContract {
    @Immutable
    data class State(
        val showOrangeWarning: Boolean = false,
        val showRedWarning: Boolean = false,
        val todayNotifications: List<Notification> = emptyList(),
        val last30DaysNotifications: List<Notification> = emptyList(),
        val isBatteryOptimizationOn: Boolean = false,
        val challengeIsActive: Boolean = false,
        val showNotificationsRequestDialog: Boolean = false

    )

    sealed interface Event{
        data object GetData: Event
        data object ReadAll: Event
        data class DeleteNotification(val notification: Notification): Event
        data class ReadNotification(val notification: Notification): Event
        data class ChangeTurnOnNotificationsDialogVisibility(val visible: Boolean): Event
        data object CheckBatteryOptimization: Event
        data object CheckNotificationsRequest: Event
    }

    sealed interface Effect{

    }
}