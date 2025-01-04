package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.appSettings.AppSettingsEntity

data class AppSettings(
    val id: Int,
    val notificationsEnabled: Boolean,
    val notificationsIntervalMillis: Long,
    val notificationsStart: String,
    val notificationsEnd: String,
    val customNotificationMessage: String,
    val selectedSoundJson: String,
    val customSoundsJsonList: String
)

fun AppSettingsEntity.toModel(): AppSettings {
    return AppSettings(
        id = id,
        notificationsEnabled = notificationsEnabled,
        notificationsIntervalMillis = notificationsIntervalMillis,
        notificationsStart = notificationsStart,
        notificationsEnd = notificationsEnd,
        customNotificationMessage = customNotificationMessage,
        selectedSoundJson = selectedSoundJson,
        customSoundsJsonList = customSoundsJsonList
    )
}

fun AppSettings.toEntity(): AppSettingsEntity {
    return AppSettingsEntity(
        id = id,
        notificationsEnabled = notificationsEnabled,
        notificationsIntervalMillis = notificationsIntervalMillis,
        notificationsStart = notificationsStart,
        notificationsEnd = notificationsEnd,
        customNotificationMessage = customNotificationMessage,
        selectedSoundJson = selectedSoundJson,
        customSoundsJsonList = customSoundsJsonList
    )
}

fun AppSettings.toMap(): Map<String, Any> {
    return mapOf(
        "id" to id,
        "notificationsEnabled" to notificationsEnabled,
        "notificationsIntervalMillis" to notificationsIntervalMillis,
        "notificationsStart" to notificationsStart,
        "notificationsEnd" to notificationsEnd,
        "customNotificationMessage" to customNotificationMessage,
        "customSoundUri" to selectedSoundJson
    )
}

enum class AppTheme{
    LIGHT, DARK, AUTO
}

