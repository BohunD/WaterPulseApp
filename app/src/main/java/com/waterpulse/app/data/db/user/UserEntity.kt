package com.waterpulse.app.data.db.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.waterpulse.app.domain.models.Challenge
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.UserType

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val email: String,
    val photoUrl: String,
    val age: Int,
    val weight: Int,
    val dailyGoal: Int,
    val userType: UserType,
    val subscriptionType: SubscriptionType,
    val accountCreatedDateTime: String,
    val accountUpdatedDateTime: String,
    val currentChallengeStr: String,
    val completedChallengesStr: String,
    val waterMeasure: String ,
    val weightMeasure: String ,
    val timeFormat: String
    )

