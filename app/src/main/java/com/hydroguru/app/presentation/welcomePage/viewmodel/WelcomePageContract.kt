package com.hydroguru.app.presentation.welcomePage.viewmodel

import androidx.compose.runtime.Immutable
import com.google.firebase.auth.AuthCredential
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.presentation.welcomePage.LanguageModel

interface WelcomePageContract {

    @Immutable
    data class State(
        val isLoading: Boolean = false,
        val loginSource: LoginSource?=null,
        val initialLanguage: LanguageModel = LanguageModel.ENGLISH,
        val selectedLanguage: LanguageModel = LanguageModel.ENGLISH,
        val showSelectLanguageBottomSheet: Boolean = false,
        val currentSelectLanguageSearchQuery: String = "",
        val currentLanguagesList: List<LanguageModel> = LanguageModel.entries
    )

    sealed interface Event{
        data class LogInWithCredential(val credential: AuthCredential): Event
        data class SetLoginSource(val source: LoginSource): Event
        data class SetIsLoading(val isLoading: Boolean): Event
        data class ChangeLanguageBottomSheetVisibility(val visible: Boolean): Event
        data class SelectLanguage(val language: LanguageModel): Event
        data class ChangeSelectLanguageSearchQuery(val query: String): Event
    }

    sealed interface Effect{
        data class ShowToast(val message: String) : Effect
        data object OpenHomeScreen : Effect
        data object OpenSelectOnboardingTypeScreen : Effect
    }
}