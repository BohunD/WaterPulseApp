package com.waterpulse.app.presentation.reminderScreen.soundsScreen.viewmodel

import android.net.Uri
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Sound
import javax.annotation.concurrent.Immutable


interface SoundsScreenContract {
    @Immutable
    data class State(
        val selectedSound: Sound = Sound(name = "Default", resId = R.raw.sound1),
        val playingSoundIndex: Int = -1,
        val playingSoundName: String = "",
        val customSoundsList: List<Sound> = listOf()
        )

    sealed interface Event {
        data class SelectSound(val sound: Sound): Event
        data class SetPlayingSoundIndex(val index: Int, val name: String): Event
        data class UploadCustomSound(val name: String, val uri: Uri): Event
        data object GetData: Event
    }

    sealed interface Effect{

    }
}