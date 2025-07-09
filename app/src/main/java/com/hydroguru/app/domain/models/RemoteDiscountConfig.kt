package com.hydroguru.app.domain.models
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteDiscountConfig(
    @SerialName("discount_code") val discountCode: String,
    @SerialName("days") val days: Int
)