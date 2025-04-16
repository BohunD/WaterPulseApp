package com.waterpulse.app.presentation.profileScreen.viewmodel

import com.google.firebase.auth.AuthCredential
import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.AppTheme
import com.waterpulse.app.domain.models.LoginSource
import com.waterpulse.app.domain.models.SharePlace
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import javax.annotation.concurrent.Immutable

interface ProfileScreenContract {
    @Immutable
    data class State(
        val loggedIn: Boolean?=null,
        val isLoading: Boolean = false,
        val showLoginDialog: Boolean = false,
        val user: User?=null,
        val currentTheme: AppTheme = AppTheme.AUTO,
        val currentAppSettings: AppSettings?=null,
        val notificationsEnabled: Boolean = true,
        val currentAppVersion: String = "1.0.0",
        val selectedRating: Int = 0,
        val showAppThemeDialog: Boolean = false,
        val showLogoutDialog: Boolean = false,
        val showRateUsDialog: Boolean = false,
        val showEmailSender: Boolean = false,
        val waterMeasureName: String = WaterMeasure.LITERS.name,
        val waterUnit: String = "mL",
        val weightUnit: String = "Kg",
        val timeUnit: String = "24h",
        val widgetVolume: Int = 250,
        val loginSource: LoginSource?=null
    )

    sealed interface Event{
        data object GetInfoFromDb: Event
        data class EnableNotifications(val enabled: Boolean): Event
        data class ChangeAppTheme(val appTheme: AppTheme): Event
        data class ChangeAppThemeDialogVisibility(val visible: Boolean): Event
        data class ChangeLoginDialogVisibility(val visible: Boolean): Event
        data class ChangeLogoutDialogVisibility(val visible: Boolean): Event
        data class ChangeRateUsDialogVisibility(val visible: Boolean): Event
        data object ClearLocalData: Event
        data class SignIn(val credential: AuthCredential): Event
        data class SelectRating(val rating: Int): Event
        data class SetEmailSenderVisibility(val visible: Boolean): Event
        data class LogPermissionGranted(val granted: Boolean): Event
        data object LogShareAnalytics: Event
        data class SetLoginSource(val source: LoginSource):Event



    }

    sealed interface Effect{
        data object GoToLogin:Effect
        data object GoToRegistration:Effect
        data class ShowToast(val message: String) :Effect
    }
}

