package com.waterpulse.app.presentation.registration.enterName.viewmodel

import androidx.lifecycle.ViewModel
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EnterNameViewModel @Inject constructor(): ViewModel(),
    UnidirectionalViewModel<EnterNameContract.State, EnterNameContract.Event, EnterNameContract.Effect> by mvi(
        EnterNameContract.State(),
    ) {
    override fun event(event: EnterNameContract.Event) = when(event) {
        is EnterNameContract.Event.SetName -> {
            setName(name = event.name)
        }

        EnterNameContract.Event.SaveName -> {//TODO
         }
    }

    private fun setName(name: String){
        updateUiState { copy(currentName = name, buttonEnabled = name.length>=2) }
    }
}