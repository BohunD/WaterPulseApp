package com.hydroguru.app.data.healthconnect

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.hydroguru.app.data.db.AppDatabase
import com.hydroguru.app.data.repository.DatabaseRepositoryImpl
import com.hydroguru.app.domain.repository.DatabaseRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


class GoalUpdateSchedulerWrapper(
    private val context: Context,
    private val workManager: WorkManager
) {
    fun start(intervalHours: Long = 1) {
        val request = PeriodicWorkRequestBuilder<GoalUpdateWorker>(
            intervalHours, TimeUnit.HOURS
        ).build()

        workManager.enqueueUniquePeriodicWork(
            "GoalUpdateWork",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
