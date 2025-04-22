package com.waterpulse.app.domain.models

enum class PushAction { CLICK, SHOW }

enum class PushType { DRINK, CHALLENGE, TIPS }

enum class LoginSource {
    GOOGLE, FACEBOOK
}

enum class GetProPlace {
    HOME, SETUP_DAILY_GOAL, PROFILE, CALCULATE_GOAL_DIALOG, REMINDER, WIDGET_SETTINGS
}

enum class SharePlace {
    TIPS, GOAL_ACHIEVED_DIALOG,  HALF_GOAL_ACHIEVED_DIALOG, TOTAL_DRANK, PROFILE, CHALLENGE
}