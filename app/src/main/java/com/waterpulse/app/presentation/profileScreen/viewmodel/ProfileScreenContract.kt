package com.waterpulse.app.presentation.profileScreen.viewmodel

import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.AppTheme
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.presentation.profileSettings.viewmodel.ProfileSettingsContract.Event
import javax.annotation.concurrent.Immutable

interface ProfileScreenContract {
    @Immutable
    data class State(
        val loggedIn: Boolean?=null,
        val isLoading: Boolean = false,
        val user: User?=null,
        val currentTheme: AppTheme = AppTheme.AUTO,
        val currentAppSettings: AppSettings?=null,
        val notificationsEnabled: Boolean = true,
        val currentAppVersion: String = "1.0.0",
        val showAppThemeDialog: Boolean = false
    )

    sealed interface Event{
        data object GetInfoFromDb: Event
        data class EnableNotifications(val enabled: Boolean): Event
        data class ChangeAppTheme(val appTheme: AppTheme): Event
        data class ChangeAppThemeDialogVisibility(val visible: Boolean): Event
        data object ClearLocalData: Event


    }

    sealed interface Effect{
        data object GoToOnboarding:Effect
    }
}

