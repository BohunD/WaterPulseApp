package com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.UserType
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.domain.models.WeightMeasure
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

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

        SetupDailyGoalContract.Event.SwitchWaterMeasure -> switchWaterMeasure()
    }

    private fun switchWaterMeasure() {
        if (state.value.waterMeasureName == WaterMeasure.LITERS.name) {
            updateUiState {
                copy(
                    waterMeasureName = WaterMeasure.OUNCES.name,
                    currentDailyGoal = UnitConverter.litersToOunces(state.value.currentDailyGoal.toFloat()/1000).roundToInt()
                        .toString(),
                    goalStep = 1,
                    goalMaxValue = UnitConverter.millilitersToOunces(GOAL_MAX_VALUE),
                    goalMinValue = UnitConverter.millilitersToOunces(GOAL_MIN_VALUE)
                )
            }
        } else {
            updateUiState {
                copy(
                    waterMeasureName = WaterMeasure.LITERS.name,
                    currentDailyGoal = (UnitConverter.ouncesToLiters(state.value.currentDailyGoal.toDouble()) * 1000)
                        .roundToInt().toString(),
                    goalStep = GOAL_STEP,
                    goalMaxValue = GOAL_MAX_VALUE,
                    goalMinValue = GOAL_MIN_VALUE
                )
            }
        }
    }

    init {
        getDailyGoalFromDB()
    }

    private fun getDailyGoalFromDB() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            var dailyGoal = databaseRepository.getDailyGoalForDate(LocalDate.now())
            val weight = user?.weight
            Log.d("USER:", user.toString())
            withContext(Dispatchers.Main) {
                if (user != null && dailyGoal!=null) {

                    if (user.waterMeasure == WaterMeasure.OUNCES.name)
                        updateUiState {
                            copy(
                                currentDailyGoal = UnitConverter.millilitersToOunces(dailyGoal.goal)
                                    .toString(),
                                goalStep = 1,
                                goalMinValue = UnitConverter.millilitersToOunces(GOAL_MIN_VALUE),
                                goalMaxValue = UnitConverter.millilitersToOunces(GOAL_MAX_VALUE),
                            )
                        }
                    else
                        updateUiState {
                            copy(
                                currentDailyGoal = dailyGoal.goal.toString()
                            )
                        }
                } else {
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
                            dailyGoal = currentGoal,
                            waterMeasure = state.value.waterMeasureName
                        )
                        databaseRepository.insertDailyGoal(DailyGoal(
                            date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                            goal = currentGoal,
                            updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                        ))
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
        val waterPerKg = when (age) {
            in 1..3 -> 80
            in 4..8 -> 70
            in 9..13 -> 55
            in 14..18 -> 40
            in 19..50 -> 30
            else -> 25
        }
        return if (waterMeasureName == WaterMeasure.OUNCES.name)
            UnitConverter.millilitersToOunces(weightKg * waterPerKg)
        else weightKg * waterPerKg
    }

}