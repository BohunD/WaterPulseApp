package com.waterpulse.app.data.db.tips

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tip_info")
data class TipInfoEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val mainImage: String,
    val images: List<String>,
    val isLocked: Boolean,
    val isViewed: Boolean,
    val unlockDateTime: String?,
    val sortOrder: Int
)
