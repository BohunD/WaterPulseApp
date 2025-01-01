package com.waterpulse.app.presentation.reminderScreen.soundsScreen.viewmodel

import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Sound
import javax.annotation.concurrent.Immutable


interface SoundsScreenContract {
    @Immutable
    data class State(
        val selectedSound: Sound = Sound(name = "Default", resId = R.raw.sound1),
        val playingSoundIndex: Int = -1,
        )

    sealed interface Event {
        data class SelectSound(val sound: Sound): Event
        data class SetPlayingSoundIndex(val index: Int): Event
    }

    sealed interface Effect{

    }
}