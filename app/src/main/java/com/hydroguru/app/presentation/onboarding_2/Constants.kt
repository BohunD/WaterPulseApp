/*
package com.waterpulse.app.presentation.onboarding_2

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.google.gson.Gson
import com.waterpulse.app.presentation.onboarding_2.Constants.getQuestions

object Constants {
    fun getQuestions(*/
/*context: Context*//*
): List<OnboardingQuestion>{
        return listOf(
            OnboardingQuestion(
                title = "How Do You Feel Daily?",
                question = "How do you usually feel throughout the day?",
                optionsList = listOf(
                    Pair("Full of energy, no complaints","\uD83D\uDCAA"),
                    Pair("Sometimes tired, but mostly okay","\uD83D\uDE0E"),
                    Pair("Often sluggish or drained","\uD83D\uDE12"),
                    Pair("Struggle with focus or headaches","\uD83E\uDD75"),
                    Pair("Hard to answer","\uD83E\uDD28"),
                ),
                advice = "\uD83D\uDCA1 Even if you feel great, proper hydration keeps your energy level steady!"
            ),
            OnboardingQuestion(
                title = "Your Daily Habits",
                question = "Which of these sounds most like you?",
                optionsList = listOf(
                    Pair("I wake up feeling refreshed and ready to go","\uD83E\uDD29"),
                    Pair("I need coffee or tea to feel awake","☕\uFE0F"),
                    Pair("I feel slow in the morning and get tired by afternoon","\uD83D\uDC22"),
                    Pair("I often feel drained by the end of the day","\uD83D\uDE2E\u200D\uD83D\uDCA8"),
                    Pair("I don’t know","\uD83E\uDDD0"),
                ),
                advice = "\uD83D\uDCA1 Hydration plays a huge role in your energy and focus throughout the day"
            ),
            OnboardingQuestion(
                title = "How's Your Water Intake?",
                question = "How often do you drink water?",
                optionsList = listOf(
                    Pair("Regularly, I stay well-hydrated","\uD83E\uDEF6"),
                    Pair("I try but sometimes forget","\uD83D\uDE2C\uFE0F"),
                    Pair("I mostly drink other beverages","\uD83D\uDE42\u200D"),
                    Pair("I rarely think about it","\uD83E\uDD7A"),
                    Pair("Not sure","\uD83E\uDD2A"),
                ),
                advice = "\uD83D\uDCA1More water, more energy, more you. Let's make your hydration easier"
            ),

        )
    }

}
@Preview
@Composable
fun mainPrev(){
    val gson = Gson()
    val list = getQuestions()
    Log.e("JSON__",gson.toJson(list))
}
*/
