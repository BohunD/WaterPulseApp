package com.hydroguru.app.data.analytics

import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.domain.models.PushAction
import com.hydroguru.app.domain.models.PushType
import com.hydroguru.app.domain.models.SharePlace

interface AnalyticsManager {
    fun logShareClick(place: SharePlace)
    fun logTipClick(id: String)
    fun logTipUnlock(id: String)
    fun logWaterIntake()
    fun logGetProClick(place: GetProPlace)
    fun trackAdShown(place: AnalyticsEvent.AdPlace, type: AnalyticsEvent.AdType)
    fun trackPurchase(place: AnalyticsEvent.AdPlace, purchaseId: String, isPurchaseDone: Boolean = false)
    fun logBuyClick(subscriptionId: String, place: GetProPlace)
    fun logStartSession(isChallengeActive: Boolean)
    fun logLogin(source: LoginSource)
    fun logPushAction(action: PushAction, type: PushType)
    fun logPushPermission(success: Boolean)
}
