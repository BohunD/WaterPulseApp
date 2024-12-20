package com.waterpulse.app.presentation.registration.enterWeight.viewmodel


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

private const val WEIGHT_MIN_VALUE = 30

private const val WEIGHT_MAX_VALUE = 255

private const val WEIGHT_MAX_LENGTH = 3

@HiltViewModel
class EnterWeightViewModel @Inject constructor(private val databaseRepository: DatabaseRepository) : ViewModel(),
    UnidirectionalViewModel<EnterWeightContract.State, EnterWeightContract.Event, EnterWeightContract.Effect> by mvi(
        EnterWeightContract.State(),
    ) {
    override fun event(event: EnterWeightContract.Event) = when (event) {
        EnterWeightContract.Event.SaveWeight -> {
            saveWeight()
        }

        is EnterWeightContract.Event.SetWeight -> setWeight(event.age)
        EnterWeightContract.Event.DecrementWeight -> {
            decrementWeight()
        }

        EnterWeightContract.Event.IncrementWeight -> {
            incrementWeight()
        }

        is EnterWeightContract.Event.ChangeDialogVisibility -> {
            updateUiState { copy(showDialog = event.visible) }
        }
    }

    init {
        getWeightFromDB()
    }

    private fun getWeightFromDB(){
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            withContext(Dispatchers.Main){
                if (user != null && user.weight!=0) {
                    updateUiState { copy(currentWeight = user.weight.toString()) }
                }
            }
        }
    }

    private fun saveWeight(){
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            user?.let {
                databaseRepository.addUser(user.copy(weight = state.value.currentWeight.toInt()))
            }
        }
    }


    private fun incrementWeight() {
        try {
            if (state.value.currentWeight != WEIGHT_MAX_VALUE.toString()) {
                if (state.value.currentWeight.isEmpty()) {
                    updateUiState { copy(currentWeight = WEIGHT_MIN_VALUE.toString()) }
                } else {
                    updateUiState { copy(currentWeight = (currentWeight.toInt() + 1).toString()) }
                }
                updateUiState { copy(buttonEnabled = state.value.currentWeight.toInt() in WEIGHT_MIN_VALUE..WEIGHT_MAX_VALUE) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decrementWeight() {
        try {
            if (state.value.currentWeight.isNotEmpty() && state.value.currentWeight.length > 1 && state.value.currentWeight != WEIGHT_MIN_VALUE.toString()) {
                updateUiState {
                    copy(
                        currentWeight = (currentWeight.toInt() - 1).toString(),
                        buttonEnabled = state.value.currentWeight.toInt() in WEIGHT_MIN_VALUE..WEIGHT_MAX_VALUE
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setWeight(age: String) {
        if (age.isEmpty()) {
            updateUiState { copy(currentWeight = age, buttonEnabled = false) }
        } else {
            if (age.length <= WEIGHT_MAX_LENGTH) {
                val isNumber = age.toIntOrNull()
                updateUiState {
                    if (isNumber != null) {
                        copy(
                            currentWeight = age,
                            buttonEnabled = isNumber in WEIGHT_MIN_VALUE..WEIGHT_MAX_VALUE
                        )
                    } else {
                        copy(buttonEnabled = false)
                    }
                }
            }
        }

    }

}