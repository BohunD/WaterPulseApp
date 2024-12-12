package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.user.UserEntity

data class User(
    val id: String,
    val username: String,
    val email: String,
    val photoUrl: String,
    val age: Int,
    val weight: Int,
    val dailyGoal: Int,
    val userType: UserType,
    val subscriptionType: SubscriptionType,
    val accountCreatedDateTime: String,
    val accountUpdatedDateTime: String
)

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
        accountUpdatedDateTime = accountUpdatedDateTime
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
        accountUpdatedDateTime = accountUpdatedDateTime
    )
}
