package com.waterpulse.app.presentation.onboarding.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseRepository: FirebaseDatabaseRepository,
    ) :
    ViewModel(),
    UnidirectionalViewModel<OnBoardingContract.State, OnBoardingContract.Event, OnBoardingContract.Effect> by mvi(
        OnBoardingContract.State(),
    ) {

    override fun event(event: OnBoardingContract.Event) = when(event) {
        OnBoardingContract.Event.CheckIfUserIsGuestOrLoggedIn -> {
            checkIfUserIsGuestOrLoggedIn()
        }

        OnBoardingContract.Event.HideLoader -> {
            updateUiState { copy(isLoading =false) }
        }
    }

    private fun checkIfUserIsGuestOrLoggedIn() {
        viewModelScope.launch {
            try {

                updateUiState{copy(isLoading = true)}
                val isLoggedIn = firebaseRepository.isUserLoggedIn()
                val user = databaseRepository.getUser()
                val isGuest = user?.userType == UserType.GUEST

                if (isLoggedIn) {
                    syncFirebaseRecordsWithLocalDatabase()
                }
                val appSettings = databaseRepository.getAppSettings()
                appSettings?.let { databaseRepository.addAppSettings(it) }?: saveAppSettingsToDb()
                updateUiState{copy(isGuestOrLoggedIn = isLoggedIn || isGuest)}

            }catch (e:Exception){
                e.printStackTrace()
            }
        }
    }

    private suspend fun saveAppSettingsToDb(){
        val appSettings = AppSettings(
            id = 1,
            notificationsEnabled = true,
            notificationsIntervalMillis = 0L,
            notificationsStart = "",
            notificationsEnd = "",
            customNotificationMessage = "Its time to drink water",
            customSoundUri = "",
        )
        databaseRepository.addAppSettings(appSettings)

    }


    private suspend fun syncFirebaseRecordsWithLocalDatabase() {
        try {
            updateUiState{copy(isLoading = true)}
            val firebaseRecords = firebaseRepository.getRecords()
            val user = firebaseRepository.getUserInfo()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            if (user != null) {
                databaseRepository.addUser(user)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}