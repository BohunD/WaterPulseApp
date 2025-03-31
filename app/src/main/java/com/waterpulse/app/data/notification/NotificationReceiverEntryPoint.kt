package com.waterpulse.app.data.notification

import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NotificationReceiverEntryPoint {
    fun sharedPreferencesRepository(): SharedPreferencesRepository
    fun getDatabaseRepository(): DatabaseRepository
    fun getAnalyticsManager(): AnalyticsManager
}