package com.waterpulse.app.presentation.aboutApp.viewmodel

import androidx.lifecycle.ViewModel

import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AboutAppViewModel @Inject constructor() : ViewModel(),
    UnidirectionalViewModel<AboutAppContract.State, AboutAppContract.Event, AboutAppContract.Effect> by mvi(
        AboutAppContract.State(),
    ) {

    override fun event(event: AboutAppContract.Event) = when(event){
        is AboutAppContract.Event.SetEmailSenderVisibility -> {
            updateUiState { copy(showEmailSender = event.visible) }
        }
    }
}