package com.hydroguru.app.presentation.registration.enterWeight.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.data.analytics.RemoteConfigManager
import com.hydroguru.app.domain.models.AdScreenLocation
import com.hydroguru.app.domain.models.WeightMeasure
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val WEIGHT_MIN_VALUE_KG = 30

private const val WEIGHT_MAX_VALUE_KG = 255

private const val WEIGHT_MAX_LENGTH = 3

@HiltViewModel
class EnterWeightViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val remoteConfigManager: RemoteConfigManager,
) : ViewModel(),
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

        EnterWeightContract.Event.SwitchWeightMeasure -> {
           switchWeightMeasure()
        }
    }

    init {
        getWeightFromDB()
        getShowAd()
    }

    private fun switchWeightMeasure(){
        if (state.value.weightMeasureName == WeightMeasure.POUNDS.name) {
            updateUiState {
                copy(
                    weightMeasureName = WeightMeasure.KILOGRAMS.name, weightUnit = "kg", currentWeight = UnitConverter.poundsToKg(state.value.currentWeight.toInt()).toString()
                )
            }
        }else{
            updateUiState {
                copy(
                    weightMeasureName = WeightMeasure.POUNDS.name, weightUnit = "lb", currentWeight = UnitConverter.kgToPounds(state.value.currentWeight.toInt()).toString()
                )
            }
        }
    }

    private fun getShowAd() {
        val adsShowLocations = remoteConfigManager.getAdsShowLocations()
        updateUiState { copy(showAd = adsShowLocations.contains(AdScreenLocation.EnterWeightScreen.key)) }
    }

    private fun getWeightFromDB() {

        viewModelScope.launch(Dispatchers.IO) {
            val weightMeasure = WeightMeasure.valueOf(
                databaseRepository.getUser()?.weightMeasure ?: WeightMeasure.KILOGRAMS.name
            )
            updateUiState { copy(weightMeasureName = weightMeasure.name, initialWeightMeasureName = weightMeasure.name) }
            var weightMinValue = WEIGHT_MIN_VALUE_KG
            var weightMaxValue = WEIGHT_MAX_VALUE_KG
            if (weightMeasure == WeightMeasure.POUNDS) {
                weightMinValue = UnitConverter.kgToPounds(WEIGHT_MIN_VALUE_KG)
                weightMaxValue = UnitConverter.kgToPounds(WEIGHT_MAX_VALUE_KG)
                updateUiState {
                    copy(
                        weightUnit = "lb",
                        weightMinValue = weightMinValue,
                        weightMaxValue = weightMaxValue,
                        currentWeight = "130"
                    )
                }

            }
            val user = databaseRepository.getUser()
            withContext(Dispatchers.Main) {
                if (user != null && user.weight != 0) {
                    updateUiState { copy(currentWeight = user.weight.toString()) }
                }
            }
        }
    }

    private fun saveWeight() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            user?.let {
                val weight = if (state.value.weightMeasureName == WeightMeasure.KILOGRAMS.name) {
                    state.value.currentWeight.toInt()
                } else {
                    UnitConverter.poundsToKg(state.value.currentWeight.toInt())
                }
                databaseRepository.addUser(user.copy(weight = weight, weightMeasure = state.value.weightMeasureName))
            }
        }
    }


    private fun incrementWeight() {

        try {
            if (state.value.currentWeight != state.value.weightMaxValue.toString()) {
                if (state.value.currentWeight.isEmpty()) {
                    updateUiState { copy(currentWeight = weightMinValue.toString()) }
                } else {
                    updateUiState { copy(currentWeight = (currentWeight.toInt() + 1).toString()) }
                }
                updateUiState { copy(buttonEnabled = state.value.currentWeight.toInt() in state.value.weightMinValue..state.value.weightMaxValue) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decrementWeight() {
        try {
            if (state.value.currentWeight.isNotEmpty() && state.value.currentWeight.length > 1 && state.value.currentWeight != state.value.weightMinValue.toString()) {
                updateUiState {
                    copy(
                        currentWeight = (currentWeight.toInt() - 1).toString(),
                        buttonEnabled = state.value.currentWeight.toInt() in state.value.weightMinValue..state.value.weightMaxValue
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
                            buttonEnabled = isNumber in state.value.weightMinValue..state.value.weightMaxValue
                        )
                    } else {
                        copy(buttonEnabled = false)
                    }
                }
            }
        }

    }

}