package com.hydroguru.app.presentation.joinPro2.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.joinPro3.viewmodel.DAYS_TRIAL
import com.hydroguru.app.presentation.joinPro3.viewmodel.JoinPro3Contract
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject


private const val SIX_MONTHS_PLAN = "6"

const val ONE_MONTH_PLAN = "1"

private const val TWELVE_MONTHS_PLAN = "12"

private const val LIFETIME_PLAN = "Lifetime"
@HiltViewModel
class JoinPro2ViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val sharedPreferencesRepository: SharedPreferencesRepository,
    val databaseRepository: DatabaseRepository,
    val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val analyticsManager: AnalyticsManager,
) : ViewModel(),
    UnidirectionalViewModel<JoinPro2Contract.State, JoinPro2Contract.Event, JoinPro2Contract.Effect> by mvi(
        JoinPro2Contract.State()
    ) {
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val todayDateTime = LocalDateTime.now()

    override fun event(event: JoinPro2Contract.Event) = when(event) {
        is JoinPro2Contract.Event.TryTrial -> {
            Log.d("TRY_TRIAL", "")
            tryTrial(event.onComplete)
        }

        is JoinPro2Contract.Event.SelectPlan -> {
            selectPlan(event.planDuration)
        }

        is JoinPro2Contract.Event.SelectTrial -> {
            selectTrial(event.checked)
        }

        is JoinPro2Contract.Event.LogBuyClick -> {
            analyticsManager.logBuyClick(event.subscriptionId, event.place)

        }
        is JoinPro2Contract.Event.LogEnterScreen -> {
            analyticsManager.logGetProClick(event.place)
        }

        is JoinPro2Contract.Event.ChangeDiscountDialogVisibility -> {
            updateUiState {
                copy(showDiscountDialog = event.visible)
            }
        }
        is JoinPro2Contract.Event.SetDiscountText -> {
            updateUiState {
                copy(currentDiscountText = event.text)
            }
        }
        JoinPro2Contract.Event.VerifyDiscountCode -> {
            verifyDiscountCode()
        }
    }

    init {
        getInfo()
    }

    private fun selectTrial(checked: Boolean){
        updateUiState {
            copy( trialSelected = checked)
        }
    }

    private fun selectPlan(planDuration: String){
        val text = when(planDuration){
            ONE_MONTH_PLAN-> context.getString(R.string.paywall_1_plan_bottom_text_month)
            SIX_MONTHS_PLAN-> context.getString(R.string.paywall_1_plan_bottom_text_6_months)
            TWELVE_MONTHS_PLAN-> context.getString(R.string.paywall_1_plan_bottom_text_12_months)
            LIFETIME_PLAN  -> context.getString(R.string.paywall_1_plan_bottom_text_one_time_payment)
            else->""
        }
        updateUiState {
            copy(selectedPlan = planDuration, cancelAnyTimeText = text)
        }
    }

    private fun getInfo(){
        val installDateTimeStr = sharedPreferencesRepository.getInstallDateTime()
        if(installDateTimeStr.isNotEmpty()){
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val installDateTime = LocalDateTime.parse(installDateTimeStr, formatter)
            updateUiState { copy(installDateTime = installDateTime) }
        }
        val savedDateStr = sharedPreferencesRepository.getTrialEndDate()
        val trialAvailable = savedDateStr.isEmpty()
        updateUiState{
            copy(isTrialAvailable = trialAvailable)
        }
    }


    private fun verifyDiscountCode(){
        viewModelScope.launch {
            if (state.value.correctDiscountCode == null) {
                emitSideEffect(JoinPro2Contract.Effect.ShowToast(context.getString(R.string.paywall_1_plan_promo_codes_unavailable_error)))
            } else {
                if (state.value.correctDiscountCode?.discountCodes?.contains(state.value.currentDiscountText) == true) {
                    emitSideEffect(JoinPro2Contract.Effect.ShowToast(context.getString(R.string.paywall_1_plan_you_unlocked_3_days_pro)))
                    updateUiState { copy(isProUser = true) }
                    tryTrial(onComplete = {}, daysTrial = DAYS_TRIAL)
                    getInfo()
                    emitSideEffect(JoinPro2Contract.Effect.RefreshUserInfo)
                } else {
                    emitSideEffect(JoinPro2Contract.Effect.ShowToast(context.getString(R.string.paywall_1_plan_invalid_code_error)))
                }
            }
        }

    }

    private fun tryTrial(onComplete: ()->Unit, daysTrial: Long = com.hydroguru.app.presentation.joinPro3.viewmodel.DAYS_TRIAL){
        val formattedDateTime = todayDateTime.plusDays(daysTrial).format(dateTimeFormatter)
        sharedPreferencesRepository.saveTrialEndDate(formattedDateTime)
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            val isLoggedIn = firebaseDatabaseRepository.isUserLoggedIn()
            if (user != null) {
                databaseRepository.addUser(user.copy(subscriptionType = SubscriptionType.PAID))
                if(isLoggedIn)
                    firebaseDatabaseRepository.saveUserInfo(user.copy(subscriptionType = SubscriptionType.PAID))
            }
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }
}
