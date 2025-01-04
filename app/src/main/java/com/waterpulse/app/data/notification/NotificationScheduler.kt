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
        soundUri: String,
        fromVM: Boolean = false,
    ) {

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(MESSAGE, customMessage)
            putExtra(SOUND_URI, soundUri)
            putExtra(START_TIME, startTime)
            putExtra(END_TIME, endTime)
            putExtra(INTERVAL_MILLIS, intervalMillis)
        }
        var now = LocalDateTime.now()
        val needToRound = (fromVM || now.minute % 15 != 0)
        if (needToRound) now = getPreviousQuarterHour(
            LocalDateTime.now(),
            intervalMillis
        )
        val (nextNotificationTimeMillis, isWithinRange) =
            calculateNextNotificationTime(
                startTime,
                intervalMillis,
                endTime,
                now.withSecond(0).withNano(0)
            )

        intent.putExtra(IS_WITHIN_RANGE, isWithinRange)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        Log.d(
            TAG,
            "Scheduling next notification at: $nextNotificationTimeMillis, soundUri = $soundUri"
        )
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            nextNotificationTimeMillis,
            pendingIntent
        )
    }

    private fun calculateNextNotificationTime(
        startTime: String,
        intervalMillis: Long,
        endTime: String,
        now: LocalDateTime,
    ): Pair<Long, Boolean> {

        val nowMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val notificationTimes = getNotificationTimes(startTime, endTime)

        return Pair(nowMillis + intervalMillis, now.hour in notificationTimes)
    }


    private fun getPreviousQuarterHour(time: LocalDateTime, intervalMillis: Long): LocalDateTime {
        val currentMillis = time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val remainder = currentMillis % intervalMillis

        val adjustedMillis = currentMillis - remainder

        return LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(adjustedMillis),
            ZoneId.systemDefault()
        ).withSecond(0).withNano(0)
    }


    private fun getNotificationTimes(
        startTime: String,
        endTime: String,
    ): List<Int> {
        val localStartTime = LocalTime.parse(startTime)
        val localEndTime = LocalTime.parse(endTime)

        val array = (0..23).toList()
        val result = if (localEndTime.hour > localStartTime.hour)
            array.slice(localStartTime.hour..localEndTime.hour)
        else array.slice(localStartTime.hour..23) + array.slice(0..localEndTime.hour)
        return result.filterNot { it == localEndTime.hour }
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
