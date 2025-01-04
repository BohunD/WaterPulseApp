package com.waterpulse.app.presentation.reminderScreen.soundsScreen.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.ReminderRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SoundsScreenViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val databaseRepository: DatabaseRepository,
) : ViewModel(),
    UnidirectionalViewModel<SoundsScreenContract.State, SoundsScreenContract.Event, SoundsScreenContract.Effect> by mvi(
        SoundsScreenContract.State(),
    ) {
    override fun event(event: SoundsScreenContract.Event) = when(event) {
        is SoundsScreenContract.Event.SelectSound -> {
            selectSound(event.sound)
        }


        is SoundsScreenContract.Event.SetPlayingSoundIndex -> {
            updateUiState {
                copy(playingSoundIndex = event.index, playingSoundName = event.name)
            }
        }

        is SoundsScreenContract.Event.UploadCustomSound -> {
            uploadCustomSound(name = event.name, uri = event.uri)
        }

        SoundsScreenContract.Event.GetData -> getData()
    }


    private fun uploadCustomSound( name: String, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val customSound = Sound(name = name, uri = uri.toString())
                databaseRepository.addCustomSoundToList(customSound)

                val updatedList = databaseRepository.getCustomSoundsList()
                withContext(Dispatchers.Main) {
                    updateUiState { copy(customSoundsList = updatedList) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    private fun getData(){
        viewModelScope.launch(Dispatchers.IO) {
            val selectedSound = databaseRepository.getSound()?: state.value.selectedSound
            val customSounds = databaseRepository.getCustomSoundsList()

                withContext(Dispatchers.Main) {
                    updateUiState { copy(selectedSound = selectedSound, customSoundsList = customSounds) }
                }

        }
    }

    private fun selectSound(sound:Sound){
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.saveSound(sound)
        }
        updateUiState { copy(selectedSound = sound) }
        resetNotifications()
    }

    private fun resetNotifications() {
        reminderRepository.cancelNotifications()
        val selectedSound = state.value.selectedSound
        val soundUri =
            if (!selectedSound.uri.isNullOrEmpty()) selectedSound.uri else if (selectedSound?.resId != null) selectedSound.resId.toString() else ""
        viewModelScope.launch {
            val appSettings = databaseRepository.getAppSettings()
            appSettings?.let {
                with(it) {
                    if (notificationsStart.isNotEmpty() && notificationsEnd.isNotEmpty() && notificationsIntervalMillis != 0L) {
                        reminderRepository.scheduleNotifications(
                            startTime = notificationsStart,
                            endTime = notificationsEnd,
                            intervalMillis = notificationsIntervalMillis,
                            customMessage = customNotificationMessage,
                            soundUri = soundUri,
                        )
                    }
                }
            }
        }
    }
}