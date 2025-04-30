package com.waterpulse.app.domain.models

import com.waterpulse.app.data.db.notifications.NotificationEntity


data class Notification (
    val id: Int,
    val text: String,
    val notificationTypeName: String,
    val dateTime: String,
    val isRead: Boolean
)

fun Notification.toEntity(): NotificationEntity{
    return NotificationEntity(
        id = id,
        text = text,
        notificationTypeName = notificationTypeName,
        dateTime = dateTime,
        isRead = isRead
    )
}

fun NotificationEntity.toModel(): Notification{
    return Notification(
        id = id,
        text = text,
        notificationTypeName = notificationTypeName,
        dateTime = dateTime,
        isRead = isRead
    )
}

