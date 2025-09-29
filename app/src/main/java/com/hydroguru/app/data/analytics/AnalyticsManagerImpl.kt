package com.hydroguru.app.data.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.domain.models.PushAction
import com.hydroguru.app.domain.models.PushType
import com.hydroguru.app.domain.models.SharePlace
import dagger.hilt.android.qualifiers.ApplicationContext
import pro.userx.UserX
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsManagerImpl @Inject constructor(@ApplicationContext private val context: Context): AnalyticsManager {

    private val firebaseAnalytics: FirebaseAnalytics by lazy {
        FirebaseAnalytics.getInstance(context)
    }

    override fun logShareClick(place: SharePlace) {
        logEvent(AnalyticsEvent.SHARE_CLICK, "place" to place.name.lowercase())
    }

    override fun logTipClick(id: String) {
        logEvent(AnalyticsEvent.TIP_CLICK, "id" to id)
    }

    override fun logTipUnlock(id: String) {
        logEvent(AnalyticsEvent.TIP_UNLOCK, "id" to id)
    }

    override fun logWaterIntake() {
        logEvent(AnalyticsEvent.ADD_WATER_INTAKE)
    }


    override fun logGetProClick(place: GetProPlace) {
        logEvent(AnalyticsEvent.GET_PRO_CLICK, "place" to place.name.lowercase())
    }

    override fun trackAdShown(place: AnalyticsEvent.AdPlace, type: AnalyticsEvent.AdType) {
        Log.d(
            "AdAnalytics",
            "Ad shown | place=${place.name.lowercase()}, type=${type.name.lowercase()}"
        )

        logEvent(
            AnalyticsEvent.SHOW_AD,
            AnalyticsEvent.AD_PLACE to place.name.lowercase(),
            AnalyticsEvent.AD_TYPE to type.name.lowercase()
        )
    }

    override fun trackPurchase(
        place: AnalyticsEvent.AdPlace,
        purchaseId: String,
        isPurchaseDone: Boolean
    ) {
        Log.d(
            "AdAnalytics",
            "Purchase clicked | place=${place.name.lowercase()}, purchaseId=$purchaseId"
        )
        logEvent(
            if (isPurchaseDone) AnalyticsEvent.DONE_PURCHASE else AnalyticsEvent.CLICK_PURCHASE,
            AnalyticsEvent.PURCHASE_PLACE to place.name.lowercase(),
            AnalyticsEvent.PURCHASE_ID to purchaseId
        )
    }

    override fun logBuyClick(subscriptionId: String, place: GetProPlace) {
        logEvent(
            AnalyticsEvent.BUY_CLICK,
            "subscription_id" to subscriptionId,
            "place" to place.name.lowercase()
        )
    }

    override fun logStartSession(isChallengeActive: Boolean) {
        logEvent(AnalyticsEvent.START_SESSION, "isChallengeActive" to isChallengeActive)
    }

    override fun logLogin(source: LoginSource) {
        logEvent(AnalyticsEvent.LOGIN, "source" to source.name.lowercase())
    }

    override fun logPushAction(action: PushAction, type: PushType) {
        logEvent(
            AnalyticsEvent.PUSH_ACTION,
            "action" to action.name.lowercase(),
            "type" to type.name.lowercase()
        )
    }

    override fun logPushPermission(success: Boolean) {
        logEvent(AnalyticsEvent.PUSH_PERMISSION, "success" to success)
    }

    private fun logEvent(name: String, vararg params: Pair<String, Any?>) {
        if (params.isEmpty()) {
            firebaseAnalytics.logEvent(name, null)
            Log.d("ANALYTICS", "Logged: $name, No params")
            return
        }

        val bundle = Bundle().apply {
            params.forEach { (key, value) ->
                when (value) {
                    is String -> putString(key, value)
                    is Boolean -> putBoolean(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Double -> putDouble(key, value)
                }
            }
        }

        firebaseAnalytics.logEvent(name, bundle)

        UserX.addEvent(name, toHashMap(*params))

    }

    private fun toHashMap(vararg params: Pair<String, Any?>): HashMap<String, String> {
        return params.associate { (key, value) ->
            key to (value?.toString() ?: "")
        } as HashMap<String, String>
    }

}
