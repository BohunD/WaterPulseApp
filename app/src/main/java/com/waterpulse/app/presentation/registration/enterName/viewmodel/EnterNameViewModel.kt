package com.waterpulse.app.presentation.registration.enterName.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class EnterNameViewModel @Inject constructor(private val databaseRepository: DatabaseRepository) :
    ViewModel(),
    UnidirectionalViewModel<EnterNameContract.State, EnterNameContract.Event, EnterNameContract.Effect> by mvi(
        EnterNameContract.State(),
    ) {
    override fun event(event: EnterNameContract.Event) = when (event) {
        is EnterNameContract.Event.SetName -> {
            setName(name = event.name)
        }

        EnterNameContract.Event.SaveName -> {
            saveName()
        }

        is EnterNameContract.Event.SetUserType -> {
            updateUiState { copy(userType = userType) }
        }
    }
    init {
        getNameFromDB()
    }

    private fun getNameFromDB(){
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            withContext(Dispatchers.Main){
                if (user != null) {
                    updateUiState { copy(currentName = user.username, buttonEnabled = user.username.isNotEmpty()) }
                }
            }
        }
    }

    private fun saveName() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            user?.let {
                databaseRepository.addUser(user.copy(username = state.value.currentName))
            }
        }
    }

    private fun setName(name: String) {
        updateUiState { copy(currentName = name, buttonEnabled = name.length >= 2) }
    }
}