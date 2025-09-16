package com.hydroguru.app.data.db.user.dailygoals

import androidx.room.*

@Dao
interface DailyGoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyGoal(entity: DailyGoalEntity)

    @Update
    suspend fun updateDailyGoal(entity: DailyGoalEntity)

    @Query("SELECT * FROM daily_goals WHERE date = :date LIMIT 1")
    suspend fun getDailyGoalForDate(date: String): DailyGoalEntity?

    @Query("SELECT * FROM daily_goals")
    suspend fun getDailyGoals(): List<DailyGoalEntity>

    @Query("DELETE FROM daily_goals")
    suspend fun clearGoalsForUser()

    @Query("SELECT * FROM daily_goals ORDER BY date DESC LIMIT 1")
    suspend fun getLastDailyGoal(): DailyGoalEntity?
}
