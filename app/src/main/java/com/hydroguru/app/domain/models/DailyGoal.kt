package com.hydroguru.app.domain.models

import com.hydroguru.app.data.db.user.dailygoals.DailyGoalEntity


data class DailyGoal(
    val date: String,
    val goal: Int,
    val updatedAt: String
)

fun DailyGoal.toEntity(): DailyGoalEntity = DailyGoalEntity(
    date = date,
    goal = goal,
    updatedAt = updatedAt
)

fun DailyGoalEntity.toModel(): DailyGoal = DailyGoal(
    date = date,
    goal = goal,
    updatedAt = updatedAt
)