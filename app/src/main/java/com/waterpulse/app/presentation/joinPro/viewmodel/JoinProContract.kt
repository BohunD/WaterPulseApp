package com.waterpulse.app.presentation.joinPro.viewmodel

import javax.annotation.concurrent.Immutable

interface JoinProContract {
    @Immutable
    data class State(
        val isTrialAvailable: Boolean = false,
    )

    sealed interface Event{
        data class TryTrial(val onComplete: ()->Unit): Event

    }

    sealed interface Effect{

    }
}