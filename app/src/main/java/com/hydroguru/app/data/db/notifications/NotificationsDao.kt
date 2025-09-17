package com.hydroguru.app.data.db.notifications

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface NotificationsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NotificationEntity)

    @Query("SELECT * FROM notifications")
    fun observeAllNotifications(): kotlinx.coroutines.flow.Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications")
    fun getAllNotifications(): List<NotificationEntity>

    @Update
    suspend fun update(entity: NotificationEntity)

    @Delete
    suspend fun delete(entity: NotificationEntity)
}