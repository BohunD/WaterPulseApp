package com.hydroguru.app.domain.repository

import com.hydroguru.app.domain.models.AppSettings
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.models.Sound
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.domain.models.User
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime

interface DatabaseRepository {

    suspend fun addRecord(entity: Record)

    suspend fun getAllRecords(): List<Record>?

    suspend fun removeLastRecord()

    suspend fun removeRecord(record: Record)

    suspend fun getLastRecord(): Record

    suspend fun getRecordsForWeek(startOfWeek: String, endOfWeek: String): List<Record>

    suspend fun getRecordsForMonth(year: String, month: String): List<Record>

    suspend fun hasRecords(): Boolean

    suspend fun getRecordsForDay(date: LocalDateTime): List<Record>

    suspend fun getRecordsForQuarter(date: LocalDateTime): List<Record>

    suspend fun getRecordsForYear(date: LocalDateTime): List<Record>

    suspend fun deleteAllRecords()


    suspend fun addUser(entity: User)

    suspend fun getUser(): User?

    suspend fun updateUser(user: User)


    suspend fun addAppSettings(entity: AppSettings)

    suspend fun getAppSettings(): AppSettings?

    suspend fun updateAppSettings(settings: AppSettings)

    suspend fun clearLocalDB()

    suspend fun saveSound(sound: Sound)

    suspend fun getSound(): Sound?

    suspend fun addCustomSoundToList(sound: Sound)

    suspend fun getCustomSoundsList(): List<Sound>

    suspend fun addTip(tip: TipInfo)

    suspend fun getAllTips(): List<TipInfo>

    suspend fun deleteTipById(id: Int)

    suspend fun clearTips()

    suspend fun updateTip(tip:TipInfo)

    suspend fun addNotification(notification: Notification)

    suspend fun updateNotification(notification: Notification)

    suspend fun deleteNotification(notification: Notification)

    suspend fun observeNotifications(): Flow<List<Notification>>

    suspend fun getAllNotifications():List<Notification>

    suspend fun getDailyGoals(): List<DailyGoal>

    suspend fun getDailyGoalForDate(date: LocalDate): DailyGoal?

    suspend fun insertDailyGoal(dailyGoal: DailyGoal)

    suspend fun insertAutoDailyGoal()
}
