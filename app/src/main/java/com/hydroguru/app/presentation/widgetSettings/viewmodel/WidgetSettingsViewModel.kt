package com.hydroguru.app.presentation.widgetSettings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WidgetSettingsViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel(),
    UnidirectionalViewModel<WidgetSettingsContract.State, WidgetSettingsContract.Event, WidgetSettingsContract.Effect> by mvi(
        WidgetSettingsContract.State()
    ) {

    override fun event(event: WidgetSettingsContract.Event) = when (event) {
        WidgetSettingsContract.Event.DecrementVolume -> {
            decrementVolume()
        }

        WidgetSettingsContract.Event.IncrementVolume -> incrementVolume()
        WidgetSettingsContract.Event.ConfirmChanges -> {
            sharedPreferencesRepository.saveWidgetVolume(state.value.currentVolume)
        }
    }

    init {
        getUserInfo()
    }

    private fun getUserInfo() {
        viewModelScope.launch {
            val userInfo = databaseRepository.getUser()
            val isProUser = userInfo?.subscriptionType == SubscriptionType.PAID
            val waterMeasureName = userInfo?.waterMeasure ?: WaterMeasure.LITERS.name
            val widgetVolume =
                if (waterMeasureName == WaterMeasure.LITERS.name) sharedPreferencesRepository.getWidgetVolume()
                else UnitConverter.millilitersToOunces(sharedPreferencesRepository.getWidgetVolume())
            updateUiState {
                copy(
                    isProUser = isProUser,
                    currentVolume = widgetVolume,
                    waterMeasureName = waterMeasureName
                )
            }

        }
    }

    private fun incrementVolume() {
        val step = if (state.value.waterMeasureName == WaterMeasure.LITERS.name) 50 else 1
        updateUiState { copy(currentVolume = currentVolume + step) }
    }

    private fun decrementVolume() {
        val step = if (state.value.waterMeasureName == WaterMeasure.LITERS.name) 50 else 1
        if (state.value.currentVolume > step)
            updateUiState { copy(currentVolume = currentVolume - step) }
    }


}