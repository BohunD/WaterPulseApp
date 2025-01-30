package com.waterpulse.app.presentation.splashScreen.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashScreenViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseRepository: FirebaseDatabaseRepository,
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

    private fun enableNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val appSettings = databaseRepository.getAppSettings()
            appSettings?.let { databaseRepository.addAppSettings(it.copy(notificationsEnabled = enabled)) }
        }
    }

    private fun checkIfUserIsGuestOrLoggedIn() {
        viewModelScope.launch {
            try {

                updateUiState { copy(isLoading = true) }
                val isLoggedIn = firebaseRepository.isUserLoggedIn()
                val user = databaseRepository.getUser()
                val isProUser = user?.subscriptionType == SubscriptionType.PAID || user?.subscriptionType == SubscriptionType.TRIAL
                val isGuest = user?.userType == UserType.GUEST

                if (isLoggedIn) {
                    syncFirebaseRecordsWithLocalDatabase()
                } else {
                    if (databaseRepository.getAppSettings() == null) {
                        saveAppSettingsToDb()
                        emitSideEffect(SplashScreenContract.Effect.OpenOnboardingScreen)
                    }
                }
                if (user != null || isLoggedIn) {
                    Log.e("SIDE_EFFECT_SPLASH1", "user != null || isLoggedIn")

                    val notificationsEnabled = databaseRepository.getAppSettings()?.notificationsEnabled
                    if(notificationsEnabled == true)
                        emitSideEffect(SplashScreenContract.Effect.RequestPermission)
                    else{
                        checkUserHasAllData()
                    }
                }else{
                    saveAppSettingsToDb()
                    emitSideEffect(SplashScreenContract.Effect.OpenOnboardingScreen)
                    updateUiState { copy(permissionChecked = true) }

                }
                updateUiState { copy(isGuestOrLoggedIn = isLoggedIn || isGuest, notificationsEnabled = notificationsEnabled, isProUser = isProUser) }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun checkUserHasAllData() {
        Log.e("SIDE_EFFECT_SPLASH", "checkUserHasAllData")

        updateUiState {
            copy(permissionChecked =  true)
        }
        viewModelScope.launch {
            if (databaseRepository.getUser()?.username.isNullOrEmpty()) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterNameScreen)
            } else if (databaseRepository.getUser()?.age == null || databaseRepository.getUser()?.age == 0) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterAgeScreen)
            } else if (databaseRepository.getUser()?.weight == null || databaseRepository.getUser()?.weight == 0) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterWeightScreen)
            } else if (databaseRepository.getUser()?.dailyGoal == null || databaseRepository.getUser()?.dailyGoal == 0) {
                emitSideEffect(effect = SplashScreenContract.Effect.OpenEnterDailyGoalScreen)
            } else {
                Log.e("SIDE_EFFECT_SPLASH", "OpenHomeScreen")
                emitSideEffect(effect = SplashScreenContract.Effect.OpenHomeScreen)

            }
        }
    }

    private suspend fun saveAppSettingsToDb() {
        val appSettings = AppSettings(
            id = 1,
            notificationsEnabled = false,
            notificationsIntervalMillis = 3600000L,
            notificationsStart = "08:00",
            notificationsEnd = "22:00",
            customNotificationMessage = "Its time to drink water",
            selectedSoundJson = "",
            customSoundsJsonList = ""
        )
        databaseRepository.addAppSettings(appSettings)

    }


    private suspend fun syncFirebaseRecordsWithLocalDatabase() {
        try {
            updateUiState { copy(isLoading = true) }
            val firebaseRecords = firebaseRepository.getRecords()
            val user = firebaseRepository.getUserInfo()
            val isProUser = user?.subscriptionType == SubscriptionType.PAID || user?.subscriptionType == SubscriptionType.TRIAL
            val settings = firebaseRepository.getAppSettings()
            if (settings == null && databaseRepository.getAppSettings() == null)
                saveAppSettingsToDb()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            if (user != null) {
                databaseRepository.addUser(user)
            }
            if(state.value.isProUser==false && isProUser){
                updateUiState { copy(isProUser = true) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



}