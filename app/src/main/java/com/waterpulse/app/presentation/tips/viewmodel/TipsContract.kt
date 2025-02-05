package com.waterpulse.app.presentation.tips.viewmodel


import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.homeScreen.views.TipsCollectionItem
import javax.annotation.concurrent.Immutable


interface TipsContract {
    @Immutable
    data class State(
        val isProUser: Boolean = false,
        val currentTip: TipInfo?=null,
        val currentTipsCollectionItem: TipsCollectionItem?=null,
        val tipsList: List<TipInfo> = listOf()
    )

    sealed interface Event {
        data object GetInfoFromDb : Event
        data class SetTipsCollectionItem(val tipsCollectionItem: TipsCollectionItem): Event
        data class SetTipViewed(val tipInfo: TipInfo): Event
    }

    sealed interface Effect{

    }
}