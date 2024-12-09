package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.appSettings.AppSettingsEntity

data class AppSettings(
    val id: Int,
    val notificationsEnabled: Boolean,
    val notificationsIntervalsMillis: List<Long>,
    val notificationsStart: String,
    val notificationsEnd: String,
    val customNotificationMessage: String,
    val customSoundUri: String
)

fun AppSettingsEntity.toModel(): AppSettings {
    return AppSettings(
        id = id,
        notificationsEnabled = notificationsEnabled,
        notificationsIntervalsMillis = notificationsIntervalsMillis,
        notificationsStart = notificationsStart,
        notificationsEnd = notificationsEnd,
        customNotificationMessage = customNotificationMessage,
        customSoundUri = customSoundUri
    )
}

fun AppSettings.toEntity(): AppSettingsEntity {
    return AppSettingsEntity(
        id = id,
        notificationsEnabled = notificationsEnabled,
        notificationsIntervalsMillis = notificationsIntervalsMillis,
        notificationsStart = notificationsStart,
        notificationsEnd = notificationsEnd,
        customNotificationMessage = customNotificationMessage,
        customSoundUri = customSoundUri
    )
}
