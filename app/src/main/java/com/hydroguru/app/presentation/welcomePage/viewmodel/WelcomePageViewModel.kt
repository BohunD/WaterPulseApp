package com.hydroguru.app.presentation.welcomePage.viewmodel

import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.domain.models.Challenge
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.UserType
import com.hydroguru.app.domain.repository.AuthenticationRepository
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.login.viewmodel.LoginContract
import com.hydroguru.app.presentation.welcomePage.LanguageModel
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomePageViewModel @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val analyticsManager: AnalyticsManager,
    private val sharedPreferencesRepository: SharedPreferencesRepository
) : ViewModel(),
    UnidirectionalViewModel<WelcomePageContract.State, WelcomePageContract.Event, WelcomePageContract.Effect> by mvi(
        WelcomePageContract.State()
    ) {

    override fun event(event: WelcomePageContract.Event) = when (event) {
        is WelcomePageContract.Event.LogInWithCredential -> signIn(credential = event.credential)

        is WelcomePageContract.Event.SetIsLoading -> {
            updateUiState { copy(isLoading = event.isLoading) }
        }

        is WelcomePageContract.Event.SetLoginSource -> {
            updateUiState { copy(loginSource = event.source) }
        }

        is WelcomePageContract.Event.ChangeLanguageBottomSheetVisibility -> {
            if (!event.visible) {
                updateUiState {
                    copy(currentSelectLanguageSearchQuery = "")
                }
                if(state.value.initialLanguage != state.value.selectedLanguage){
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(state.value.selectedLanguage.languageCode))
                }
            }
            updateUiState {
                copy(showSelectLanguageBottomSheet = event.visible)
            }
        }

        is WelcomePageContract.Event.SelectLanguage -> {
            updateUiState {
                copy(selectedLanguage = event.language)
            }
            sharedPreferencesRepository.saveLanguage(event.language)

        }

        is WelcomePageContract.Event.ChangeSelectLanguageSearchQuery -> {

           changeSelectLanguageSearchQuery(event.query)

        }
    }

    init {
        val language = sharedPreferencesRepository.getLanguage()
        updateUiState {
            copy(initialLanguage = language, selectedLanguage = language)
        }
    }

    private fun changeSelectLanguageSearchQuery(query: String){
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
            updateUiState { copy(isLoading = true) }
            val result = authenticationRepository.signInWithCredential(credential)

            if (result.isSuccess) {
                state.value.loginSource?.let { analyticsManager.logLogin(it) }
                val userInfo = firebaseDatabaseRepository.getUserInfo()
                val userHasRecords =
                    (userInfo != null && userInfo.id != "")
                if (userHasRecords) {
                    syncFirebaseWithLocalDB(userInfo!!)
                    emitSideEffect(WelcomePageContract.Effect.OpenHomeScreen)
                } else {
                    emitSideEffect(WelcomePageContract.Effect.OpenSelectOnboardingTypeScreen)
                }
                updateUiState { copy(isLoading = false) }

            } else {

                emitSideEffect(WelcomePageContract.Effect.OpenSelectOnboardingTypeScreen)
                updateUiState { copy(isLoading = false) }

            }
        }
    }

    private suspend fun syncFirebaseWithLocalDB(user: User) {
        try {
            val appSettings = firebaseDatabaseRepository.getAppSettings()
            val firebaseRecords = firebaseDatabaseRepository.getRecords()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            databaseRepository.addUser(user)
            appSettings?.let {
                databaseRepository.addAppSettings(it)
                Log.d("CUSTOM_ADD_APP_SETTINGS", "LOGIN SYNC")

            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}