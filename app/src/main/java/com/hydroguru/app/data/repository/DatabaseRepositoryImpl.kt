package com.hydroguru.app.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.hydroguru.app.data.db.AppDatabase
import com.hydroguru.app.domain.models.AppSettings
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.models.Sound
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.toEntity
import com.hydroguru.app.domain.models.toModel
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.data.healthconnect.HealthConnectUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pro.userx.UserX
import pro.userx.userattributes.Attribute
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DatabaseRepositoryImpl(
    private val database: AppDatabase,
    @ApplicationContext private val appContext: Context
) : DatabaseRepository {


    override suspend fun addRecord(entity: Record) {
        val clientRecordId = "hydration_${System.currentTimeMillis()}"
        try {
            val hydrationRecordId = HealthConnectUtils.writeHydration(entity.volume / 1000.0, clientRecordId)
            database.recordDao().insert(entity.copy(clientRecordId = clientRecordId, healthConnectRecordId = hydrationRecordId.orEmpty()).toEntity())
        }catch (
            e:Exception
        ){
            database.recordDao().insert(entity.copy(clientRecordId = clientRecordId, healthConnectRecordId = "").toEntity())
            e.printStackTrace()
        }
    }

    override suspend fun getAllRecords(): List<Record>? {
        return database.recordDao().getAllRecords()?.map { it.toModel() }
    }

    override suspend fun removeLastRecord() {
        val record = database.recordDao().getLast()
        database.recordDao().deleteRecord(record)
        Log.d("removeLastRecord", record.toString())
        try {
            HealthConnectUtils.deleteHydrationById(recordId = record.healthConnectRecordId, clientRecordId = record.clientRecordId)
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override suspend fun removeRecord(record: Record) {
        database.recordDao().deleteRecord(record.toEntity())
        Log.d("removeRecord", record.toString())
        try {
            HealthConnectUtils.deleteHydrationById(recordId = record.healthConnectRecordId, clientRecordId = record.clientRecordId)
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override suspend fun getLastRecord(): Record {
        return database.recordDao().getLast().toModel()
    }

    override suspend fun getRecordsForWeek(startOfWeek: String, endOfWeek: String): List<Record> {
        return database.recordDao().getRecordsForWeek(startOfWeek, endOfWeek).map { it.toModel() }
    }

    override suspend fun getRecordsForMonth(year: String, month: String): List<Record> {
        return database.recordDao().getRecordsForMonth(year, month).map { it.toModel() }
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
        try{
            UserX.applyUserAttributes(
                //Attribute.numberAttribute("dailyGoal").set(entity.dailyGoal.toLong()),
                Attribute.stringAttribute("subscriptionType").set(entity.subscriptionType.toString()),
                Attribute.stringAttribute("userType").set(entity.userType.toString()),
                Attribute.numberAttribute("age").set(entity.age.toLong()),
            );
            UserX.setUserId(entity.id)
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override suspend fun getUser(): User? {
        return database.userDao().getAllUsers()?.getOrNull(0)?.toModel()
    }

    override suspend fun updateUser(user: User) {
        Log.e("UPDATE_USER", user.username)
        try{
            database.userDao().update(user.toEntity())
            Log.e("UPDATE_USER", "UPDATED: $user")
        }catch (e:Exception){
            Log.e("UPDATE_USER", e.message.toString())
        }

        try{
            UserX.applyUserAttributes(
                //Attribute.numberAttribute("dailyGoal").set(user.dailyGoal.toLong()),
                Attribute.stringAttribute("subscriptionType").set(user.subscriptionType.toString()),
                Attribute.stringAttribute("userType").set(user.userType.toString()),
                Attribute.numberAttribute("age").set(user.age.toLong()),
            );
            UserX.setUserId(user.id)
        }catch (e:Exception){
            e.printStackTrace()
        }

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

    override suspend fun addNotification(notification: Notification) {
        database.notificationsDao().insert(notification.toEntity())
    }

    override suspend fun updateNotification(notification: Notification) {
        database.notificationsDao().update(notification.toEntity())
    }

    override suspend fun deleteNotification(notification: Notification) {
        database.notificationsDao().delete(notification.toEntity())
    }

    override suspend fun observeNotifications(): Flow<List<Notification>> {
        return database.notificationsDao().observeAllNotifications().map { it.map { it.toModel() } }
    }

    override suspend fun getAllNotifications():List<Notification> {
        return database.notificationsDao().getAllNotifications().map { it.toModel() }
    }

    override suspend fun getDailyGoals(): List<DailyGoal> {
        return database.dailyGoalDao().getDailyGoals().map { it.toModel() }
    }

    override suspend fun getDailyGoalForDate(date: LocalDate): DailyGoal? {
        return database.dailyGoalDao().getDailyGoalForDate(date.format(DateTimeFormatter.ISO_LOCAL_DATE))?.toModel()
    }

    override suspend fun insertDailyGoal(dailyGoal: DailyGoal) {
        Log.d("insertAutoDailyGoal", "INSERT GOAL $dailyGoal")

        database.dailyGoalDao().insertDailyGoal(dailyGoal.toEntity())
    }

    override suspend fun insertAutoDailyGoal() {
        val today = LocalDate.now().toString()
        var todayGoal = database.dailyGoalDao().getDailyGoalForDate( today)
        Log.d("insertAutoDailyGoal", "todayGoal: $todayGoal")

        val user = database.userDao().getAllUsers()?.first()
        if (todayGoal == null) {
            val lastGoal = database.dailyGoalDao().getLastDailyGoal()

            val goalValue = lastGoal?.goal ?: user?.dailyGoal?: 1000

            Log.d("insertAutoDailyGoal", "lastGoal: $lastGoal")

            todayGoal = DailyGoal(
                date = today,
                goal = goalValue,
                updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME)
            ).toEntity()

            database.dailyGoalDao().insertDailyGoal(todayGoal)
        }
    }

}
