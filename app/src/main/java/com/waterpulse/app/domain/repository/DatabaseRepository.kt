package com.waterpulse.app.domain.repository

import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.User

interface DatabaseRepository {

    suspend fun addRecord(entity: Record)

    suspend fun getAllRecords(): List<Record>?

    suspend fun removeLastRecord()

    suspend fun removeRecord(record: Record)

    suspend fun getLastRecord(): Record

    suspend fun getRecordsForWeek(startOfWeek: String, endOfWeek: String): List<Record>

    suspend fun hasRecords(): Boolean

    suspend fun addUser(entity: User)

    suspend fun getUser(): User?

    suspend fun updateUser(user: User)


    suspend fun addAppSettings(entity: AppSettings)

    suspend fun getAppSettings(): AppSettings?

    suspend fun updateAppSettings(settings: AppSettings)

}