package com.hydroguru.app.domain.models

data class OnboardingQuestion(
    val title: String? = null,
    val question: String? = null,
    val optionsList: List<CustomPair<String, String>>?,
    val advice: String? = null,
)