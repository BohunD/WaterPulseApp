package com.waterpulse.app.presentation.onboarding_2.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.waterpulse.app.domain.repository.RemoteConfigRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.presentation.onboarding_2.OnboardingQuestion
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
) : ViewModel(),
    UnidirectionalViewModel<OnboardingContract.State, OnboardingContract.Event, OnboardingContract.Effect> by mvi(
        OnboardingContract.State()
    ) {
        private val gson = Gson()

    override fun event(event: OnboardingContract.Event) = when (event) {
        OnboardingContract.Event.SetNext -> {
            setNextPage()
        }

        is OnboardingContract.Event.SelectOption -> {
            selectOption(event.option)
        }

        OnboardingContract.Event.SetPrevious -> {
            setPreviousPage()
        }
    }

    init {
        fetchData()
    }

    private fun fetchData() {
        try {
            viewModelScope.launch(Dispatchers.IO) {
                val questionsJson = remoteConfigRepository.fetchOnboardingQuestionsJson()

                val type = object : TypeToken<List<OnboardingQuestion>>() {}.type
                val questions: List<OnboardingQuestion> = gson.fromJson(questionsJson, type)

                withContext(Dispatchers.Main) {
                    updateUiState {
                        copy(allQuestions = questions, buttonEnabled = true)
                    }
                }
            }
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    private fun selectOption(option: Pair<String, String>) {
        updateUiState {
            copy(buttonEnabled = true, selectedOption = option)
        }
    }

    private fun setPreviousPage(){
        val newPage = state.value.currentPage - 1
        val currentQuestion = if(newPage>state.value.allQuestions.size || newPage==0)
            null
        else state.value.allQuestions[newPage-1]
        val selectedOption = state.value.answersMap[currentQuestion]
        updateUiState {
            copy(buttonEnabled = if(newPage==0) true else selectedOption!=null, currentPage = newPage, selectedOption = selectedOption, currentQuestion = currentQuestion)
        }
    }
    private fun setNextPage() {
        val newPage = state.value.currentPage + 1
        if(newPage>1&& newPage<state.value.allQuestions.size+2){
            val mapCopy = state.value.answersMap.toMutableMap()
            if(state.value.currentQuestion!=null&& state.value.selectedOption!=null){
                mapCopy[state.value.currentQuestion!!] = state.value.selectedOption!!
            }
            updateUiState { copy(answersMap = mapCopy) }
        }else if(newPage==state.value.allQuestions.size+2){
            saveToSharedPreferences()
        }
        val currentQuestion = if(newPage>state.value.allQuestions.size)
            null
        else state.value.allQuestions[newPage-1]
        val selectedOption = state.value.answersMap[currentQuestion]

        updateUiState {
            copy(buttonEnabled = selectedOption!=null, currentPage = newPage, selectedOption = selectedOption, currentQuestion = currentQuestion)
        }

    }

    private fun saveToSharedPreferences(){
        val answersJson = gson.toJson(state.value.answersMap)
        try {
            sharedPreferencesRepository.saveOnboardingAnswersJson(answersJson)
        }catch (e:Exception){
            e.printStackTrace()
        }
    }
}