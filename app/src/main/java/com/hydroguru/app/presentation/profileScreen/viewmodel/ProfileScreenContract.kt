package com.hydroguru.app.presentation.profileScreen.viewmodel

import com.google.firebase.auth.AuthCredential
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.AppSettings
import com.hydroguru.app.domain.models.AppTheme
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.welcomePage.LanguageModel
import javax.annotation.concurrent.Immutable

interface ProfileScreenContract {
    @Immutable
    data class State(
        val loggedIn: Boolean?=null,
        val isLoading: Boolean = false,
        val showLoginDialog: Boolean = false,
        val user: User?=null,
        val dailyGoal: DailyGoal?=null,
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
        val waterUnitId: Int = R.string.setup_goal_ml_placeholder,
        val weightUnit: Int = R.string.profile_kg,
        val timeUnit: String = "24h",
        val widgetVolume: Int = 250,
        val loginSource: LoginSource?=null,
        val initialLanguage: LanguageModel = LanguageModel.ENGLISH,
        val selectedLanguage: LanguageModel = LanguageModel.ENGLISH,
        val showSelectLanguageBottomSheet: Boolean = false,
        val currentSelectLanguageSearchQuery: String = "",
        val currentLanguagesList: List<LanguageModel> = LanguageModel.entries,
        val isHealthConnectEnabled: Boolean = false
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
        data class ChangeLanguageBottomSheetVisibility(val visible: Boolean):Event
        data class SelectLanguage(val language: LanguageModel):Event
        data class ChangeSelectLanguageSearchQuery(val query: String):Event
        data class SetHealthConnectEnabled(val enabled: Boolean): Event
    }

    sealed interface Effect{
        data object GoToLogin:Effect
        data object GoToRegistration:Effect
        data class ShowToast(val message: String) :Effect
    }
}

