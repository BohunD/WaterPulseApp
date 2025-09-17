package com.hydroguru.app.presentation.dataprivacy.viewmodel

import javax.annotation.concurrent.Immutable

interface DataPrivacyContract {
    @Immutable
    data class State(
        val firebaseAnalyticsAllowed: Boolean = true,
        val analyticsStorageAllowed: Boolean = true,
        val adStorageAllowed: Boolean = true,
        val adUserDataAllowed: Boolean = true,
        val adPersonalizationAllowed: Boolean = true
    )

    sealed interface Event {
        data object AllowFirebaseAnalytics: Event
        data object AllowAnalyticsStorage: Event
        data object AllowAdStorage: Event
        data object AllowAdUserData: Event
        data object AllowAdPersonalization: Event

    }

    sealed interface Effect{
    }
}