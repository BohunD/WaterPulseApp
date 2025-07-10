package com.hydroguru.app.presentation.joinPro2.viewmodel

import com.hydroguru.app.domain.models.GetProPlace
import java.time.LocalDateTime
import javax.annotation.concurrent.Immutable

interface JoinPro2Contract {
    @Immutable
    data class State(
        val isTrialAvailable: Boolean = false,
        val selectedPlan: String = ONE_MONTH_PLAN,
        val cancelAnyTimeText: String = "Plan start today. Just \$6.99 per 6 months. Cancel anytime",
        val trialSelected: Boolean = true,
        val installDateTime: LocalDateTime?=null
    )

    sealed interface Event{
        data class TryTrial(val onComplete: ()->Unit): Event
        data class SelectPlan(val planDuration: String): Event
        data class SelectTrial(val checked: Boolean): Event
        data class LogEnterScreen(val place: GetProPlace): Event
        data class LogBuyClick(val subscriptionId: String, val place: GetProPlace): Event

    }

    sealed interface Effect{

    }
}