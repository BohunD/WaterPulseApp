package com.waterpulse.app.domain.repository


interface RemoteConfigRepository {
    suspend fun fetchTipsJson(): String
    suspend fun fetchOnboardingQuestionsJson(): String
}