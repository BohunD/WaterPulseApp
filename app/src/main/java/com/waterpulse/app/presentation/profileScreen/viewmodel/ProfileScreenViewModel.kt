package com.waterpulse.app.presentation.profileScreen.viewmodel

import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.AppTheme
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileScreenViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel(),
    UnidirectionalViewModel<ProfileScreenContract.State, ProfileScreenContract.Event, ProfileScreenContract.Effect> by mvi(
        ProfileScreenContract.State(),
    ) {

    override fun event(event: ProfileScreenContract.Event) = when (event) {
        ProfileScreenContract.Event.GetInfoFromDb -> {
            getUserInfo()
        }

        is ProfileScreenContract.Event.EnableNotifications -> {
            updateUiState { copy(notificationsEnabled = event.enabled) }
        }

        is ProfileScreenContract.Event.ChangeAppTheme -> {
            changeAppTheme(event.appTheme)
        }

        is ProfileScreenContract.Event.ChangeAppThemeDialogVisibility -> {
            updateUiState { copy(showAppThemeDialog = event.visible) }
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
        viewModelScope.launch(Dispatchers.IO) {
            val userInfo = databaseRepository.getUser()
            val appSettings = databaseRepository.getAppSettings()
            val currentThemeCode = sharedPreferencesRepository.getAppTheme()
            val themeMode = when (currentThemeCode) {
                 AppCompatDelegate.MODE_NIGHT_NO ->AppTheme.LIGHT
                 AppCompatDelegate.MODE_NIGHT_YES -> AppTheme.DARK
                 AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> AppTheme.AUTO
                else -> {AppTheme.AUTO}
            }
            withContext(Dispatchers.IO) {
                updateUiState {
                    copy(
                        loggedIn = userInfo?.userType == UserType.AUTHORIZED, isLoading = false,
                        user = userInfo,
                        currentTheme = themeMode,
                        notificationsEnabled = appSettings?.notificationsEnabled ?: true
                    )
                }
            }

        }
    }


}