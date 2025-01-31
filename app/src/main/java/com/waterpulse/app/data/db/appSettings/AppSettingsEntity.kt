package com.waterpulse.app.data.db.appSettings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val notificationsEnabled: Boolean,
    val notificationsIntervalMillis: Long,
    val notificationsStart: String,
    val notificationsEnd: String,
    val customNotificationMessage: String="It’s time to drink water",
    val selectedSoundJson: String="",
    val customSoundsJsonList: String = "[]"
    )