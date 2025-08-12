package com.hydroguru.app.presentation.onboarding_2.viewmodel

import com.hydroguru.app.domain.models.OnboardingQuestion
import javax.annotation.concurrent.Immutable

interface OnboardingContract {
    @Immutable
    data class State(
        val isLoading: Boolean = false
    )

    sealed interface Event{
        data object GoToSetupQuickly: Event
        data object GoToPersonalizedSetup: Event
    }

    sealed interface Effect{
        data object GoToSetupQuickly: Effect
        data object GoToPersonalizedSetup: Effect
    }
}