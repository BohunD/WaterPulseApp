package com.waterpulse.app.di

import android.content.Context
import androidx.room.Room
import com.waterpulse.app.data.db.AppDatabase
import com.waterpulse.app.data.repository.DatabaseRepositoryImpl
import com.waterpulse.app.domain.repository.DatabaseRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "water_pulse_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideDatabaseRepository(
        database: AppDatabase
    ): DatabaseRepository = DatabaseRepositoryImpl(database)
}
