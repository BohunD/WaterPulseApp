package com.waterpulse.app.presentation.homeScreen.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel(),
    UnidirectionalViewModel<HomeScreenContract.State, HomeScreenContract.Event, HomeScreenContract.Effect> by mvi(
        HomeScreenContract.State(),
    ) {

    override fun event(event: HomeScreenContract.Event)= when(event) {
        is HomeScreenContract.Event.AddWaterIntake -> {
            saveRecord(event.intake)
        }
        HomeScreenContract.Event.ClickBack -> {
            deleteCurrentSessionIntakes()
        }
        is HomeScreenContract.Event.LockDefaultWaterIntake -> {
            lockDefaultIntake(event.intake)
        }

        HomeScreenContract.Event.GetInfoFromDB -> {
            getInfoFromDB()
        }
    }
    init {
        updateDefaultIntake()
    }

    private fun deleteCurrentSessionIntakes(){
        Log.d("DELETE LAST", "")
        if(state.value.currentSessionSavedIntakes.isNotEmpty()){
            state.value.currentSessionSavedIntakes.removeAt(state.value.currentSessionSavedIntakes.size-1)
            viewModelScope.launch(Dispatchers.IO) {
                databaseRepository.removeMostRecentRecord()
                getInfoFromDB()
            }
        }
        updateUiState { copy(backButtonLocked = state.value.currentSessionSavedIntakes.isEmpty()) }

    }

    private fun lockDefaultIntake(intake: Int){
        sharedPreferencesRepository.saveDefaultWaterVolume(intake)
        updateDefaultIntake()
    }

    private fun updateDefaultIntake(){
        try {
            val defaultVolume = sharedPreferencesRepository.getDefaultWaterVolume()
            updateUiState { copy(defaultIntakeVolume = defaultVolume) }
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    private fun getInfoFromDB() {
        viewModelScope.launch {
            val userDeferred = async(Dispatchers.IO) { databaseRepository.getUser() }
            val recordsDeferred = async(Dispatchers.IO) { databaseRepository.getAllRecords() }
            try {
                val user = userDeferred.await()
                val allRecords = recordsDeferred.await()

                val today = LocalDate.now()

                val todayRecords = allRecords?.filter { record ->
                    val recordDate = LocalDate.parse(record.dateTime)
                    recordDate == today
                }

                val currentIntake = todayRecords?.sumOf { it.volume } ?: 0

                val dailyGoal = user?.dailyGoal ?: 0
                var currentPercentage = if (dailyGoal > 0) {
                    currentIntake.toFloat() / dailyGoal.toFloat()
                } else {
                    0f
                }
                if(currentPercentage >= 1f){
                    currentPercentage=1f
                }
                if (todayRecords?.isNotEmpty() == true) {
                    updateUiState {
                        copy(
                            goalIntake = formatNumberWithSpaces(dailyGoal.toString()),
                            currentIntake = formatNumberWithSpaces(currentIntake.toString()),
                            animationPercentage = currentPercentage,
                            backButtonLocked = state.value.currentSessionSavedIntakes.isEmpty()
                        )
                    }
                } else {
                    updateUiState {
                        copy(
                            goalIntake = dailyGoal.toString(),
                            currentIntake = "0",
                            animationPercentage = 0f,
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    private fun saveRecord( intake: Int){
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.addRecord(
                Record(
                    id=0, volume = intake, dateTime = LocalDate.now().toString()
                )
            )
            state.value.currentSessionSavedIntakes.add(intake)
            getInfoFromDB()
        }
        Log.d("LOG GET INFO", "record saved. Info from DB received")
    }

    private fun formatNumberWithSpaces(number: String): String {
        return try {
            val formattedNumber = NumberFormat.getNumberInstance(Locale.US).format(number.toLong())
            formattedNumber.replace(",", " ")
        } catch (e: NumberFormatException) {
            number
        }
    }

}