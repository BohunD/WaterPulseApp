package com.hydroguru.app.presentation.dailygoalsettings.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.data.healthconnect.GOAL_REASON_ADD
import com.hydroguru.app.data.healthconnect.GoalUpdateScheduler
import com.hydroguru.app.data.healthconnect.HealthConnectUtils
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.HealthConnectDataType
import com.hydroguru.app.domain.models.UserType
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.GOAL_MAX_LENGTH
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.GOAL_MAX_VALUE
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.GOAL_MIN_VALUE
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.GOAL_STEP
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

@HiltViewModel
class DailyGoalSettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel(),
    UnidirectionalViewModel<DailyGoalSettingsContract.State, DailyGoalSettingsContract.Event, DailyGoalSettingsContract.Effect> by mvi(
        DailyGoalSettingsContract.State()
    ) {

    override fun event(event: DailyGoalSettingsContract.Event) = when (event) {
        is DailyGoalSettingsContract.Event.ChangeDialogVisibility -> {
            if (!event.visible) {
                updateUiState {
                    copy(currentBaseDailyGoal = state.value.baseDailyGoal)
                }
            }
            updateUiState {
                copy(showEditGoalDialog = !state.value.showEditGoalDialog)
            }
        }

        DailyGoalSettingsContract.Event.ChangeWaterMeasure -> {
            switchWaterMeasure()
        }

        DailyGoalSettingsContract.Event.OnMinusBtnClick -> {
            decrementDailyGoal()
        }

        DailyGoalSettingsContract.Event.OnPlusBtnClick -> {
            incrementDailyGoal()
        }

        DailyGoalSettingsContract.Event.OnSaveBtnClick -> {
            saveDailyGoal(state.value.currentBaseDailyGoal)
        }

        is DailyGoalSettingsContract.Event.SetCurrentBaseDailyGoal -> {
            setDailyGoal(event.goal)
        }

        is DailyGoalSettingsContract.Event.OnActiveCaloriesCheck -> onActiveCaloriesCheck(event.checked)
        is DailyGoalSettingsContract.Event.OnSleepCheck -> onSleepCheck(event.checked)
        is DailyGoalSettingsContract.Event.OnStepsCheck -> onStepsCheck(event.checked)
        DailyGoalSettingsContract.Event.GetInfoFromDb -> getDailyGoalFromDB()
        is DailyGoalSettingsContract.Event.OnTemperatureCheck -> onTemperatureCheck(event.checked)
    }

    init {
        getDailyGoalFromDB()
    }

    private fun onActiveCaloriesCheck(checked: Boolean) {
        sharedPreferencesRepository.saveFactorEnabled(HealthConnectDataType.ACTIVE_CALORIES.name, checked)
        updateUiState { copy(isActiveCaloriesChecked = checked) }
        getDailyGoalFromDB()
    }

    private fun onSleepCheck(checked: Boolean) {
        sharedPreferencesRepository.saveFactorEnabled(HealthConnectDataType.SLEEP.name, checked)
        updateUiState { copy(isSleepChecked = checked) }
        getDailyGoalFromDB()
    }

    private fun onStepsCheck(checked: Boolean) {
        sharedPreferencesRepository.saveFactorEnabled(HealthConnectDataType.STEPS.name, checked)
        updateUiState { copy(isStepsChecked = checked) }
        getDailyGoalFromDB()
    }

    private fun onTemperatureCheck(checked: Boolean) {
        sharedPreferencesRepository.saveFactorEnabled(HealthConnectDataType.TEMPERATURE.name, checked)
        updateUiState { copy(isTemperatureChecked = checked) }
        getDailyGoalFromDB()
    }



    private fun getDailyGoalFromDB() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            var dynamicDailyGoalModel = databaseRepository.getDailyGoalForDate(LocalDate.now())
            val baseDailyGoal = databaseRepository.getUser()?.dailyGoal ?: 1000

            val isStepsChecked = sharedPreferencesRepository.getFactorEnabled(HealthConnectDataType.STEPS.name)
            val isSleepChecked = sharedPreferencesRepository.getFactorEnabled(HealthConnectDataType.SLEEP.name)
            val isActiveCaloriesChecked = sharedPreferencesRepository.getFactorEnabled(HealthConnectDataType.ACTIVE_CALORIES.name)
            val isTemperatureChecked = sharedPreferencesRepository.getFactorEnabled(HealthConnectDataType.TEMPERATURE.name)


            val currentWaterMeasure = try {
                WaterMeasure.valueOf(
                    databaseRepository.getUser()?.waterMeasure ?: WaterMeasure.LITERS.name
                )
            } catch (e: Exception) {
                WaterMeasure.LITERS
            }
            var dynamicDailyGoal: Int? = dynamicDailyGoalModel?.goal
            Log.d("dynamicDailyGoal0", dynamicDailyGoal.toString())

            val goalsReasons = sharedPreferencesRepository.getGoalReasons()
            goalsReasons.forEach {  reason->
                if(reason.reason == context.getString(HealthConnectDataType.STEPS.displayNameId) && !isStepsChecked){
                    if(dynamicDailyGoal!=null) { if(reason.action == GOAL_REASON_ADD) dynamicDailyGoal-=reason.waterVolume else  dynamicDailyGoal+=reason.waterVolume}
                }
                if(reason.reason == context.getString(HealthConnectDataType.ACTIVE_CALORIES.displayNameId) && !isActiveCaloriesChecked){
                    if(dynamicDailyGoal!=null) { if(reason.action == GOAL_REASON_ADD) dynamicDailyGoal-=reason.waterVolume else  dynamicDailyGoal+=reason.waterVolume}
                }
                if(reason.reason == context.getString(HealthConnectDataType.SLEEP.displayNameId) && !isSleepChecked){
                    if(dynamicDailyGoal!=null) { if(reason.action == GOAL_REASON_ADD) dynamicDailyGoal-=reason.waterVolume else  dynamicDailyGoal+=reason.waterVolume}
                }
                if(reason.reason == context.getString(HealthConnectDataType.TEMPERATURE.displayNameId) && !isTemperatureChecked){
                    if(dynamicDailyGoal!=null) { if(reason.action == GOAL_REASON_ADD) dynamicDailyGoal-=reason.waterVolume else  dynamicDailyGoal+=reason.waterVolume}
                }
            }
            Log.d("dynamicDailyGoal", dynamicDailyGoal.toString())
            Log.d(
                "isHealthConnectAvailable",
                HealthConnectUtils.isHealthConnectEnabled().toString()
            )

            withContext(Dispatchers.Main) {
                if (user != null) {

                    if (user.waterMeasure == WaterMeasure.OUNCES.name)
                        updateUiState {
                            copy(
                                baseDailyGoal = UnitConverter.millilitersToOunces(baseDailyGoal)
                                    .toString(),
                                currentBaseDailyGoal = UnitConverter.millilitersToOunces(
                                    baseDailyGoal
                                )
                                    .toString(),
                                dynamicDailyGoal = (dynamicDailyGoal?:baseDailyGoal).toString(),
                                goalStep = 1,
                                goalMinValue = UnitConverter.millilitersToOunces(GOAL_MIN_VALUE),
                                goalMaxValue = UnitConverter.millilitersToOunces(GOAL_MAX_VALUE),
                                goalReasons = goalsReasons,
                                currentWaterMeasure = currentWaterMeasure,
                                isHealthConnectEnabled = HealthConnectUtils.isHealthConnectEnabled(),
                                isStepsChecked = isStepsChecked,
                                isActiveCaloriesChecked = isActiveCaloriesChecked,
                                isSleepChecked = isSleepChecked
                            )
                        }
                    else
                        updateUiState {
                            copy(
                                baseDailyGoal = baseDailyGoal.toString(),
                                currentBaseDailyGoal = baseDailyGoal.toString(),
                                dynamicDailyGoal = (dynamicDailyGoal?:baseDailyGoal).toString(),
                                goalStep = 100,
                                goalMinValue = (GOAL_MIN_VALUE),
                                goalMaxValue = (GOAL_MAX_VALUE),
                                goalReasons = goalsReasons,
                                isHealthConnectEnabled = HealthConnectUtils.isHealthConnectEnabled(),
                                isStepsChecked = isStepsChecked,
                                isActiveCaloriesChecked = isActiveCaloriesChecked,
                                isSleepChecked = isSleepChecked
                            )
                        }

                }
            }
        }
    }

    private fun switchWaterMeasure() {
        if (state.value.currentWaterMeasure == WaterMeasure.LITERS) {
            updateUiState {
                copy(
                    currentWaterMeasure = WaterMeasure.OUNCES,
                    currentBaseDailyGoal = UnitConverter.litersToOunces(state.value.currentBaseDailyGoal.toFloat() / 1000)
                        .roundToInt()
                        .toString(),
                    goalStep = 1,
                    goalMaxValue = UnitConverter.millilitersToOunces(GOAL_MAX_VALUE),
                    goalMinValue = UnitConverter.millilitersToOunces(GOAL_MIN_VALUE)
                )
            }
        } else {
            updateUiState {
                copy(
                    currentWaterMeasure = WaterMeasure.LITERS,
                    currentBaseDailyGoal = (UnitConverter.ouncesToLiters(state.value.currentBaseDailyGoal.toDouble()) * 1000)
                        .roundToInt().toString(),
                    goalStep = GOAL_STEP,
                    goalMaxValue = GOAL_MAX_VALUE,
                    goalMinValue = GOAL_MIN_VALUE
                )
            }
        }
    }

    private fun incrementDailyGoal() {
        try {
            if (state.value.currentBaseDailyGoal != state.value.goalMaxValue.toString()) {
                if (state.value.currentBaseDailyGoal.isEmpty()) {
                    updateUiState { copy(currentBaseDailyGoal = state.value.goalMinValue.toString()) }
                } else {
                    updateUiState { copy(currentBaseDailyGoal = (currentBaseDailyGoal.toInt() + state.value.goalStep).toString()) }
                }
                updateUiState { copy(saveButtonEnabled = state.value.currentBaseDailyGoal.toInt() in state.value.goalMinValue..state.value.goalMaxValue) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decrementDailyGoal() {
        try {
            if (state.value.currentBaseDailyGoal.isNotEmpty() && state.value.currentBaseDailyGoal.length > 1
                && state.value.currentBaseDailyGoal != state.value.goalMinValue.toString()
                && state.value.currentBaseDailyGoal.toInt() > state.value.goalStep
            ) {
                updateUiState {
                    copy(
                        currentBaseDailyGoal = (currentBaseDailyGoal.toInt() - state.value.goalStep).toString(),
                        saveButtonEnabled = state.value.currentBaseDailyGoal.toInt() in state.value.goalMinValue..state.value.goalMaxValue
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setDailyGoal(dailyGoal: String) {
        if (dailyGoal.isEmpty()) {
            updateUiState { copy(currentBaseDailyGoal = dailyGoal, saveButtonEnabled = false) }
        } else {
            if (dailyGoal.length <= GOAL_MAX_LENGTH) {
                val isNumber = dailyGoal.toIntOrNull()
                updateUiState {
                    if (isNumber != null) {
                        copy(
                            currentBaseDailyGoal = dailyGoal,
                            saveButtonEnabled = isNumber in state.value.goalMinValue..state.value.goalMaxValue
                        )
                    } else {
                        copy(saveButtonEnabled = false)
                    }
                }
            }
        }
    }

    private fun saveDailyGoal(goal: String) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val user = databaseRepository.getUser()
                    user?.let {
                        var currentGoal =
                            goal.toIntOrNull() ?: state.value.currentBaseDailyGoal.toInt()
                        if (state.value.currentWaterMeasure == WaterMeasure.OUNCES)
                            currentGoal = UnitConverter.ouncesToMilliliters(currentGoal.toDouble())
                        val updatedUser = user.copy(
                            dailyGoal = currentGoal,
                            waterMeasure = state.value.currentWaterMeasure.name
                        )

                        databaseRepository.addUser(updatedUser)
                        val prevDailyGoal = databaseRepository.getDailyGoalForDate(LocalDate.now())
                        prevDailyGoal?.goal?.let { dailyGoal ->
                            databaseRepository.insertDailyGoal(
                                DailyGoal(
                                    date = LocalDate.now().format(
                                        DateTimeFormatter.ISO_LOCAL_DATE
                                    ),
                                    goal = dailyGoal + (goal.toInt() - state.value.baseDailyGoal.toInt()),
                                    updatedAt = ""
                                )
                            )
                        }
                        databaseRepository.getDailyGoalForDate(LocalDate.now())?.goal?.let {
                            updateUiState {
                                copy(
                                    dynamicDailyGoal = it.toString()
                                )
                            }
                        }
                        updateUiState {
                            copy(baseDailyGoal = goal, currentBaseDailyGoal = goal)
                        }
                        if (updatedUser.userType == UserType.AUTHORIZED) {
                            try {
                                firebaseDatabaseRepository.saveUserInfo(updatedUser)
                            } catch (e: CancellationException) {
                                e.printStackTrace()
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
}