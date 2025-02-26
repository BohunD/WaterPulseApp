package com.waterpulse.app.domain.models

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.waterpulse.app.data.db.user.UserEntity

data class User(
    val id: String = "",
    val username: String ="",
    val email: String ="",
    val photoUrl: String ="",
    val age: Int =0,
    val weight: Int=0,
    val dailyGoal: Int=0,
    val userType: UserType=UserType.GUEST,
    val subscriptionType: SubscriptionType=SubscriptionType.FREE,
    val accountCreatedDateTime: String="",
    val accountUpdatedDateTime: String="",
    val currentChallenge: Challenge = Challenge(null, null, null, null),
    val completedChallenges: List<Challenge> = emptyList(),
    val waterMeasure: String = WaterMeasure.LITERS.name,
    val weightMeasure: String = WeightMeasure.KILOGRAMS.name,
    val timeFormat: String = TimeFormat.TWENTY_FOUR.name
)
val gson = Gson()


fun UserEntity.toModel(): User {
    return User(
        id = id.toString(),
        username = username,
        email = email,
        photoUrl = photoUrl,
        age = age,
        weight = weight,
        dailyGoal = dailyGoal,
        userType = userType,
        subscriptionType = subscriptionType,
        accountCreatedDateTime = accountCreatedDateTime,
        accountUpdatedDateTime = accountUpdatedDateTime,
        currentChallenge = gson.fromJson(currentChallengeStr, Challenge::class.java),
        completedChallenges = gson.fromJson(completedChallengesStr, object : TypeToken<List<Challenge>>() {}.type),
        waterMeasure = waterMeasure,
        weightMeasure = weightMeasure,
        timeFormat = timeFormat

    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = 1,
        username = username,
        email = email,
        photoUrl = photoUrl,
        age = age,
        weight = weight,
        dailyGoal = dailyGoal,
        userType = userType,
        subscriptionType = subscriptionType,
        accountCreatedDateTime = accountCreatedDateTime,
        accountUpdatedDateTime = accountUpdatedDateTime,
        currentChallengeStr = gson.toJson(this.currentChallenge),
        completedChallengesStr = gson.toJson(this.completedChallenges),
        waterMeasure = waterMeasure,
        weightMeasure = weightMeasure,
        timeFormat = timeFormat
    )
}
