package com.waterpulse.app.data.analytics

import android.content.Context
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.waterpulse.app.domain.models.GetProPlace
import com.waterpulse.app.domain.models.LoginSource
import com.waterpulse.app.domain.models.PushAction
import com.waterpulse.app.domain.models.PushType
import com.waterpulse.app.domain.models.SharePlace
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val firebaseAnalytics: FirebaseAnalytics by lazy {
        FirebaseAnalytics.getInstance(context)
    }

    fun logShareClick(place: SharePlace) {
        logEvent(AnalyticsEvent.SHARE_CLICK, "place" to place.name.lowercase())
    }

    fun logTipClick(id: String) {
        logEvent(AnalyticsEvent.TIP_CLICK, "id" to id)
    }

    fun logTipUnlock(id: String) {
        logEvent(AnalyticsEvent.TIP_UNLOCK, "id" to id)
    }

    fun logGetProClick(place: GetProPlace) {
        logEvent(AnalyticsEvent.GET_PRO_CLICK, "place" to place.name.lowercase())
    }

    fun logBuyClick(subscriptionId: String, place: GetProPlace) {
        logEvent(
            AnalyticsEvent.BUY_CLICK,
            "subscription_id" to subscriptionId,
            "place" to place.name.lowercase()
        )
    }

    fun logStartSession(isChallengeActive: Boolean) {
        logEvent(AnalyticsEvent.START_SESSION, "isChalangeActive" to isChallengeActive)
    }

    fun logLogin(source: LoginSource) {
        logEvent(AnalyticsEvent.LOGIN, "source" to source.name.lowercase())
    }

    fun logPushAction(action: PushAction, type: PushType) {
        logEvent(
            AnalyticsEvent.PUSH_ACTION,
            "action" to action.name.lowercase(),
            "type" to type.name.lowercase()
        )
    }

    fun logPushPermission(success: Boolean) {
        logEvent(AnalyticsEvent.PUSH_PERMISSION, "success" to success)
    }

    private fun logEvent(name: String, vararg params: Pair<String, Any?>) {
        val bundle = android.os.Bundle().apply {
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
        Log.d("ANALYTICS", "Logged: $name, Params: ${params.toList()}")
    }
}
