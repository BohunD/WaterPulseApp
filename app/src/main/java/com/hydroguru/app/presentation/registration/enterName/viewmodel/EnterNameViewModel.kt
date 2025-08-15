package com.hydroguru.app.presentation.registration.enterName.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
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

        EnterNameContract.Event.OnSetupLaterClick -> {
            val randomName = generateTempUsername()
            updateUiState{
                copy(currentName = randomName)
            }
            saveName(randomName)
        }
    }

    fun generateTempUsername(): String {
        val adjectives = listOf("Brisk", "Fresh", "Sunny", "Swift", "Cool", "Mighty")
        val nouns = listOf("Wave", "Stream", "River", "Splash", "Drop", "Fountain")
        val adj = adjectives.random()
        val noun = nouns.random()
        val number = (100..999).random()
        return "$adj$noun$number"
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

    private fun saveName(name: String?=null) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            user?.let {
                databaseRepository.addUser(user.copy(username = name?:state.value.currentName))
            }?:
                databaseRepository.addUser(User(username =  name?:state.value.currentName))

        }
    }

    private fun setName(name: String) {
        updateUiState { copy(currentName = name, buttonEnabled = name.length >= 2) }
    }
}