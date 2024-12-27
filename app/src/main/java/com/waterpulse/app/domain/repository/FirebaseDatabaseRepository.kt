package com.waterpulse.app.domain.repository

import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.Record

interface FirebaseDatabaseRepository {

    suspend fun saveUserInfo(userInfo: User)

    suspend fun updateUser(user: User)

    suspend fun saveRecord(record: Record)

    suspend fun getRecords(): List<Record>

    suspend fun getUserInfo(): User?

    fun isUserLoggedIn(): Boolean

    suspend fun deleteLastRecord()

    suspend fun deleteRecord(record: Record)

    suspend fun deleteAllRecords()

    suspend fun getAppSettings(): AppSettings?

    suspend fun saveAppSettings(appSettings: AppSettings)

    suspend fun updateAppSettings(appSettings: AppSettings)

    suspend fun deleteAllUserData()

}