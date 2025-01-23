package com.waterpulse.app.presentation.profileSettings.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import com.waterpulse.app.domain.repository.AuthenticationRepository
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
class ProfileSettingsViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val authenticationRepository: AuthenticationRepository,
) :
    ViewModel(),
    UnidirectionalViewModel<ProfileSettingsContract.State, ProfileSettingsContract.Event, ProfileSettingsContract.Effect> by mvi(
        ProfileSettingsContract.State(),
    ) {

    override fun event(event: ProfileSettingsContract.Event) = when (event) {
        ProfileSettingsContract.Event.ClearData -> {
            clearData()
        }

        ProfileSettingsContract.Event.DeleteAccount -> {
            deleteAccount()
        }

        is ProfileSettingsContract.Event.SetName -> {
            updateUiState {
                copy(
                    tempName = event.name,
                    changeUserNameSaveButtonEnabled = event.name.length >= 2
                )
            }
        }

        ProfileSettingsContract.Event.SaveName -> {
            saveName()
        }

        is ProfileSettingsContract.Event.LinkWithCredentials -> {
            linkWithCredentials(event.credential)
        }

        ProfileSettingsContract.Event.UnlinkFacebook -> {
            unlinkFacebook()
        }

        ProfileSettingsContract.Event.UnlinkGoogle -> {
            unlinkGoogle()
        }

        is ProfileSettingsContract.Event.ChangeClearDataBottomSheetVisibility -> {
            updateUiState { copy(showClearDataBottomSheet = event.visible) }
        }

        is ProfileSettingsContract.Event.ChangeDeleteAccountBottomSheetVisibility -> {
            updateUiState { copy(showDeleteAccountBottomSheet = event.visible) }
        }

        is ProfileSettingsContract.Event.ChangeUsernameDialogVisibility -> {
            updateUiState {
                copy(
                    showChangeUsernameDialog = event.visible,
                )
            }

        }

        ProfileSettingsContract.Event.DismissUsernameDialog -> {
            updateUiState {
                copy(
                    showChangeUsernameDialog = false,
                    tempName = state.value.currentName
                )
            }
        }
    }

    init {
        getName()
        checkProviders()
    }

    private fun clearData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                databaseRepository.deleteAllRecords()
                firebaseDatabaseRepository.deleteAllRecords()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun linkWithCredentials(credential: AuthCredential) {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                updateUiState { copy(isLoading = true) }
            }
                authenticationRepository.linkWithCredential(credential)
                checkProviders()

        }
    }

    private fun unlinkFacebook() {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main){
                updateUiState { copy(isLoading = true) }
            }
            if (authenticationRepository.isGoogleConnected() && authenticationRepository.isFacebookConnected()) {
                authenticationRepository.unlink(FacebookAuthProvider.PROVIDER_ID)
            } else if (authenticationRepository.isFacebookConnected() && !authenticationRepository.isGoogleConnected()) {
                emitSideEffect(ProfileSettingsContract.Effect.ShowToast("Can not unlink. You need to have more than 1 connected provider"))
            }
            checkProviders()
        }
    }

    private fun unlinkGoogle() {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main){
                updateUiState { copy(isLoading = true) }
            }
            if (authenticationRepository.isFacebookConnected() && authenticationRepository.isGoogleConnected()) {
                authenticationRepository.unlink(GoogleAuthProvider.PROVIDER_ID)
            } else if (!authenticationRepository.isFacebookConnected() && authenticationRepository.isGoogleConnected()) {
                emitSideEffect(ProfileSettingsContract.Effect.ShowToast("Can not unlink. You need to have more than 1 connected provider"))
            }
            checkProviders()
        }
    }

    private fun saveName() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            Log.e("SAVE_NAME", user.toString())
            user?.let {
                databaseRepository.updateUser(it.copy(username = state.value.tempName))
                firebaseDatabaseRepository.saveUserInfo(it.copy(username = state.value.tempName))
            }
            Log.e("SAVE_NAME2", user.toString())

            getName()
        }
    }


    private fun getName() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentName = databaseRepository.getUser()?.username
            Log.e("CURRENT_NAME", currentName.toString())
            currentName?.let {
                updateUiState { copy(currentName = currentName, tempName = currentName) }
            }
        }
    }

    private fun checkProviders() {
        updateUiState {
            copy(
                isGoogleConnected = authenticationRepository.isGoogleConnected(),
                isFacebookConnected = authenticationRepository.isFacebookConnected(),
                isLoading = false
            )
        }
    }

    private fun deleteAccount() {
        viewModelScope.launch {
            firebaseDatabaseRepository.deleteAllUserData()
            databaseRepository.clearLocalDB()
            sharedPreferencesRepository.setDefaultData()
            authenticationRepository.deleteAccount()
            emitSideEffect(ProfileSettingsContract.Effect.GoToLogin)
        }
    }


}