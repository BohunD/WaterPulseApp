package com.hydroguru.app.presentation.splashScreen.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.analytics.RemoteConfigManager
import com.hydroguru.app.domain.models.AdScreenLocation
import com.hydroguru.app.domain.models.AppSettings
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.UserType
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class SplashScreenViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseRepository: FirebaseDatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val analyticsManager: AnalyticsManager,
    private val remoteConfigManager: RemoteConfigManager
) :
    ViewModel(),
    UnidirectionalViewModel<SplashScreenContract.State, SplashScreenContract.Event, SplashScreenContract.Effect> by mvi(
        SplashScreenContract.State(),
    ) {

    override fun event(event: SplashScreenContract.Event) = when (event) {
        SplashScreenContract.Event.CheckIfUserIsGuestOrLoggedIn -> {
            checkIfUserIsGuestOrLoggedIn()
        }

        SplashScreenContract.Event.HideLoader -> {
            updateUiState { copy(isLoading = false) }
        }

        is SplashScreenContract.Event.EnableNotifications -> enableNotifications(event.enabled)
        SplashScreenContract.Event.CheckIfUserHasAllData -> {
            checkUserHasAllData()
        }

        is SplashScreenContract.Event.SetWelcomeAdShowed -> {
            updateUiState { copy(welcomeAdShowed = event.showed) }
        }

    }

    init {
        logStartSession()
        try {
            remoteConfigManager.fetchRemoteConfig()
            val showAdsLocations = remoteConfigManager.getAdsShowLocations()
            updateUiState {
                copy(showAd = showAdsLocations.contains(AdScreenLocation.SplashScreen.key))
            }
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    private fun logStartSession(){
        viewModelScope.launch {
            val challengeActive = databaseRepository.getUser()?.currentChallenge?.startDateTime!=null
            analyticsManager.logStartSession(challengeActive)
        }
    }

    private fun enableNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val appSettings = databaseRepository.getAppSettings()
            appSettings?.let { databaseRepository.addAppSettings(it.copy(notificationsEnabled = enabled)) }
        }
    }

    private fun checkIfUserIsGuestOrLoggedIn() {
        viewModelScope.launch {
            try {
                //val welcomePageShowed = sharedPreferencesRepository.getWelcomePageShowed()
                updateUiState { copy(isLoading = true) }
                val isLoggedIn = firebaseRepository.isUserLoggedIn()
                val user = databaseRepository.getUser()
                val isProUser = user?.subscriptionType == SubscriptionType.PAID
                val isGuest = user?.userType == UserType.GUEST

                if (isLoggedIn) {
                    syncFirebaseRecordsWithLocalDatabase()
                } else {
                    if (databaseRepository.getAppSettings() == null) {
                        saveAppSettingsToDb()
                        /*if(welcomePageShowed)
                            emitSideEffect(SplashScreenContract.Effect.OpenOnboardingScreen)
                        else{*/
                        emitSideEffect(SplashScreenContract.Effect.OpenWelcomePageScreen)
                        sharedPreferencesRepository.setWelcomePageShowed(true)
                        //}

                    }
                }
                if (user != null || isLoggedIn) {
                    val notificationsEnabled =
                        databaseRepository.getAppSettings()?.notificationsEnabled
                    if (notificationsEnabled == true)
                        emitSideEffect(SplashScreenContract.Effect.RequestPermission)
                    else {
                        checkUserHasAllData()
                    }
                } else {
                    saveAppSettingsToDb()
                    /*if(welcomePageShowed)
                        emitSideEffect(SplashScreenContract.Effect.OpenOnboardingScreen)
                    else{*/
                    emitSideEffect(SplashScreenContract.Effect.OpenWelcomePageScreen)
                    sharedPreferencesRepository.setWelcomePageShowed(true)
                    //}
                    updateUiState { copy(permissionChecked = true) }

                }
                updateUiState {
                    copy(
                        isGuestOrLoggedIn = isLoggedIn || isGuest,
                        notificationsEnabled = notificationsEnabled,
                        isProUser = isProUser
                    )
                }
                Log.e("LOADING111", "checkIfUserIsGuestOrLoggedIn is over")

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("LOADING111", "checkIfUserIsGuestOrLoggedIn error: ${e.message}")
            }
        }
    }

    private fun checkUserHasAllData() {
        Log.e("SIDE_EFFECT_SPLASH", "checkUserHasAllData")

        updateUiState {
            copy(permissionChecked = true)
        }
        viewModelScope.launch {
            if (databaseRepository.getUser()?.weightMeasure == null || databaseRepository.getUser()?.waterMeasure == null || databaseRepository.getUser()?.timeFormat == null) {
                emitSideEffect(SplashScreenContract.Effect.OpenSelectMetricsScreen)
            }
            else if (databaseRepository.getUser()?.username.isNullOrEmpty()) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterNameScreen)
            } else if (databaseRepository.getUser()?.age == null || databaseRepository.getUser()?.age == 0) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterAgeScreen)
            } else if (databaseRepository.getUser()?.weight == null || databaseRepository.getUser()?.weight == 0) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterWeightScreen)
            } else if (databaseRepository.getUser()?.dailyGoal == null || databaseRepository.getUser()?.dailyGoal == 0) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterDailyGoalScreen)
            } else {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenHomeScreen)
            }
        }
    }

    private suspend fun saveAppSettingsToDb() {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        val formattedDateTime = LocalDateTime.now().format(formatter).toString()
        sharedPreferencesRepository.saveInstallDateTime(formattedDateTime)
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


    private suspend fun syncFirebaseRecordsWithLocalDatabase() {
        try {
            Log.d("SYNC", "Start syncing Firebase data")
            updateUiState { copy(isLoading = true) }

            val firebaseRecords = withTimeoutOrNull(5000) {
                firebaseRepository.getRecords()
            } ?: run {
                Log.d("SYNC", "Timeout or failed to load records")
                return
            }

            val user = withTimeoutOrNull(5000) {
                firebaseRepository.getUserInfo()
            } ?: run {
                Log.d("SYNC", "Timeout or failed to load user info")
                return
            }

            val settings = withTimeoutOrNull(5000) {
                firebaseRepository.getAppSettings()
            } ?: run {
                Log.d("SYNC", "Timeout or failed to load settings")
                null
            }

            if (settings == null && databaseRepository.getAppSettings() == null) {
                Log.d("SYNC", "Saving default settings")
                saveAppSettingsToDb()
            }

            Log.d("SYNC", "Adding ${firebaseRecords.size} records to DB")
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }

            if (user != null) {
                Log.d("SYNC", "Saving user to DB")
                databaseRepository.addUser(user)
            }

            val isProUser = user.subscriptionType == SubscriptionType.PAID
            if (state.value.isProUser == false && isProUser) {
                updateUiState { copy(isProUser = true) }
                Log.e("SYNC", "User upgraded to PRO")
            }

            Log.d("SYNC", "Sync completed")

        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("SYNC", "Unexpected error: ${e.message}")
        }

    }


}