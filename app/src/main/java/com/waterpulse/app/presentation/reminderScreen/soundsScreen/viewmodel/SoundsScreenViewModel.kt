package com.waterpulse.app.presentation.reminderScreen.soundsScreen.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SoundsScreenViewModel @Inject constructor(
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
                copy(playingSoundIndex = event.index)
            }
        }
    }
    init {
        getData()
    }

    private fun getData(){
        viewModelScope.launch(Dispatchers.IO) {
            Log.e("GET_DATA","")
            val selectedSound = databaseRepository.getSound()
            selectedSound?.let {
                Log.e("GET_DATA2",it.toString())

                withContext(Dispatchers.Main) {
                    updateUiState { copy(selectedSound = it) }
                }
            }
        }
    }

    private fun selectSound(sound:Sound){
        Log.e("SELECT_SOUND", sound.toString())
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.saveSound(sound)
        }
        updateUiState { copy(selectedSound = sound) }
    }
}