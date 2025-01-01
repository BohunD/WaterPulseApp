package com.waterpulse.app.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
class NotificationScheduler(private val context: Context) {

    companion object {
        private const val TAG = "NotificationScheduler"
    }

    fun scheduleNextNotification(
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(MESSAGE, customMessage)
            putExtra(SOUND_URI, soundUri)
            putExtra(START_TIME, startTime)
            putExtra(END_TIME, endTime)
            putExtra(INTERVAL_MILLIS, intervalMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextNotificationTime = calculateNextNotificationTime(startTime, intervalMillis, endTime)

        Log.d(TAG, "Scheduling next notification at: $nextNotificationTime, soundUri = $soundUri")
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            nextNotificationTime,
            pendingIntent
        )
    }

    private fun calculateNextNotificationTime(startTime: String, intervalMillis: Long, endTime: String): Long {
        val localStartTime = LocalTime.parse(startTime)
        val localEndTime = LocalTime.parse(endTime)
        val now = LocalDateTime.now()

        val todayStartTime = now
            .withHour(localStartTime.hour)
            .withMinute(localStartTime.minute)
            .withSecond(0)
            .withNano(0)

        val todayEndTime = now
            .withHour(localEndTime.hour)
            .withMinute(localEndTime.minute)
            .withSecond(0)
            .withNano(0)

        val nowMillis = System.currentTimeMillis()
        val startMillis = todayStartTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = todayEndTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        return when {
            nowMillis < startMillis -> {
                Log.d(TAG, "nowMillis: $nowMillis, startMillis: $startMillis")
                startMillis}

            nowMillis in startMillis until endMillis -> {
                val elapsedTimeSinceStart = nowMillis - startMillis
                val nextInterval = (elapsedTimeSinceStart / intervalMillis + 1) * intervalMillis
                val nextNotificationTime = startMillis + nextInterval

                Log.d(TAG, "nextNotificationTime: $nextNotificationTime, endMillis: $endMillis")
                if (nextNotificationTime < endMillis +2000*60) {
                    nextNotificationTime
                } else {
                    startMillis + 24 * 60 * 60 * 1000
                }
            }

            else -> startMillis + 24 * 60 * 60 * 1000
        }
    }


    fun cancelNotifications() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        Log.d(TAG, "Notifications canceled.")
    }
}
