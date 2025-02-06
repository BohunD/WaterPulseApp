package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.tips.TipInfoEntity



data class TipInfo(
    val id: Int,
    val title: String,
    val mainImage: String,
    val images: List<String>,
    val sortOrder: Int
)
fun TipInfo.toEntity() = TipInfoEntity(
    id = this.id,
    title = this.title,
    mainImage = this.mainImage,
    images = this.images,
    sortOrder = this.sortOrder
)

fun TipInfoEntity.toModel() = TipInfo(
    id = this.id,
    title = this.title,
    mainImage = this.mainImage,
    images = this.images,
    sortOrder = this.sortOrder
)
