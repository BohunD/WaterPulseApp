package com.hydroguru.app.data.healthconnect

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@HiltWorker
class GoalUpdateWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val databaseRepository: DatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        delay(1000)
        return try {
            val (goal, reasons) = GoalAdjustmentHelper.calculateAdjustedGoal(appContext,databaseRepository.getUser()?.dailyGoal?:1000)
            databaseRepository.insertDailyGoal(
                DailyGoal(
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    goal = goal,
                    updatedAt = ""
                )
            )
            sharedPreferencesRepository.saveGoalReasons(reasons)
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d("GoalUpdateWorker", "doWork catch. ${e.message}")
            Result.retry()
        }
    }

}