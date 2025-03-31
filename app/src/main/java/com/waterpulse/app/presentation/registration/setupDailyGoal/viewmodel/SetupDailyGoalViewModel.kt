package com.waterpulse.app.presentation.registration.setupDailyGoal.viewmodel


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.domain.models.UserType
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.presentation.util.UnitConverter
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

const val GOAL_STEP = 100

const val GOAL_MIN_VALUE = GOAL_STEP

const val GOAL_MAX_VALUE = 15000

private const val GOAL_MAX_LENGTH = 5

@HiltViewModel
class SetupDailyGoalViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
) : ViewModel(),
    UnidirectionalViewModel<SetupDailyGoalContract.State, SetupDailyGoalContract.Event, SetupDailyGoalContract.Effect> by mvi(
        SetupDailyGoalContract.State(),
    ) {
    override fun event(event: SetupDailyGoalContract.Event) = when (event) {
        is SetupDailyGoalContract.Event.SaveDailyGoal -> {
            saveDailyGoal(event.goal)
        }

        is SetupDailyGoalContract.Event.SetDailyGoal -> setDailyGoal(event.dailyGoal)
        SetupDailyGoalContract.Event.DecrementDailyGoal -> {
            decrementDailyGoal()
        }

        SetupDailyGoalContract.Event.IncrementDailyGoal -> {
            incrementDailyGoal()
        }

        is SetupDailyGoalContract.Event.ChangeGoalDialogVisibility -> {
            updateUiState { copy(showDialog = event.visible) }
        }
    }

    init {
        getDailyGoalFromDB()
    }

    private fun getDailyGoalFromDB() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            val weight = user?.weight

            withContext(Dispatchers.Main) {
                if (user != null && user.dailyGoal != 0) {

                    if (user.waterMeasure == WaterMeasure.OUNCES.name)
                        updateUiState {
                            copy(
                                currentDailyGoal = UnitConverter.millilitersToOunces(user.dailyGoal)
                                    .toString(),
                                goalStep = 1,
                                goalMinValue = UnitConverter.millilitersToOunces(GOAL_MIN_VALUE),
                                goalMaxValue = UnitConverter.millilitersToOunces(GOAL_MAX_VALUE),
                            )
                        }
                    else
                        updateUiState {
                            copy(
                                currentDailyGoal = user.dailyGoal.toString()
                            )
                        }
                }
                else{
                    if (user?.waterMeasure == WaterMeasure.OUNCES.name)
                        updateUiState {
                            copy(
                                currentDailyGoal = "35",
                                goalStep = 1,
                                goalMinValue = UnitConverter.millilitersToOunces(GOAL_MIN_VALUE),
                                goalMaxValue = UnitConverter.millilitersToOunces(GOAL_MAX_VALUE),
                            )
                        }
                    else
                        updateUiState {
                            copy(
                                currentDailyGoal = "1000"
                            )
                        }
                }
            }
            val age = user?.age
            val waterMeasure = user?.waterMeasure ?: WaterMeasure.LITERS.name
            if (weight != null && age != null) {
                val recommendedGoal =
                    calculateDailyWaterIntake(
                        user.waterMeasure,
                        weight,
                        age
                    )
                updateUiState {
                    copy(
                        recommendedDailyGoal = recommendedGoal.toString(),
                        waterMeasureName = waterMeasure
                    )
                }
            }
        }
    }

    private fun saveDailyGoal(goal: String?) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val user = databaseRepository.getUser()
                    user?.let {
                        var currentGoal = goal?.toInt() ?: state.value.currentDailyGoal.toInt()
                        if (state.value.waterMeasureName == WaterMeasure.OUNCES.name)
                            currentGoal = UnitConverter.ouncesToMilliliters(currentGoal.toDouble())
                        val updatedUser = user.copy(
                            dailyGoal = currentGoal
                        )
                        databaseRepository.addUser(updatedUser)

                        if (updatedUser.userType == UserType.AUTHORIZED) {
                            try {
                                firebaseDatabaseRepository.saveUserInfo(updatedUser)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                Log.e("saveDailyGoal", "Coroutine was cancelled", e)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun incrementDailyGoal() {
        try {
            if (state.value.currentDailyGoal != state.value.goalMaxValue.toString()) {
                if (state.value.currentDailyGoal.isEmpty()) {
                    updateUiState { copy(currentDailyGoal = state.value.goalMinValue.toString()) }
                } else {
                    updateUiState { copy(currentDailyGoal = (currentDailyGoal.toInt() + state.value.goalStep).toString()) }
                }
                updateUiState { copy(buttonEnabled = state.value.currentDailyGoal.toInt() in state.value.goalMinValue..state.value.goalMaxValue) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decrementDailyGoal() {
        try {
            if (state.value.currentDailyGoal.isNotEmpty() && state.value.currentDailyGoal.length > 1
                && state.value.currentDailyGoal != state.value.goalMinValue.toString()
                && state.value.currentDailyGoal.toInt() > state.value.goalStep
            ) {
                updateUiState {
                    copy(
                        currentDailyGoal = (currentDailyGoal.toInt() - state.value.goalStep).toString(),
                        buttonEnabled = state.value.currentDailyGoal.toInt() in state.value.goalMinValue..state.value.goalMaxValue
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setDailyGoal(dailyGoal: String) {
        if (dailyGoal.isEmpty()) {
            updateUiState { copy(currentDailyGoal = dailyGoal, buttonEnabled = false) }
        } else {
            if (dailyGoal.length <= GOAL_MAX_LENGTH) {
                val isNumber = dailyGoal.toIntOrNull()
                updateUiState {
                    if (isNumber != null) {
                        copy(
                            currentDailyGoal = dailyGoal,
                            buttonEnabled = isNumber in state.value.goalMinValue..state.value.goalMaxValue
                        )
                    } else {
                        copy(buttonEnabled = false)
                    }
                }
            }
        }

    }

    private fun calculateDailyWaterIntake(waterMeasureName: String, weightKg: Int, age: Int): Int {
        val waterPerKg = when {
            age in 2..8 -> 70
            age in 9..18 -> 40
            age in 19..50 -> 35
            age > 50 -> 30
            else -> 35
        }
        Log.e("WATER_CALCULATE", "weightKg * waterPerKg: $weightKg * $waterPerKg")
        return if (waterMeasureName == WaterMeasure.OUNCES.name)
            UnitConverter.millilitersToOunces(weightKg * waterPerKg)
        else weightKg * waterPerKg
    }

}