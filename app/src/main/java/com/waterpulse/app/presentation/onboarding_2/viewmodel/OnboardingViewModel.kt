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
        viewModelScope.launch(Dispatchers.IO) {

            try {
                val questionsJson = remoteConfigRepository.fetchOnboardingQuestionsJson()
                //val questionsJson = "[   {\"advice\":\"\uD83D\uDCA1 Even if you feel great, proper hydration keeps your energy level steady!\",\"optionsList\":[{\"first\":\"Full of energy, no complaints\",\"second\":\"\uD83D\uDCAA\"},{\"first\":\"Sometimes tired, but mostly okay\",\"second\":\"\uD83D\uDE0E\"},{\"first\":\"Often sluggish or drained\",\"second\":\"\uD83D\uDE12\"},{\"first\":\"Struggle with focus or headaches\",\"second\":\"\uD83E\uDD75\"},{\"first\":\"Hard to answer\",\"second\":\"\uD83E\uDD28\"}],\"question\":\"How do you usually feel throughout the day?\",\"title\":\"How Do You Feel Daily?\"},   {\"advice\":\"\uD83D\uDCA1 Hydration plays a huge role in your energy and focus throughout the day\",\"optionsList\":[{\"first\":\"I wake up feeling refreshed and ready to go\",\"second\":\"\uD83E\uDD29\"},{\"first\":\"I need coffee or tea to feel awake\",\"second\":\"☕\uFE0F\"},{\"first\":\"I feel slow in the morning and get tired by afternoon\",\"second\":\"\uD83D\uDC22\"},{\"first\":\"I often feel drained by the end of the day\",\"second\":\"\uD83D\uDE2E\u200D\uD83D\uDCA8\"},{\"first\":\"I don’t know\",\"second\":\"\uD83E\uDDD0\"}],\"question\":\"Which of these sounds most like you?\",\"title\":\"Your Daily Habits\"},   {\"advice\":\"\uD83D\uDCA1More water, more energy, more you. Let\\u0027s make your hydration easier\",\"optionsList\":[{\"first\":\"Regularly, I stay well-hydrated\",\"second\":\"\uD83E\uDEF6\"},{\"first\":\"I try but sometimes forget\",\"second\":\"\uD83D\uDE2C\uFE0F\"},{\"first\":\"I mostly drink other beverages\",\"second\":\"\uD83D\uDE42\u200D\"},{\"first\":\"I rarely think about it\",\"second\":\"\uD83E\uDD7A\"},{\"first\":\"Not sure\",\"second\":\"\uD83E\uDD2A\"}],\"question\":\"How often do you drink water?\",\"title\":\"How\\u0027s Your Water Intake?\"} ]"

                val type = object : TypeToken<List<OnboardingQuestion>>() {}.type
                val questions: List<OnboardingQuestion> = gson.fromJson(questionsJson, type)

                withContext(Dispatchers.Main) {
                    updateUiState {
                        copy(allQuestions = questions, buttonEnabled = true)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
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