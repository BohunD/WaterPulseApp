package com.waterpulse.app.domain.repository


interface RemoteConfigRepository {
    suspend fun fetchTipsJson(): String
}