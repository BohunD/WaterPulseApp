package com.waterpulse.app.domain.models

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
    val subscriptionType: SubscriptionType=SubscriptionType.PAID, //TODO TEST VERSION
    val accountCreatedDateTime: String="",
    val accountUpdatedDateTime: String=""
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
