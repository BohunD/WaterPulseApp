package com.hydroguru.app.domain.repository


interface RemoteConfigRepository {
    suspend fun fetchTipsJson(): String

    suspend fun fetchOnboardingQuestionsJson(): String

    suspend fun fetchDiscountCodeJson(): String

    suspend fun fetchShowGuide(): Boolean
}