package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.tips.TipInfoEntity



data class TipInfo(
    val id: Int,
    val title: String,
    val mainImage: String,
    val images: List<String>,
    val isLocked: Boolean = false,
    val isViewed: Boolean = false,
    val unlockDateTime: String? = null,
    val sortOrder: Int
)
fun TipInfo.toEntity() = TipInfoEntity(
    id = this.id,
    title = this.title,
    mainImage = this.mainImage,
    images = this.images,
    isLocked = this.isLocked,
    isViewed = this.isViewed,
    unlockDateTime = this.unlockDateTime,
    sortOrder = this.sortOrder
)

fun TipInfoEntity.toModel() = TipInfo(
    id = this.id,
    title = this.title,
    mainImage = this.mainImage,
    images = this.images,
    isLocked = this.isLocked,
    isViewed = this.isViewed,
    unlockDateTime = this.unlockDateTime,
    sortOrder = this.sortOrder
)
