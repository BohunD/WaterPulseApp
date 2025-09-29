package com.hydroguru.app.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.analytics.AnalyticsManagerImpl
import com.hydroguru.app.data.analytics.RemoteConfigManager
import com.hydroguru.app.data.db.AppDatabase
import com.hydroguru.app.data.healthconnect.GoalUpdateSchedulerWrapper
import com.hydroguru.app.data.notification.BootReceiver
import com.hydroguru.app.data.notification.NotificationScheduler
import com.hydroguru.app.data.repository.AuthenticationRepositoryImpl
import com.hydroguru.app.data.repository.DatabaseRepositoryImpl
import com.hydroguru.app.data.repository.FirebaseDatabaseRepositoryImpl
import com.hydroguru.app.data.repository.ReminderRepositoryImpl
import com.hydroguru.app.data.repository.RemoteConfigRepositoryImpl
import com.hydroguru.app.data.repository.SharedPreferencesRepositoryImpl
import com.hydroguru.app.domain.repository.AuthenticationRepository
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.ReminderRepository
import com.hydroguru.app.domain.repository.RemoteConfigRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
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
        )
            .addMigrations(MIGRATION_9_10)
            .build()
    }


    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(database: SupportSQLiteDatabase) {

            try {
                database.execSQL("ALTER TABLE daily_goals RENAME TO daily_goals_old")
            } catch (e: Exception) {
            }

            database.execSQL(
                "ALTER TABLE record ADD COLUMN clientRecordId TEXT NOT NULL DEFAULT ''"
            )
            database.execSQL(
                "ALTER TABLE record ADD COLUMN healthConnectRecordId TEXT NOT NULL DEFAULT ''"
            )

            database.execSQL(
                """
            CREATE TABLE IF NOT EXISTS daily_goals (
                date TEXT PRIMARY KEY NOT NULL,
                goal INTEGER NOT NULL,
                updatedAt TEXT NOT NULL
            )
            """.trimIndent()
            )

            try {
                database.execSQL(
                    """
                INSERT OR IGNORE INTO daily_goals (date, goal, updatedAt)
                SELECT date, goal, updatedAt FROM daily_goals_old
                """.trimIndent()
                )
                database.execSQL("DROP TABLE daily_goals_old")
            } catch (e: Exception) {
                try {
                    database.execSQL(
                        """
                    INSERT INTO daily_goals (date, goal, updatedAt)
                    SELECT date('now'), dailyGoal, datetime('now')
                    FROM user
                    """.trimIndent()
                    )
                } catch (ignored: Exception) {
                }
            }

            database.execSQL(
                """
            INSERT OR IGNORE INTO daily_goals (date, goal, updatedAt)
            SELECT date('now'), 1000, datetime('now')
            WHERE NOT EXISTS (SELECT 1 FROM daily_goals)
            """.trimIndent()
            )

            database.execSQL(
                """
            CREATE TABLE IF NOT EXISTS user_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                username TEXT NOT NULL,
                email TEXT NOT NULL,
                photoUrl TEXT NOT NULL,
                age INTEGER NOT NULL,
                weight INTEGER NOT NULL,
                dailyGoal INTEGER NOT NULL,
                userType TEXT NOT NULL,
                subscriptionType TEXT NOT NULL,
                accountCreatedDateTime TEXT NOT NULL,
                accountUpdatedDateTime TEXT NOT NULL,
                currentChallengeStr TEXT NOT NULL,
                completedChallengesStr TEXT NOT NULL,
                waterMeasure TEXT NOT NULL,
                weightMeasure TEXT NOT NULL,
                timeFormat TEXT NOT NULL
            )
            """.trimIndent()
            )

            try {
                database.execSQL(
                    """
                INSERT INTO user_new (
                    id, username, email, photoUrl, age, weight, dailyGoal, userType, subscriptionType,
                    accountCreatedDateTime, accountUpdatedDateTime, currentChallengeStr,
                    completedChallengesStr, waterMeasure, weightMeasure, timeFormat
                )
                SELECT id, username, email, photoUrl, age, weight, dailyGoal, userType, subscriptionType,
                       accountCreatedDateTime, accountUpdatedDateTime, currentChallengeStr,
                       completedChallengesStr, waterMeasure, weightMeasure, timeFormat
                FROM user
                """.trimIndent()
                )
                database.execSQL("DROP TABLE user")
            } catch (ignored: Exception) {
            }

            database.execSQL("ALTER TABLE user_new RENAME TO user")
        }
    }




    @Provides
    fun provideDatabaseRepository(
        database: AppDatabase,
        @ApplicationContext context: Context
    ): DatabaseRepository = DatabaseRepositoryImpl(database, context)

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideGoalUpdateScheduler(
        @ApplicationContext context: Context,
        workManager: WorkManager
    ): GoalUpdateSchedulerWrapper {
        return GoalUpdateSchedulerWrapper(context, workManager)
    }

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
    ): BootReceiver {
        return BootReceiver()
    }

    @Provides
    @Singleton
    fun provideNotificationScheduler(
        @ApplicationContext context: Context,
    ): NotificationScheduler {
        return NotificationScheduler(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseRemoteConfig(): FirebaseRemoteConfig {
        return Firebase.remoteConfig.apply {
            setConfigSettingsAsync(remoteConfigSettings {
                minimumFetchIntervalInSeconds = 3600
            })
        }
    }

    @Provides
    @Singleton
    fun provideRemoteConfigRepository(remoteConfig: FirebaseRemoteConfig): RemoteConfigRepository {
        return RemoteConfigRepositoryImpl(remoteConfig)
    }

    @Provides
    @Singleton
    fun provideAnalyticsManager(@ApplicationContext context: Context): AnalyticsManager {
        return AnalyticsManagerImpl(context)
    }

    @Provides
    @Singleton
    fun provideRemoteConfigManager(
        sharedPreferences: SharedPreferences
    ): RemoteConfigManager {
        return RemoteConfigManager( sharedPreferences)
    }

    /*@Provides
    fun provideWidgetRepository(database: AppDatabase): WidgetRepository {
        return WidgetRepository(database.recordDao())
    }
    @Provides
    @Singleton
    fun provideWidgetUpdater(
        @ApplicationContext context: Context,
        widgetRepository: WidgetRepository
    ): WidgetUpdater {
        return WidgetUpdater(context, widgetRepository)
    }*/

}
