package com.hydroguru.app.domain.models

data class Challenge(
    val startDateTime: String?=null,
    val durationDays: Int?=null,
    val rewardProDays: Int?=null,
    val finishDateTime: String?=null
)