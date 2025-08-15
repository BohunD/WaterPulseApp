package com.hydroguru.app.presentation.onboarding_2.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hydroguru.app.domain.repository.RemoteConfigRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.domain.models.OnboardingQuestion
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.lang.reflect.Type

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
) : ViewModel(),
    UnidirectionalViewModel<OnboardingContract.State, OnboardingContract.Event, OnboardingContract.Effect> by mvi(
        OnboardingContract.State()
    ) {

    override fun event(event: OnboardingContract.Event) = when (event) {
        OnboardingContract.Event.GoToPersonalizedSetup -> goToPersonalizedSetup()

        OnboardingContract.Event.GoToSetupQuickly -> goToSetupQuickly()
    }

    private fun goToPersonalizedSetup() {
        viewModelScope.launch(Dispatchers.IO) {
            emitSideEffect(
                effect = OnboardingContract.Effect.GoToPersonalizedSetup
            )
        }
    }

    private fun goToSetupQuickly() {
        viewModelScope.launch(Dispatchers.IO) {
            val randomNumber = (100..999).random()
            databaseRepository.addUser(
                User(username = generateTempUsername(), age = 25)
            )
            emitSideEffect(
                effect = OnboardingContract.Effect.GoToSetupQuickly
            )
        }
    }

    fun generateTempUsername(): String {
        val adjectives = listOf("Brisk", "Fresh", "Sunny", "Swift", "Cool", "Mighty")
        val nouns = listOf("Wave", "Stream", "River", "Splash", "Drop", "Fountain")
        val adj = adjectives.random()
        val noun = nouns.random()
        val number = (100..999).random()
        return "$adj$noun$number"
    }
}