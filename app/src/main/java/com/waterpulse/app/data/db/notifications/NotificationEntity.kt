package com.waterpulse.app.data.db.notifications

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.waterpulse.app.data.notification.NotificationType

@Entity(tableName = "notifications")

data class NotificationEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 1,
    val text: String = "",
    val notificationTypeName: String = NotificationType.WaterReminder.name,
    val dateTime: String = "",
    val isRead: Boolean = false
)