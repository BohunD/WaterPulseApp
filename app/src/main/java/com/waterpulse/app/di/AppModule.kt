package com.waterpulse.app.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.waterpulse.app.data.db.AppDatabase
import com.waterpulse.app.data.notification.AddWaterReceiver
import com.waterpulse.app.data.notification.BootReceiver
import com.waterpulse.app.data.notification.NotificationReceiver
import com.waterpulse.app.data.notification.NotificationScheduler
import com.waterpulse.app.data.repository.AuthenticationRepositoryImpl
import com.waterpulse.app.data.repository.DatabaseRepositoryImpl
import com.waterpulse.app.data.repository.FirebaseDatabaseRepositoryImpl
import com.waterpulse.app.data.repository.ReminderRepositoryImpl
import com.waterpulse.app.data.repository.SharedPreferencesRepositoryImpl
import com.waterpulse.app.domain.repository.AuthenticationRepository
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.ReminderRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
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
        ).addMigrations(AppDatabase.MIGRATION_3_4)
            .build()
    }

    @Provides
    @Singleton
    fun provideDatabaseRepository(
        database: AppDatabase,
    ): DatabaseRepository = DatabaseRepositoryImpl(database)

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideAuthenticationRepository(
        firebaseAuth: FirebaseAuth,
    ): AuthenticationRepository = AuthenticationRepositoryImpl(firebaseAuth)

    @Provides
    @Singleton
    fun provideFirebaseDatabaseRepository(): FirebaseDatabaseRepository =
        FirebaseDatabaseRepositoryImpl()

    @Provides
    @Singleton
    fun provideSharedPreferencesRepository(
        sharedPreferences: SharedPreferences,
    ): SharedPreferencesRepository {
        return SharedPreferencesRepositoryImpl(sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(
            "water_pulse_shared_preferences",
            Context.MODE_PRIVATE
        )
    }

    @Provides
    @Singleton
    fun provideReminderRepository(
        @ApplicationContext context: Context,
        notificationScheduler: NotificationScheduler,
    ): ReminderRepository {
        return ReminderRepositoryImpl(context, notificationScheduler)
    }

    @Provides
    @Singleton
    fun provideBootReceiver(
        databaseRepository: DatabaseRepository,
    ): BootReceiver {
        return BootReceiver(databaseRepository)
    }

    @Provides
    @Singleton
    fun provideNotificationScheduler(
        @ApplicationContext context: Context,
    ): NotificationScheduler {
        return NotificationScheduler(context)
    }



}
