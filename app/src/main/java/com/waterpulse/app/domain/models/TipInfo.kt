package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.tips.TipInfoEntity


data class TipInfo(
    val imageUrl: String,
    val date: String,
    val collectionName: String,
    val collectionImageUrl: String,
    val isViewed: Boolean
)

fun TipInfo.toEntity() = TipInfoEntity(
    imageUrl = this.imageUrl,
    date = this.date,
    collectionName = this.collectionName,
    collectionImageUrl = this.collectionImageUrl,
    isViewed = this.isViewed
)

fun TipInfoEntity.toModel() = TipInfo(
    imageUrl = this.imageUrl,
    date = this.date,
    collectionName = this.collectionName,
    collectionImageUrl = this.collectionImageUrl,
    isViewed = this.isViewed
)
