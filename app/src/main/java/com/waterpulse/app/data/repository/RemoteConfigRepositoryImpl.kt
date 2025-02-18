package com.waterpulse.app.data.repository

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.waterpulse.app.domain.repository.RemoteConfigRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val TIPS_KEY = "tips_json"
private const val ONBOARDING_QUESTIONS_KEY = "questions_json"

class RemoteConfigRepositoryImpl @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
) : RemoteConfigRepository {
    override suspend fun fetchTipsJson(): String {
        return try {
            remoteConfig.fetchAndActivate().await()
            remoteConfig.getString(TIPS_KEY)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    override suspend fun fetchOnboardingQuestionsJson(): String {
        return try {
            remoteConfig.fetchAndActivate().await()
            remoteConfig.getString(ONBOARDING_QUESTIONS_KEY)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}
