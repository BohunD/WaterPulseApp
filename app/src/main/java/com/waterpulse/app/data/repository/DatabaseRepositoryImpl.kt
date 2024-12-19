package com.waterpulse.app.data.repository

import com.waterpulse.app.data.db.AppDatabase
import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.toModel
import com.waterpulse.app.domain.models.toEntity
import com.waterpulse.app.domain.repository.DatabaseRepository

class DatabaseRepositoryImpl(
    private val database: AppDatabase
) : DatabaseRepository {

    override suspend fun addRecord(entity: Record) {
        database.recordDao().insert(entity.toEntity())
    }

    override suspend fun getAllRecords(): List<Record>? {
        return database.recordDao().getAllRecords()?.map { it.toModel() }
    }

    override suspend fun removeLastRecord() {
        database.recordDao().deleteLast()
    }

    override suspend fun removeRecord(record: Record) {
        database.recordDao().deleteRecord(record.toEntity())
    }

    override suspend fun getLastRecord(): Record {
        return database.recordDao().getLast().toModel()
    }

    override suspend fun getRecordsForWeek(startOfWeek: String, endOfWeek: String): List<Record> {
        return database.recordDao().getRecordsForWeek(startOfWeek, endOfWeek).map { it.toModel() }
    }

    override suspend fun hasRecords(): Boolean {
        return database.recordDao().hasRecords()
    }

    override suspend fun addUser(entity: User) {
        database.userDao().insert(entity.toEntity())
    }

    override suspend fun getUser(): User? {
        return database.userDao().getAllUsers()?.getOrNull(0)?.toModel()
    }

    override suspend fun updateUser(user: User) {
        database.userDao().update(user.toEntity())
    }

    override suspend fun addAppSettings(entity: AppSettings) {
        database.appSettingsDao().insert(entity.toEntity())
    }

    override suspend fun getAppSettings(): AppSettings? {
        return database.appSettingsDao().getAllAppSettings()?.getOrNull(0)?.toModel()
    }

    override suspend fun updateAppSettings(settings: AppSettings) {
        database.appSettingsDao().update(settings.toEntity())
    }


}
