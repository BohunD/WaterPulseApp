package com.hydroguru.app.presentation.onboarding_2

import com.google.gson.reflect.TypeToken
import com.hydroguru.app.domain.models.OnboardingQuestion
import java.lang.reflect.Type

object OnboardingTypeHolder {
    val type: Type = object : TypeToken<List<OnboardingQuestion>>() {}.type
}