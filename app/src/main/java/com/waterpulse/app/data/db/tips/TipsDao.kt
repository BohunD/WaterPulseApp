package com.waterpulse.app.data.db.tips

import androidx.room.*
import com.waterpulse.app.presentation.homeScreen.views.TipsCollectionItem

@Dao
interface TipInfoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tip: TipInfoEntity)

    @Query("SELECT * FROM tip_info")
    suspend fun getAllTips(): List<TipInfoEntity>

    @Query("DELETE FROM tip_info WHERE id = :id")
    suspend fun deleteTipById(id: Int)

    @Query("DELETE FROM tip_info")
    suspend fun clearTips()

    @Query("UPDATE tip_info SET isViewed = :isViewed WHERE imageUrl = :imageUrl")
    suspend fun updateIsViewed(imageUrl: String, isViewed: Boolean)

    @Query("SELECT * FROM tip_info WHERE collectionName = :collectionName")
    suspend fun getTipsByCollectionName(collectionName: String): List<TipInfoEntity>

    @Query("""
    SELECT DISTINCT collectionName, collectionImageUrl, 0 AS hasUnviewedTips
    FROM tip_info 
    WHERE collectionName IS NOT NULL AND collectionName != ''
""")
    suspend fun getDistinctCollections(): List<TipsCollectionItem>

    @Query("""
    SELECT * FROM tip_info 
    WHERE date = :date AND isViewed = 0
""")
    suspend fun getUnviewedTipsByDate(date: String): List<TipInfoEntity>
}
