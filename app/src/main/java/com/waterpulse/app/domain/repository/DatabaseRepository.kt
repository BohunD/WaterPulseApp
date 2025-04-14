package com.waterpulse.app.domain.repository

import com.waterpulse.app.data.db.tips.TipInfoEntity
import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.domain.models.User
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

    //suspend fun addTipInfo(entity: TipInfo)

   // suspend fun updateTipInfo(imageUrl: String, isViewed: Boolean)

    //suspend fun getAllTipInfo(): List<TipInfo>

    //suspend fun deleteTipInfoById(id: Int)

    //suspend fun clearTipInfo()

    //suspend fun getTipsByCollectionName(collectionName: String): List<TipInfo>

    //suspend fun getDistinctCollections(): List<TipsCollectionItem>

    //suspend fun getUnviewedTipsByDate(date: String): List<TipInfo>
}
