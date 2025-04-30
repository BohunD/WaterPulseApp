package com.waterpulse.app.domain.repository


interface ReminderRepository {
    fun scheduleNotifications(
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String,
    )

    fun schedule3DaysNotification(
        dateTime: String,
        soundUri: String,
    )

    fun cancelNotifications()

    fun rescheduleNotificationAfterHours(
        hours: Long,
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String,
    )
}
