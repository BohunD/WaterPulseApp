package com.waterpulse.app.presentation.joinPro.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

private const val DAYS_TRIAL = 7L

private const val SIX_MONTHS_PLAN = "6"

private const val ONE_MONTH_PLAN = "1"
private const val LIFETIME_PLAN = "Lifetime"
@HiltViewModel
class JoinProViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val sharedPreferencesRepository: SharedPreferencesRepository,
    val databaseRepository: DatabaseRepository,
    val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val analyticsManager: AnalyticsManager

) : ViewModel(),
    UnidirectionalViewModel<JoinProContract.State, JoinProContract.Event, JoinProContract.Effect> by mvi(
        JoinProContract.State()
    ) {
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val todayDateTime = LocalDateTime.now()

    override fun event(event: JoinProContract.Event) = when(event) {
        is JoinProContract.Event.TryTrial -> {
            tryTrial(event.onComplete)
        }

        is JoinProContract.Event.SelectPlan -> {
            selectPlan(event.planDuration)
        }

        is JoinProContract.Event.SelectTrial -> {
            selectTrial(event.checked)
        }

        is JoinProContract.Event.LogBuyClick -> {
            analyticsManager.logBuyClick(event.subscriptionId, event.place)

        }
        is JoinProContract.Event.LogEnterScreen -> {
            analyticsManager.logGetProClick(event.place)
        }
    }

    init {
        getInfo()
    }

    private fun selectTrial(checked: Boolean){
        val selectedPlan = if(!checked && state.value.selectedPlan==null)
            SIX_MONTHS_PLAN
        else state.value.selectedPlan
        val cancelAnyTimeText = if(checked)
            "then \$1.99 per month. Cancel anytime"
        else state.value.cancelAnyTimeText
        updateUiState {
            copy( trialSelected = checked, selectedPlan = selectedPlan, cancelAnyTimeText = cancelAnyTimeText)
        }
    }

    private fun selectPlan(planDuration: String){
        val text = when(planDuration){
            ONE_MONTH_PLAN-> "then \$1.99 per month. Cancel anytime"
            SIX_MONTHS_PLAN-> "then \$9.99 per 6 months. Cancel anytime"
            LIFETIME_PLAN  -> "One time payment!"
            else->""
        }
        updateUiState {
            copy(selectedPlan = planDuration, cancelAnyTimeText = text, trialSelected = false)
        }
    }

    private fun getInfo(){
        val savedDateStr = sharedPreferencesRepository.getTrialEndDate()
        val trialAvailable = savedDateStr.isEmpty()
        updateUiState{
            copy(isTrialAvailable = trialAvailable)
        }
    }

    private fun tryTrial(onComplete: ()->Unit){
        val formattedDateTime = todayDateTime.plusDays(DAYS_TRIAL).format(dateTimeFormatter)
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
