package com.waterpulse.app.data.repository

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.domain.repository.RemoteConfigRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val KEY = "tips_json"

class RemoteConfigRepositoryImpl @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig
): RemoteConfigRepository {
    override suspend fun fetchTipsJson(): String{
        return try {
            remoteConfig.fetchAndActivate().await()
            remoteConfig.getString(KEY)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}
