package com.waterpulse.app.presentation.joinPro.viewmodel

import com.waterpulse.app.domain.models.GetProPlace
import javax.annotation.concurrent.Immutable

interface JoinProContract {
    @Immutable
    data class State(
        val isTrialAvailable: Boolean = false,
        val selectedPlan: String?=null,
        val cancelAnyTimeText: String = "then \$1.99 per month. Cancel anytime",
        val trialSelected: Boolean = true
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