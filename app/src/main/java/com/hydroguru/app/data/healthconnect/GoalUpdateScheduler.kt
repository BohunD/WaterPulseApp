package com.hydroguru.app.data.healthconnect

import android.content.Context
import android.util.Log
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.asFlow
import androidx.work.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.util.concurrent.TimeUnit

object GoalUpdateScheduler {

    suspend fun scheduleGoalUpdateWork(context: Context, intervalHours: Long = 1) {
        delay(1000)

        val workRequest = PeriodicWorkRequestBuilder<GoalUpdateWorker>(
            intervalHours, TimeUnit.HOURS,
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "GoalUpdateWork",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )

        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkLiveData("GoalUpdateWork")
            .asFlow()
            .collectLatest { infos ->
                infos.forEach { info ->
                    Log.d("GoalUpdateScheduler", "Work status: ${info}")
                }
            }
    }

    fun runOnce(context: Context) {
        val oneTimeWork = OneTimeWorkRequestBuilder<GoalUpdateWorker>().build()
        WorkManager.getInstance(context).enqueue(oneTimeWork)
    }
}
