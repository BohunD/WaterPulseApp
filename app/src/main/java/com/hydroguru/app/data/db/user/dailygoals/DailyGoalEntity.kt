package com.hydroguru.app.data.db.user.dailygoals

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "daily_goals"
)

data class DailyGoalEntity(
    @PrimaryKey(autoGenerate = false)
    val date: String,
    val goal: Int,
    val updatedAt: String
)
