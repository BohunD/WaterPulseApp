package com.waterpulse.app.data.db.records

import androidx.room.Dao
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

    @Update
    suspend fun update(entity: RecordEntity)

    @Query("DELETE FROM record WHERE id = (SELECT MAX(id) FROM record)")
    suspend fun deleteMostRecent()
}