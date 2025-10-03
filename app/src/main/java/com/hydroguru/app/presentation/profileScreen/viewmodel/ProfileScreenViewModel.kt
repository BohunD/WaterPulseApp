package com.hydroguru.app.presentation.profileScreen.viewmodel

import android.content.Context
import android.content.res.Resources
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.hydroguru.app.R
import com.hydroguru.app.data.ApplicationResources
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.analytics.AnalyticsManagerImpl
import com.hydroguru.app.data.healthconnect.HealthConnectUtils
import com.hydroguru.app.domain.models.AppSettings
import com.hydroguru.app.domain.models.AppTheme
import com.hydroguru.app.domain.models.Challenge
import com.hydroguru.app.domain.models.SharePlace
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.TimeFormat
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.UserType
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.domain.models.WeightMeasure
import com.hydroguru.app.domain.repository.AuthenticationRepository
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.welcomePage.LanguageModel
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ProfileScreenViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val authenticationRepository: AuthenticationRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val analyticsManager: AnalyticsManager,
    @ApplicationResources private val resources: Resources,
    @ApplicationContext private val context: Context,
) : ViewModel(),
    UnidirectionalViewModel<ProfileScreenContract.State, ProfileScreenContract.Event, ProfileScreenContract.Effect> by mvi(
        ProfileScreenContract.State(),
    ) {

    override fun event(event: ProfileScreenContract.Event) = when (event) {
        ProfileScreenContract.Event.GetInfoFromDb -> {
            getUserInfo()
        }

        is ProfileScreenContract.Event.EnableNotifications -> {
            enableNotifications(event.enabled)
        }

        is ProfileScreenContract.Event.ChangeAppTheme -> {
            changeAppTheme(event.appTheme)
        }

        is ProfileScreenContract.Event.ChangeAppThemeDialogVisibility -> {
            updateUiState { copy(showAppThemeDialog = event.visible) }
        }

        ProfileScreenContract.Event.ClearLocalData -> {
            clearLocalDb()
        }

        is ProfileScreenContract.Event.ChangeLoginDialogVisibility -> {
            updateUiState {
                copy(showLoginDialog = event.visible)
            }
        }

        is ProfileScreenContract.Event.SignIn -> {
            signIn(event.credential)
        }

        is ProfileScreenContract.Event.ChangeLogoutDialogVisibility -> {
            updateUiState {
                copy(showLogoutDialog = event.visible)
            }
        }

        is ProfileScreenContract.Event.ChangeRateUsDialogVisibility -> {
            updateUiState { copy(showRateUsDialog = event.visible) }
        }

        is ProfileScreenContract.Event.SelectRating -> {
            updateUiState { copy(selectedRating = event.rating) }
        }

        is ProfileScreenContract.Event.SetEmailSenderVisibility -> {
            updateUiState {
                copy(showEmailSender = event.visible)
            }
        }

        ProfileScreenContract.Event.LogShareAnalytics -> {
            analyticsManager.logShareClick(place = SharePlace.PROFILE)
        }

        is ProfileScreenContract.Event.SetLoginSource -> {
            updateUiState {
                copy(loginSource = event.source)
            }
        }

        is ProfileScreenContract.Event.LogPermissionGranted -> {
            analyticsManager.logPushPermission(event.granted)
        }

        is ProfileScreenContract.Event.ChangeLanguageBottomSheetVisibility -> {
            if (!event.visible) {
                updateUiState {
                    copy(currentSelectLanguageSearchQuery = "")
                }
                if (state.value.selectedLanguage == state.value.initialLanguage) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(state.value.selectedLanguage.languageCode))
                }
            }
            updateUiState {
                copy(showSelectLanguageBottomSheet = event.visible)
            }
        }

        is ProfileScreenContract.Event.SelectLanguage -> {
            updateUiState {
                copy(selectedLanguage = event.language)
            }
            sharedPreferencesRepository.saveLanguage(event.language)
        }

        is ProfileScreenContract.Event.ChangeSelectLanguageSearchQuery -> {

            changeSelectLanguageSearchQuery(event.query)

        }

        is ProfileScreenContract.Event.SetHealthConnectEnabled -> setHealthConnectEnabled(event.enabled)
    }

    private fun setHealthConnectEnabled(enabled: Boolean){
        viewModelScope.launch {
            if (enabled) {
                HealthConnectUtils.enableHealthConnect(context)
            }else{
                HealthConnectUtils.disableHealthConnect()
            }
            updateUiState{
                copy(isHealthConnectEnabled = HealthConnectUtils.isHealthConnectEnabled())
            }
        }
    }

    private fun changeSelectLanguageSearchQuery(query: String) {
        updateUiState {
            copy(
                currentSelectLanguageSearchQuery = query,
                currentLanguagesList = LanguageModel.entries.filter {
                    it.displayName.contains(query, ignoreCase = true)
                })
        }

    }

    private fun signIn(credential: AuthCredential) {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                updateUiState { copy(isLoading = true) }
            }
            try {
                val result = authenticationRepository.signInWithCredential(credential)
                val userEmail = result.getOrNull()?.email
                val creationDateMillis = result.getOrNull()?.metadata?.creationTimestamp.toString()

                if (result.isSuccess) {
                    state.value.loginSource?.let { analyticsManager.logLogin(it) }
                    val userInfo = firebaseDatabaseRepository.getUserInfo()
                    val userHasRecords =
                        (userInfo != null && userInfo.id != "")
                    if (userHasRecords) {
                        syncFirebaseWithLocalDB(userInfo!!)
                    } else {
                        saveUserToDB(UserType.AUTHORIZED, creationDateMillis, userEmail)
                        this.cancel()
                    }
                } else {
                    emitSideEffect(ProfileScreenContract.Effect.ShowToast("Something went wrong..."))
                }
                getUserInfo()
                Log.e("SIGN_IN", "SUCCESS")

            } catch (e: Exception) {
                Log.e("SIGN_IN_ERROR", e.message.toString())
            } finally {
                updateUiState { copy(showLoginDialog = false, isLoading = false) }
            }
        }
    }

    private suspend fun syncFirebaseWithLocalDB(user: User) {
        try {
            val firebaseRecords = firebaseDatabaseRepository.getRecords()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            databaseRepository.addUser(user)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveUserToDB(
        userType: UserType,
        accountCreatedDateTime: String? = null,
        userEmail: String? = null,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            var user = databaseRepository.getUser()
            if (user == null) {
                user = User(
                    id = "1",
                    username = "",
                    photoUrl = "",
                    email = userEmail ?: "",
                    age = 0,
                    weight = 0,
                    userType = userType,
                    subscriptionType = SubscriptionType.FREE,
                    accountCreatedDateTime = accountCreatedDateTime ?: "",
                    accountUpdatedDateTime = "",
                    currentChallenge = Challenge(null, null, null, null),
                    completedChallenges = listOf()
                )
                databaseRepository.addUser(user)
            } else {
                databaseRepository.updateUser(user.copy(userType = UserType.AUTHORIZED))
            }
        }
    }

    private suspend fun clearAppSettings() {
        val appSettings = AppSettings(
            id = 1,
            notificationsEnabled = false,
            notificationsIntervalMillis = 3600000L,
            notificationsStart = "08:00",
            notificationsEnd = "22:00",
            customNotificationMessage = "It’s time to drink water",
            selectedSoundJson = "",
            customSoundsJsonList = ""
        )

        databaseRepository.addAppSettings(appSettings)
    }

    private fun clearLocalDb() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                databaseRepository.clearLocalDB()
                sharedPreferencesRepository.clearData()
                clearAppSettings()
                authenticationRepository.logOut()
                emitSideEffect(ProfileScreenContract.Effect.GoToLogin)
            } catch (e: Exception) {
                Log.e("CLEAR DB", "ERROR: ${e.message}")
            }

        }
    }

    private fun enableNotifications(enabled: Boolean) {
        updateUiState { copy(notificationsEnabled = enabled) }
        viewModelScope.launch {
            state.value.currentAppSettings?.let {
                databaseRepository.addAppSettings(it.copy(notificationsEnabled = enabled))
            }
        }
    }

    private fun changeAppTheme(newTheme: AppTheme) {
        val mode = when (newTheme) {
            AppTheme.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            AppTheme.DARK -> AppCompatDelegate.MODE_NIGHT_YES
            AppTheme.AUTO -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        sharedPreferencesRepository.saveAppTheme(mode)
        updateUiState { copy(currentTheme = newTheme) }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun getUserInfo() {
        Log.d("LOCALE:", AppCompatDelegate.getApplicationLocales().toString())
        viewModelScope.launch(Dispatchers.IO) {
            val language = sharedPreferencesRepository.getLanguage()
            val userInfo = databaseRepository.getUser()
            val dailyGoal = databaseRepository.getDailyGoalForDate(LocalDate.now())
            val appSettings = databaseRepository.getAppSettings()
            val currentThemeCode = sharedPreferencesRepository.getAppTheme()
            val themeMode = when (currentThemeCode) {
                AppCompatDelegate.MODE_NIGHT_NO -> AppTheme.LIGHT
                AppCompatDelegate.MODE_NIGHT_YES -> AppTheme.DARK
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> AppTheme.AUTO
                else -> {
                    AppTheme.AUTO
                }
            }
            val widgetVolume =
                if (userInfo?.waterMeasure == WaterMeasure.OUNCES.name) UnitConverter.millilitersToOunces(
                    sharedPreferencesRepository.getWidgetVolume()
                ) else sharedPreferencesRepository.getWidgetVolume()
            updateUiState {
                copy(
                    loggedIn = userInfo?.userType == UserType.AUTHORIZED,
                    user = userInfo,
                    dailyGoal = dailyGoal,
                    currentTheme = themeMode,
                    currentAppSettings = appSettings,
                    notificationsEnabled = appSettings?.notificationsEnabled ?: true,
                    waterMeasureName = userInfo?.waterMeasure ?: WaterMeasure.LITERS.name,
                    waterUnitId = if (userInfo?.waterMeasure == WaterMeasure.OUNCES.name)
                        R.string.setup_goal_oz_placeholder
                     else
                        R.string.setup_goal_ml_placeholder
                    ,
                    weightUnit = if (userInfo?.weightMeasure == WeightMeasure.POUNDS.name)
                        R.string.profile_lbs
                     else R.string.profile_kg,
                    timeUnit = if (userInfo?.timeFormat == TimeFormat.TWELVE.name) {
                        "12"
                    } else {
                        "24"
                    } + resources.getString(R.string.reminder_hour_abbreviated),
                    widgetVolume = widgetVolume,
                    selectedLanguage = language,
                    initialLanguage = language,
                    isHealthConnectEnabled = HealthConnectUtils.isHealthConnectEnabled()
                )
            }

        }
    }


}