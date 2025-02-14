package com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.viewmodel

import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.firebase.auth.AuthCredential
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.homeScreen.viewmodel.DAILY
import java.time.LocalDateTime
import javax.annotation.concurrent.Immutable


interface HydrationTrackContract {
    @Immutable
    data class State (

        val daysOfChallenge: Int = 0,
        val challengeTargetDays: Int = 0

    )

    sealed interface Event {
        data object GetData: Event
    }

    sealed interface Effect {
    }
}