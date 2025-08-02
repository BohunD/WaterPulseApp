package com.hydroguru.app.domain.models

data class OnboardingQuestion(
    val title: String,
    val question: String,
    val optionsList: List<Pair<String, String>>,
    val advice: String,
)