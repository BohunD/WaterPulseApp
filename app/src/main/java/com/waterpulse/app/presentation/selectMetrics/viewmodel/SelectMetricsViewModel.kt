package com.waterpulse.app.presentation.selectMetrics.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.models.WeightMeasure
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectMetricsViewModel @Inject constructor(
    // private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
) : ViewModel(),
    UnidirectionalViewModel<SelectMetricsContract.State, SelectMetricsContract.Event, SelectMetricsContract.Effect> by mvi(
        SelectMetricsContract.State()
    ) {

    override fun event(event: SelectMetricsContract.Event) = when (event) {
        SelectMetricsContract.Event.SaveData -> {
            saveData()
        }

        is SelectMetricsContract.Event.SelectTimeFormat -> {
            updateUiState {
                copy(selectedTimeFormat = event.timeFormat)
            }
        }

        is SelectMetricsContract.Event.SelectWaterMeasure -> {
            updateUiState {
                copy(selectedWaterMeasure = event.measure)
            }
        }

        is SelectMetricsContract.Event.SelectWeightMeasure -> {
            updateUiState {
                copy(selectedWeightMeasure = event.measure)
            }
        }
    }

    init {
        getData()
    }

    private fun getData() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            if (user != null) {
                var waterMeasure = user.waterMeasure
                var weightMeasure = user.weightMeasure
                var timeFormat = user.timeFormat
                if(weightMeasure.isEmpty())
                    weightMeasure = WeightMeasure.KILOGRAMS.name
                if(waterMeasure.isEmpty())
                    waterMeasure = WaterMeasure.LITERS.name
                if(timeFormat.isEmpty())
                    timeFormat = TimeFormat.TWENTY_FOUR.name
                updateUiState{
                    copy(selectedWaterMeasure = WaterMeasure.valueOf(waterMeasure),
                        selectedWeightMeasure = WeightMeasure.valueOf(weightMeasure),
                        selectedTimeFormat = TimeFormat.valueOf(timeFormat))
                }
            }
        }
    }

    private fun saveData() {
        /* sharedPreferencesRepository.saveTimeFormat(state.value.selectedTimeFormat)
         sharedPreferencesRepository.saveWaterMeasure(state.value.selectedWaterMeasure)
         sharedPreferencesRepository.saveWeightMeasure(state.value.selectedWeightMeasure)*/
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            if (user != null) {
                databaseRepository.updateUser(
                    user.copy(
                        waterMeasure = state.value.selectedWaterMeasure.name,
                        weightMeasure = state.value.selectedWeightMeasure.name,
                        timeFormat = state.value.selectedTimeFormat.name
                    )
                )
            } else {
                databaseRepository.addUser(
                    User(
                        waterMeasure = state.value.selectedWaterMeasure.name,
                        weightMeasure = state.value.selectedWeightMeasure.name,
                        timeFormat = state.value.selectedTimeFormat.name
                    )
                )
            }
            if (firebaseDatabaseRepository.isUserLoggedIn()) {
                val firebaseUser = firebaseDatabaseRepository.getUserInfo()
                if (firebaseUser != null) {
                    firebaseDatabaseRepository.updateUser(
                        firebaseUser.copy(
                            waterMeasure = state.value.selectedWaterMeasure.name,
                            weightMeasure = state.value.selectedWeightMeasure.name,
                            timeFormat = state.value.selectedTimeFormat.name
                        )
                    )
                }
            }
            emitSideEffect(SelectMetricsContract.Effect.OpenNextScreen)
        }
    }
}