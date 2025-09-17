package com.hydroguru.app.data.repository

import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.hydroguru.app.domain.repository.RemoteConfigRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val TIPS_KEY = "tips_json"
private const val ONBOARDING_QUESTIONS_KEY = "questions_json"
private const val DISCOUNT_CODE_KEY = "discount_code_json"
private const val SHOW_GUIDE_KEY = "show_guide"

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

    override suspend fun fetchDiscountCodeJson(): String {
        val json =  try {
            remoteConfig.fetchAndActivate().await()
            remoteConfig.getString(DISCOUNT_CODE_KEY)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }

        Log.d("DISCOUNT_JSON", json.toString())

        return json
    }

    override suspend fun fetchShowGuide(): Boolean {
        return try {
            remoteConfig.fetchAndActivate().await()
            val value = if (remoteConfig.all.containsKey(SHOW_GUIDE_KEY)) {
                remoteConfig.getBoolean(SHOW_GUIDE_KEY)
            } else {
                true
            }

            value
        } catch (e: Exception) {
            e.printStackTrace()
            true
        }
    }
}
