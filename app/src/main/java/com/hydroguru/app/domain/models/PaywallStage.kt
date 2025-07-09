package com.hydroguru.app.domain.models

enum class PaywallStage {
    LIGHT, // 0–3 days
    NORMAL_NO_LIFETIME, // 3–7 days
    NORMAL_WITH_LIFETIME // 7+ days
}