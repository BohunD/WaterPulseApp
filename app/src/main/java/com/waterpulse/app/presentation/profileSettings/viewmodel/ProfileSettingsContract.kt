package com.waterpulse.app.presentation.profileSettings.viewmodel

import com.google.firebase.auth.AuthCredential
import javax.annotation.concurrent.Immutable


interface ProfileSettingsContract {

    @Immutable
    data class State(
        val currentName: String = "",
        val tempName: String = "",
        val isGoogleConnected: Boolean = false,
        val isFacebookConnected: Boolean = false,
        val showDeleteAccountBottomSheet: Boolean = false,
        val showClearDataBottomSheet: Boolean = false,
        val showChangeUsernameDialog: Boolean = false,
        val changeUserNameSaveButtonEnabled: Boolean = true,
        val isLoading: Boolean = true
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
        data class ChangeUsernameDialogVisibility(val visible: Boolean): Event
        data object DismissUsernameDialog: Event

    }

    sealed interface Effect{
        data class ShowToast(val message: String): Effect
        data object GoToLogin : Effect

    }
}