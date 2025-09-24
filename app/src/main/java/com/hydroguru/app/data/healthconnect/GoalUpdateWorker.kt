package com.hydroguru.app.data.healthconnect

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltWorker
class GoalUpdateWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val databaseRepository: DatabaseRepository
) : CoroutineWorker(appContext, workerParams) {
init {
    Log.d("GoalUpdateWorker22", "init")

}
    override suspend fun doWork(): Result {
        delay(1000)
        return try {
            val (goal, reasons) = GoalAdjustmentHelper.calculateAdjustedGoal(databaseRepository.getUser()?.dailyGoal?:1000)
            databaseRepository.insertDailyGoal(
                DailyGoal(
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    goal = goal,
                    updatedAt = ""
                )
            )
            Log.d("GoalUpdateWorker", "doWork try. Reasons: $reasons")
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d("GoalUpdateWorker", "doWork catch. ${e.message}")
            Result.retry()
        }
    }

}