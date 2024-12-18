package com.waterpulse.app.domain.repository

import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.Record

interface FirebaseDatabaseRepository {

    suspend fun saveUserInfo(userInfo: User)

    suspend fun saveRecord(record: Record)

    suspend fun getRecords(): List<Record>

    suspend fun getUserInfo(userId: String): User?

    fun isUserLoggedIn(): Boolean

    suspend fun deleteLastRecord()

    suspend fun deleteRecord(record: Record)

}