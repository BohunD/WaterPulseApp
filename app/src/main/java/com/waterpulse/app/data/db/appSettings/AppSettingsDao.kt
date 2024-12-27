package com.waterpulse.app.data.db.appSettings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface AppSettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AppSettingsEntity)

    @Query("SELECT * FROM app_settings")
    suspend fun getAllAppSettings(): List<AppSettingsEntity>?

    @Update
    suspend fun update(entity: AppSettingsEntity)

    @Query("DELETE FROM app_settings")
    fun clearAppSettingsTable()
}