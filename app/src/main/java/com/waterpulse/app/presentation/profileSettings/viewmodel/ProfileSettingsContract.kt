package com.waterpulse.app.presentation.profileSettings.viewmodel

import com.google.firebase.auth.AuthCredential
import javax.annotation.concurrent.Immutable


interface ProfileSettingsContract {

    @Immutable
    data class State(
        val currentName: String = "",
        val isGoogleConnected: Boolean = false,
        val isFacebookConnected: Boolean = false,
        val buttonEnabled: Boolean = false,
        val showDeleteAccountBottomSheet: Boolean = false,
        val showClearDataBottomSheet: Boolean = false
    )

    sealed interface Event{
        data class SetName(val name: String): Event
        data class LinkWithCredentials(val credential: AuthCredential): Event
        data object SaveName: Event
        data object UnlinkGoogle: Event
        data object UnlinkFacebook: Event
        data object ClearData: Event
        data object DeleteAccount: Event
        data class ChangeDeleteAccountBottomSheetVisibility(val visible: Boolean): Event
        data class ChangeClearDataBottomSheetVisibility(val visible: Boolean): Event

    }

    sealed interface Effect{
        data class ShowToast(val message: String): Effect
        data object CloseScreen : Effect
        data object GoToLogin : Effect

    }
}