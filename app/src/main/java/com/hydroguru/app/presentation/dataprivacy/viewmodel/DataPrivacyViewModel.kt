package com.hydroguru.app.presentation.dataprivacy.viewmodel

import androidx.lifecycle.ViewModel
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DataPrivacyViewModel
    @Inject
    constructor() :
    ViewModel(),
        UnidirectionalViewModel<DataPrivacyContract.State, DataPrivacyContract.Event, DataPrivacyContract.Effect> by mvi(
            DataPrivacyContract.State(),
        ) {
        override fun event(event: DataPrivacyContract.Event) =
            when (event) {
                DataPrivacyContract.Event.AllowAdStorage -> {
                    updateUiState {
                        copy(adStorageAllowed = !state.value.adStorageAllowed)
                    }
                }

                DataPrivacyContract.Event.AllowAdUserData -> {
                    updateUiState {
                        copy(adUserDataAllowed = !state.value.adUserDataAllowed)
                    }
                }

                DataPrivacyContract.Event.AllowAnalyticsStorage -> {
                    updateUiState {
                        copy(analyticsStorageAllowed = !state.value.analyticsStorageAllowed)
                    }
                }

                DataPrivacyContract.Event.AllowFirebaseAnalytics -> {
                    updateUiState{
                        copy(firebaseAnalyticsAllowed = !state.value.firebaseAnalyticsAllowed)
                    }
                }
                DataPrivacyContract.Event.AllowAdPersonalization -> {
                    updateUiState{
                        copy(adPersonalizationAllowed = !state.value.adPersonalizationAllowed)
                    }
                }
            }
    }
