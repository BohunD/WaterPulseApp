package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.user.UserEntity

data class User(
    val id: Int,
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
        id = id,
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
        id = id,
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
