package com.waterpulse.app.data.db.records

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface RecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RecordEntity)

    @Query("SELECT * FROM record")
    suspend fun getAllRecords(): List<RecordEntity>?

    @Query("SELECT * FROM record WHERE id = (SELECT MAX(id) FROM record LIMIT 1)")
    suspend fun getLast(): RecordEntity

    @Update
    suspend fun update(entity: RecordEntity)

    @Query("DELETE FROM record WHERE id = (SELECT MAX(id) FROM record)")
    suspend fun deleteLast()

    @Delete
    suspend fun deleteRecord(record: RecordEntity)

    @Query("SELECT * FROM record WHERE dateTime BETWEEN DATE(:startOfWeek) AND DATE(:endOfWeek)")
    suspend fun getRecordsForWeek(startOfWeek: String, endOfWeek: String): List<RecordEntity>

    @Query("SELECT COUNT(*) FROM record")
    suspend fun hasRecords(): Boolean
}