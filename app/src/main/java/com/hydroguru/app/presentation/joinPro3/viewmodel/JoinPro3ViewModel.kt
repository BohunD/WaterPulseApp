package com.hydroguru.app.presentation.joinPro3.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.domain.models.RemoteDiscountConfig
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.RemoteConfigRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.joinPro2.viewmodel.JoinPro2Contract
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

const val DAYS_TRIAL = 3L

private const val SIX_MONTHS_PLAN = "6"

private const val ONE_MONTH_PLAN = "1"

private const val TWELVE_MONTHS_PLAN = "12"

private const val LIFETIME_PLAN = "Lifetime"
@HiltViewModel
class JoinPro3ViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val sharedPreferencesRepository: SharedPreferencesRepository,
    val databaseRepository: DatabaseRepository,
    val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val analyticsManager: AnalyticsManager,
    private val remoteConfigRepository: RemoteConfigRepository,
    ) : ViewModel(),
    UnidirectionalViewModel<JoinPro3Contract.State, JoinPro3Contract.Event, JoinPro3Contract.Effect> by mvi(
        JoinPro3Contract.State()
    ) {
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val todayDateTime = LocalDateTime.now()

    override fun event(event: JoinPro3Contract.Event) = when(event) {
        is JoinPro3Contract.Event.TryTrial -> {
            tryTrial(event.onComplete)
        }

        is JoinPro3Contract.Event.SelectPlan -> {
            selectPlan(event.planDuration)
        }

        is JoinPro3Contract.Event.SelectTrial -> {
            selectTrial(event.checked)
        }

        is JoinPro3Contract.Event.LogBuyClick -> {
            analyticsManager.logBuyClick(event.subscriptionId, event.place)

        }
        is JoinPro3Contract.Event.LogEnterScreen -> {
            analyticsManager.logGetProClick(event.place)
        }

        is JoinPro3Contract.Event.ChangeDiscountDialogVisibility -> {
            updateUiState {
                copy(showDiscountDialog = event.visible)
            }
        }

        is JoinPro3Contract.Event.SetDiscountText -> {
            updateUiState {
                copy(currentDiscountText = event.text)
            }
        }

        JoinPro3Contract.Event.VerifyDiscountCode -> {
            verifyDiscountCode()
        }
    }

    init {
        getInfo()
    }

    private fun verifyDiscountCode(){
        viewModelScope.launch {
            if (state.value.correctDiscountCode == null) {
                emitSideEffect(JoinPro3Contract.Effect.ShowToast("Discount code is not available now"))
            }
            else{
                if(state.value.correctDiscountCode?.discountCodes?.contains( state.value.currentDiscountText) == true){
                    emitSideEffect(JoinPro3Contract.Effect.ShowToast("Congratulations! You got 3 free pro days"))
                     tryTrial(onComplete = {}, daysTrial = DAYS_TRIAL)
                    updateUiState { copy(isProUser = true) }
                    getInfo()
                    emitSideEffect(JoinPro3Contract.Effect.RefreshUserInfo)
                }else{
                    emitSideEffect(JoinPro3Contract.Effect.ShowToast("Code is wrong"))
                }
            }
        }
    }

    private fun selectTrial(checked: Boolean){
        val selectedPlan = state.value.selectedPlan
        val cancelAnyTimeText = if(checked)
            "then \$1.99 per month. Cancel anytime"
        else state.value.cancelAnyTimeText
        updateUiState {
            copy( trialSelected = checked, selectedPlan = selectedPlan, cancelAnyTimeText = cancelAnyTimeText)
        }
    }

    private fun selectPlan(planDuration: String){
        updateUiState {
            copy(selectedPlan = planDuration)
        }
    }

    private fun getInfo(){
        viewModelScope.launch {
            val discountJson = remoteConfigRepository.fetchDiscountCodeJson()

            val discountCode = try {
                Json.decodeFromString<RemoteDiscountConfig>(discountJson)
            } catch (e: Exception) {
                    e.printStackTrace()
                null
            }
            updateUiState { copy(correctDiscountCode = discountCode) }
            val installDateTimeStr = sharedPreferencesRepository.getInstallDateTime()
            if (installDateTimeStr.isNotEmpty()) {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val installDateTime = LocalDateTime.parse(installDateTimeStr, formatter)
                updateUiState { copy(installDateTime = installDateTime) }
            }
            val savedDateStr = sharedPreferencesRepository.getTrialEndDate()
            val trialAvailable = savedDateStr.isEmpty()
            updateUiState {
                copy(isTrialAvailable = trialAvailable)
            }
        }
    }

    private fun tryTrial(onComplete: ()->Unit, daysTrial: Long = DAYS_TRIAL){
        val formattedDateTime = todayDateTime.plusDays(daysTrial).format(dateTimeFormatter)
        sharedPreferencesRepository.saveTrialEndDate(formattedDateTime)
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            val isLoggedIn = firebaseDatabaseRepository.isUserLoggedIn()
            if (user != null) {
                databaseRepository.updateUser(user.copy(subscriptionType = SubscriptionType.PAID))
                if(isLoggedIn)
                    firebaseDatabaseRepository.updateUser(user.copy(subscriptionType = SubscriptionType.PAID))
            }
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }
}
