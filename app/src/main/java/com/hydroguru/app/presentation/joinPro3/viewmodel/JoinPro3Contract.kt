package com.hydroguru.app.presentation.joinPro3.viewmodel

import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.domain.models.RemoteDiscountConfig
import com.hydroguru.app.presentation.joinPro2.viewmodel.JoinPro2Contract.Effect
import java.time.LocalDateTime
import javax.annotation.concurrent.Immutable

interface JoinPro3Contract {
    @Immutable
    data class State(
        val isTrialAvailable: Boolean = false,
        val selectedPlan: String = com.hydroguru.app.presentation.joinPro3.ONE_MONTH_PLAN,
        val cancelAnyTimeText: String = "Plan start today. Just \$6.99 per 6 months. Cancel anytime",
        val trialSelected: Boolean = true,
        val installDateTime: LocalDateTime?=null,
        val showDiscountDialog: Boolean = false,
        val currentDiscountText: String = "",
        val isProUser: Boolean? = null,
        val correctDiscountCode: RemoteDiscountConfig? = null
    )

    sealed interface Event{
        data class TryTrial(val onComplete: ()->Unit): Event
        data class SelectPlan(val planDuration: String): Event
        data class SelectTrial(val checked: Boolean): Event
        data class LogEnterScreen(val place: GetProPlace): Event
        data class LogBuyClick(val subscriptionId: String, val place: GetProPlace): Event
        data class ChangeDiscountDialogVisibility(val visible: Boolean): Event
        data class SetDiscountText(val text: String): Event
        data object VerifyDiscountCode: Event
    }

    sealed interface Effect{
        data class ShowToast(val message: String): Effect
        data object RefreshUserInfo: Effect
    }
}