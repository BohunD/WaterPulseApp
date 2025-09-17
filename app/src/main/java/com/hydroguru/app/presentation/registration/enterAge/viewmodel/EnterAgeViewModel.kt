package com.hydroguru.app.presentation.registration.enterAge.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val AGE_MIN_VALUE = 13

private const val AGE_MAX_VALUE = 99

@HiltViewModel
class EnterAgeViewModel @Inject constructor(private val databaseRepository: DatabaseRepository) : ViewModel(),
    UnidirectionalViewModel<EnterAgeContract.State, EnterAgeContract.Event, EnterAgeContract.Effect> by mvi(
        EnterAgeContract.State(),
    ) {
    override fun event(event: EnterAgeContract.Event) = when (event) {
        EnterAgeContract.Event.SaveAge -> {
            saveAge()
        }

        is EnterAgeContract.Event.SetAge -> setAge(event.age)
        EnterAgeContract.Event.DecrementAge -> {
            decrementAge()
        }

        EnterAgeContract.Event.IncrementAge -> {
            incrementAge()
        }

        EnterAgeContract.Event.OnDontWantToAnswerClick -> {
            updateUiState { copy(currentAge = "25") }
            saveAge(25)
        }
    }

    init {
        getAgeFromDB()
    }

    private fun getAgeFromDB(){
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            withContext(Dispatchers.Main){
                if (user != null && user.age!=0) {
                    updateUiState { copy(currentAge = user.age.toString()) }
                }
            }
        }
    }

    private fun saveAge(age: Int?=null){
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            user?.let {
                databaseRepository.addUser(user.copy(age = age?:state.value.currentAge.toInt()))
            }
        }
    }

    private fun incrementAge() {
        try {
            if (state.value.currentAge != AGE_MAX_VALUE.toString()) {
                if (state.value.currentAge.isEmpty()) {
                    updateUiState { copy(currentAge = AGE_MIN_VALUE.toString()) }
                } else {
                    updateUiState { copy(currentAge = (currentAge.toInt() + 1).toString()) }
                }
                updateUiState { copy(buttonEnabled = state.value.currentAge.toInt() in AGE_MIN_VALUE..AGE_MAX_VALUE) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decrementAge() {
        try {
            if (state.value.currentAge.isNotEmpty() && state.value.currentAge.length > 1 && state.value.currentAge != AGE_MIN_VALUE.toString()) {
                updateUiState {
                    copy(
                        currentAge = (currentAge.toInt() - 1).toString(),
                        buttonEnabled = state.value.currentAge.toInt() in AGE_MIN_VALUE..AGE_MAX_VALUE,
                        bodyText = if(state.value.currentAge.toInt() <13 ) "You must be at least 13 years old to use this app" else "This helps us calculate your optimal hydration goal"

                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setAge(age: String) {
        if (age.isEmpty()) {
            updateUiState { copy(currentAge = age, buttonEnabled = false) }
        } else {
            if (age.length <= 2) {
                val isNumber = age.toIntOrNull()
                updateUiState {
                    if (isNumber != null) {
                        copy(
                            currentAge = age,
                            buttonEnabled = isNumber in AGE_MIN_VALUE..AGE_MAX_VALUE,
                            bodyText = if(isNumber <13 ) "You must be at least 13 years old to use this app" else "This helps us calculate your optimal hydration goal"
                        )
                    } else {
                        copy(buttonEnabled = false)
                    }
                }
            }
        }

    }

}