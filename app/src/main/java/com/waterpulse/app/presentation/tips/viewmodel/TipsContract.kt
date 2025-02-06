package com.waterpulse.app.presentation.tips.viewmodel


import com.waterpulse.app.domain.models.TipInfo
import javax.annotation.concurrent.Immutable


interface TipsContract {
    @Immutable
    data class State(
        val isProUser: Boolean = false,
        val currentTip: TipInfo?=null,
        val currentTipImage: String?=null,
        val tipImagesList: List<String> = listOf()
    )

    sealed interface Event {
        data object GetInfoFromDb : Event
        data class SetTipsCollectionItem(val tip: TipInfo): Event
        data class SetTipImageViewed(val image: String): Event
    }

    sealed interface Effect{

    }
}