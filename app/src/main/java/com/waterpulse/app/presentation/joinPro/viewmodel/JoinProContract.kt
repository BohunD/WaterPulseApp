package com.waterpulse.app.presentation.joinPro.viewmodel

import javax.annotation.concurrent.Immutable

interface JoinProContract {
    @Immutable
    data class State(
        val isTrialAvailable: Boolean = false,
        val selectedPlan: String?=null,
        val cancelAnyTimeText: String = "then \$1.99 per month. Cancel anytime",
        //val buttonText: String = ""
    )

    sealed interface Event{
        data class TryTrial(val onComplete: ()->Unit): Event
        data class SelectPlan(val planDuration: String): Event

    }

    sealed interface Effect{

    }
}