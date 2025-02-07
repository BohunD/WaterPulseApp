package com.waterpulse.app.data.db.tips

import androidx.room.*


@Dao
interface TipInfoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tip: TipInfoEntity)

    @Query("SELECT * FROM tip_info ORDER BY sortOrder ASC")
    suspend fun getAllTips(): List<TipInfoEntity>

    @Update
    suspend fun updateTip(tip: TipInfoEntity)

    @Query("DELETE FROM tip_info WHERE id = :id")
    suspend fun deleteTipById(id: Int)

    @Query("DELETE FROM tip_info")
    suspend fun clearTips()
}

