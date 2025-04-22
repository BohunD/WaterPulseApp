package com.waterpulse.app.presentation.widget

import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppWidgetEntryPoint {
    fun databaseRepository(): DatabaseRepository
    fun sharedPreferencesRepository(): SharedPreferencesRepository
    fun firebaseDatabaseRepository(): FirebaseDatabaseRepository
   // fun trigger(): () -> Unit
}
