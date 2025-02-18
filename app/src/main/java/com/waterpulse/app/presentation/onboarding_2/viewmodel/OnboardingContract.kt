package com.waterpulse.app.presentation.onboarding_2.viewmodel

import com.waterpulse.app.presentation.onboarding_2.OnboardingQuestion
import javax.annotation.concurrent.Immutable

interface OnboardingContract {
    @Immutable
    data class State(
        val allQuestions: List<OnboardingQuestion> = listOf(),
        val currentPage: Int = 0,
        val currentQuestion: OnboardingQuestion?=null,
        val selectedOption: Pair<String, String>?=null,
        val buttonEnabled: Boolean = false,
        val answersMap: Map<OnboardingQuestion, Pair<String,String>> = mapOf()
    )

    sealed interface Event{
        data class SelectOption(val option: Pair<String, String>): Event
        data object SetNext: Event
        data object SetPrevious: Event
    }

    sealed interface Effect{
    }
}