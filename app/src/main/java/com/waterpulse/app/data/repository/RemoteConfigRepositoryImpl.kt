package com.waterpulse.app.data.repository

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.get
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
    override suspend fun fetchTips(): List<TipInfo> {
        return try {
            remoteConfig.fetchAndActivate().await()
            val jsonString = remoteConfig.getString(KEY)
            val type = object : TypeToken<List<TipInfo>>() {}.type
            Gson().fromJson(jsonString, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
