package com.waterpulse.app.presentation.aboutApp.viewmodel

import javax.annotation.concurrent.Immutable

interface AboutAppContract {
    @Immutable
    data class State(
        val showEmailSender: Boolean = false
    )

    sealed interface Event {
        data class SetEmailSenderVisibility(val visible: Boolean): Event

    }

    sealed interface Effect{

    }
}