package com.hydroguru.app.presentation.widget

import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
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
