package com.waterpulse.app.presentation.tips.viewmodel


import com.waterpulse.app.domain.models.SharePlace
import com.waterpulse.app.domain.models.TipInfo
import javax.annotation.concurrent.Immutable

const val AD = "AD"

interface TipsContract {
    @Immutable
    data class State(
        val isProUser: Boolean = false,
        val currentTip: TipInfo?=null,
        val currentTipImage: String?=null,
        val tipImagesList: List<String> = listOf(),
        val adShowed: Boolean = false
    )

    sealed interface Event {
        data object GetInfoFromDb : Event
        data class SetTip(val tip: TipInfo): Event
        data object GetNextTip:Event
        data class LogShareAnalytics(val place: SharePlace): Event

    }

    sealed interface Effect{
        data object HideTip: Effect
        data object SetNextTip: Effect
    }
}