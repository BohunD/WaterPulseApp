package com.waterpulse.app.domain.repository

import com.waterpulse.app.domain.models.TipInfo

interface RemoteConfigRepository {
    suspend fun fetchTips(): List<TipInfo>
}