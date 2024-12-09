package com.waterpulse.app.data.db.appSettings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val notificationsEnabled: Boolean,
    val notificationsIntervalsMillis: List<Long>,
    val notificationsStart: String,
    val notificationsEnd: String,
    val customNotificationMessage: String="",
    val customSoundUri: String="",
    )