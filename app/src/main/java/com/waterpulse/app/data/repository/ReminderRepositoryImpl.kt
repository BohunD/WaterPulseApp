package com.waterpulse.app.data.repository

import android.content.Context
import com.waterpulse.app.data.notification.NotificationScheduler
import com.waterpulse.app.domain.repository.ReminderRepository

class ReminderRepositoryImpl(private val context: Context)
    : ReminderRepository {
    private val notificationScheduler = NotificationScheduler(context)
    override fun scheduleNotifications(
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String,
    ) {
        notificationScheduler.scheduleNextNotification(startTime,endTime,intervalMillis,customMessage,soundUri, true)
    }

    override fun cancelNotifications() {
        notificationScheduler.cancelNotifications()
    }
}