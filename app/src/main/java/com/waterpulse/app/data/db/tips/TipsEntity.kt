package com.waterpulse.app.data.db.tips

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tip_info")
data class TipInfoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUrl: String,
    val date: String,
    val collectionName: String,
    val collectionImageUrl: String,
    val isViewed: Boolean
)
