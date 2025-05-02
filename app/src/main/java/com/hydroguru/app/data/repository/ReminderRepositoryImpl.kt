package com.hydroguru.app.data.repository

import android.content.Context
import com.hydroguru.app.data.notification.NotificationScheduler
import com.hydroguru.app.domain.repository.ReminderRepository
import javax.inject.Inject

class ReminderRepositoryImpl @Inject constructor(
    private val context: Context,
    private val notificationScheduler: NotificationScheduler,
) : ReminderRepository {

    override fun scheduleNotifications(
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String,
    ) {
        notificationScheduler.scheduleNextNotification(
            startTime,
            endTime,
            intervalMillis,
            customMessage,
            soundUri,
            true
        )
    }

    override fun schedule3DaysNotification(dateTime: String, soundUri: String) {
        notificationScheduler.schedule3DaysStaticNotification(dateTime, soundUri)
    }

    override fun cancelNotifications() {
        notificationScheduler.cancelNotifications()
    }

    override fun rescheduleNotificationAfterHours(
        hours: Long,
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String,
    ) {
        notificationScheduler.rescheduleNotificationAfterHours(
            hours,
            startTime,
            endTime,
            intervalMillis,
            customMessage,
            soundUri
        )
    }
}