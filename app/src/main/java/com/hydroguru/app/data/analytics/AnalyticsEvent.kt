package com.hydroguru.app.data.analytics

object AnalyticsEvent {
    const val SHARE_CLICK = "wp_share_click"
    const val TIP_CLICK = "wp_tip_click"
    const val TIP_UNLOCK = "wp_tip_unlock"
    const val GET_PRO_CLICK = "wp_get_pro_click"
    const val BUY_CLICK = "wp_buy_click"
    const val START_SESSION = "wp_start_session"
    const val LOGIN = "wp_login"
    const val PUSH_ACTION = "wp_push_action"
    const val PUSH_PERMISSION = "wp_push_permission"
    const val SHOW_AD = "wp_ad_show"
    const val AD_PLACE = "wp_ad_place"
    const val AD_TYPE = "wp_ad_type"
    const val ADD_WATER_INTAKE = "wp_add_water_intake"

    const val CLICK_PURCHASE = "wp_purchase_click"
    const val DONE_PURCHASE = "wp_purchase_done"
    const val PURCHASE_ID = "wp_purchase_id"
    const val PURCHASE_PLACE = "wp_purchase_place"
    enum class AdType {
        INTERSTITIAL,
        REWARDED,
        NATIVE
    }

    enum class AdPlace(val value: String) {
        INTAKE_LIMIT_DIALOG("intake_limit_dialog"),
        STATS_CALCULATION("stats_calculation"),
        GOAL_CALCULATION("goal_calculation"),
        PRO_DIALOG("pro_dialog"),
        PRO_SCREEN("pro_screen"),
        PRO_SCREEN_ONE("pro_screen_one"),
        PRO_SCREEN_TWO("pro_screen_two"),
        TIPS_SCREEN("tips_screen"),
        SPLASH_SCREEN("splash_screen"),
        NOTIFICATION_SCREEN("notification_screen"),
        HISTORY_SCREEN("history_screen"),
    }
}
