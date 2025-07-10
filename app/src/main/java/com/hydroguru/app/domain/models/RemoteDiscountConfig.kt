package com.hydroguru.app.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteDiscountConfig(
    @SerialName("discountCodes") val discountCodes: List<String>
)
