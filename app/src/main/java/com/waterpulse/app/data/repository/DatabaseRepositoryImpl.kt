package com.waterpulse.app.data.repository

import android.util.Log
import com.google.gson.Gson
import com.waterpulse.app.data.db.AppDatabase
import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.toEntity
import com.waterpulse.app.domain.models.toModel
import com.waterpulse.app.domain.repository.DatabaseRepository
import java.time.LocalDateTime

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

    override suspend fun getRecordsForDay(date: LocalDateTime): List<Record> {
        val year = date.year.toString()
        val month = date.monthValue.toString().padStart(2, '0')
        val day = date.dayOfMonth.toString().padStart(2, '0')
        return database.recordDao().getRecordsForDay(year, month, day).map { it.toModel() }
    }

    override suspend fun getRecordsForQuarter(date: LocalDateTime): List<Record> {
        val year = date.year.toString()
        val quarter = (date.monthValue - 1) / 3 + 1
        return database.recordDao().getRecordsForQuarter(year, quarter).map { it.toModel() }
    }

    override suspend fun getRecordsForYear(date: LocalDateTime): List<Record> {
        val year = date.year.toString()
        return database.recordDao().getRecordsForYear(year).map { it.toModel() }
    }

    override suspend fun deleteAllRecords() {
        database.recordDao().clearRecordTable()
    }

    override suspend fun addUser(entity: User) {
        database.userDao().insert(entity.toEntity())
    }

    override suspend fun getUser(): User? {
        return database.userDao().getAllUsers()?.getOrNull(0)?.toModel()
    }

    override suspend fun updateUser(user: User) {
        Log.e("UPDATE_USER", user.username)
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

    override suspend fun clearLocalDB() {
        try {
            database.recordDao().clearRecordTable()
            database.userDao().clearUserTable()
            database.appSettingsDao().clearAppSettingsTable()
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override suspend fun saveSound(sound: Sound) {

        try {
            val appSettings = database.appSettingsDao().getAllAppSettings()?.get(0)
            if (appSettings != null) {
                val gson = Gson()
                val soundJson = gson.toJson(sound)
                database.appSettingsDao().insert(appSettings.copy(selectedSoundJson = soundJson))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun getSound(): Sound? {
        return try {
            val appSettings = database.appSettingsDao().getAllAppSettings()?.get(0)
            if (appSettings?.selectedSoundJson != null) {
                val gson = Gson()
                gson.fromJson(appSettings.selectedSoundJson, Sound::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun addCustomSoundToList(sound: Sound) {
        try {
            val appSettings = database.appSettingsDao().getAllAppSettings()?.getOrNull(0)
            if (appSettings != null) {
                val gson = Gson()
                val currentList = gson.fromJson(appSettings.customSoundsJsonList, Array<Sound>::class.java)?.toMutableList() ?: mutableListOf()
                currentList.add(sound)
                val updatedListJson = gson.toJson(currentList)
                database.appSettingsDao().insert(appSettings.copy(customSoundsJsonList = updatedListJson))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun getCustomSoundsList(): List<Sound> {
        return try {
            val appSettings = database.appSettingsDao().getAllAppSettings()?.getOrNull(0)
            if (!appSettings?.customSoundsJsonList.isNullOrEmpty()) {
                val gson = Gson()
                gson.fromJson(appSettings?.customSoundsJsonList, Array<Sound>::class.java)?.toList() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun addTip(tip: TipInfo) {
        database.tipInfoDao().insert(tip.toEntity())
    }

    override suspend fun getAllTips(): List<TipInfo> {
        return  database.tipInfoDao().getAllTips().map { it.toModel() }
    }

    override suspend fun deleteTipById(id: Int) {
        database.tipInfoDao().deleteTipById(id)
    }

    override suspend fun clearTips() {
        database.tipInfoDao().clearTips()
    }

    override suspend fun updateTip(tip: TipInfo) {
        Log.e("UPDATE_TIP_1", tip.toString())
        database.tipInfoDao().updateTip(tip.toEntity())
        Log.e("UPDATE_TIP_2",database.tipInfoDao().getAllTips().toString())

    }
    /*
        override suspend fun addTipInfo(entity: TipInfo) {
            database.tipInfoDao().insert(entity.toEntity())
            Log.e("TIP_VIEWED_ADD", entity.toString())

        }

        override suspend fun updateTipInfo(imageUrl: String, isViewed: Boolean) {
            database.tipInfoDao().updateIsViewed(imageUrl, isViewed)

        }


        override suspend fun getAllTipInfo(): List<TipInfo> {
            return database.tipInfoDao().getAllTips().map { it.toModel() }
        }

        override suspend fun deleteTipInfoById(id: Int) {
            database.tipInfoDao().deleteTipById(id)
        }

        override suspend fun clearTipInfo() {
            database.tipInfoDao().clearTips()
        }

        override suspend fun getTipsByCollectionName(collectionName: String): List<TipInfo> {
            return database.tipInfoDao().getTipsByCollectionName(collectionName).map { it.toModel() }
        }

        override suspend fun getDistinctCollections(): List<TipsCollectionItem> {
            return database.tipInfoDao().getDistinctCollections()
        }

        override suspend fun getUnviewedTipsByDate(date: String): List<TipInfo> {
            return database.tipInfoDao().getUnviewedTipsByDate(date).map { it.toModel() }
        }*/


}
