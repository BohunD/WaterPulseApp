package com.waterpulse.app.domain.repository

import com.waterpulse.app.domain.models.User

interface FirebaseDatabaseRepository {

    suspend fun saveUserInfo(userInfo: User)

    suspend fun getUserInfo(userId: String): User?

}