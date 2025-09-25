package com.hydroguru.app

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.facebook.FacebookSdk
import com.hydroguru.app.data.healthconnect.GoalUpdateScheduler
import com.hydroguru.app.data.healthconnect.GoalUpdateSchedulerWrapper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import pro.userx.UserX
import javax.inject.Inject
@HiltAndroidApp
class HydroGuruApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(Log.DEBUG)
            .build()

    override fun onCreate() {
        super.onCreate()

        try {
            GlobalScope.launch {
                GoalUpdateScheduler.scheduleGoalUpdateWork(this@HydroGuruApp,1)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}