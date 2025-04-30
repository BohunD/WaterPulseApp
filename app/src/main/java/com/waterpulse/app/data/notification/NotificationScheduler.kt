package com.waterpulse.app.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import dagger.hilt.android.EntryPointAccessors
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationScheduler @Inject constructor(private val context: Context) {

    companion object {
        private const val TAG = "NotificationScheduler"
         const val REQUEST_ID_3_DAYS = 6
         const val REQUEST_ID_7_DAYS = 14
         const val REQUEST_ID_30_DAYS = 30
        private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    }

    @Inject
    lateinit var sharedPreferencesRepository: SharedPreferencesRepository
    @Inject
    lateinit var databaseRepository: DatabaseRepository


    fun schedule3DaysStaticNotification(
        dateTime: String,
        soundUri: String
    ){
        val texts = listOf(
            "3 days in — that’s how consistency starts.\nKeep it flowing!",
            "You're building a habit — and it shows.\nDay 3, strong!",
            "Small steps, big changes.\nGreat job staying on track for 3 days!"
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(SOUND_URI, soundUri)
            putExtra(NOTIFICATION_TYPE, NotificationType.Static3Days.name)
            putExtra(NOTIFICATION_TEXT,texts.random())
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_ID_3_DAYS,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            NotificationReceiverEntryPoint::class.java
        )
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        databaseRepository = entryPoint.getDatabaseRepository()
        val notificationDateTime = LocalDateTime.parse(dateTime, formatter)

        try {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                localDateTimeToMillis(notificationDateTime)+46800000 ,
                pendingIntent
            )
            Log.d(
                TAG,
                "Scheduling next 3 DAYS STATIC notification at: ${localDateTimeToMillis(notificationDateTime)+46800000}, soundUri = $soundUri"
            )
        }catch (e:Exception){
            Log.e(
                TAG,
                "Scheduling next 3 DAYS STATIC notification error: ${e.message}"
            )
        }

    }


    fun schedule7DaysStaticNotification(
        dateTime: String,
        soundUri: String
    ){
        val texts = listOf(
            "1 week of hydration!\nThat’s commitment — we see you!",
            "7-day streak unlocked 🔓\nKeep riding that wave of wellness!",
            "One full week!\nImagine what the next 7 days can do 💧"
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(SOUND_URI, soundUri)
            putExtra(NOTIFICATION_TYPE, NotificationType.Static3Days.name)
            putExtra(NOTIFICATION_TEXT,texts.random())
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_ID_7_DAYS,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            NotificationReceiverEntryPoint::class.java
        )
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        databaseRepository = entryPoint.getDatabaseRepository()
        val notificationDateTime = LocalDateTime.parse(dateTime, formatter)

        try {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                localDateTimeToMillis(notificationDateTime)+46800000 ,
                pendingIntent
            )
            Log.d(
                TAG,
                "Scheduling next 7 DAYS STATIC notification at: ${localDateTimeToMillis(notificationDateTime)+46800000}, soundUri = $soundUri"
            )
        }catch (e:Exception){
            Log.e(
                TAG,
                "Scheduling next 7 DAYS STATIC notification error: ${e.message}"
            )
        }

    }

    fun schedule30DaysStaticNotification(
        dateTime: String,
        soundUri: String
    ){
        val texts = listOf(
            "30 days hydrated — that’s a\nmilestone worth celebrating!",
            "A whole month of water wins!\nYou turned it into a lifestyle 💪",
            "Month complete ✅\nYou've built a powerful habit. Keep it up!"
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(SOUND_URI, soundUri)
            putExtra(NOTIFICATION_TYPE, NotificationType.Static3Days.name)
            putExtra(NOTIFICATION_TEXT,texts.random())
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_ID_30_DAYS,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            NotificationReceiverEntryPoint::class.java
        )
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        databaseRepository = entryPoint.getDatabaseRepository()
        val notificationDateTime = LocalDateTime.parse(dateTime, formatter)

        try {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                localDateTimeToMillis(notificationDateTime)+46800000 ,
                pendingIntent
            )
            Log.d(
                TAG,
                "Scheduling next 30 DAYS STATIC notification at: ${localDateTimeToMillis(notificationDateTime)+46800000}, soundUri = $soundUri"
            )
        }catch (e:Exception){
            Log.e(
                TAG,
                "Scheduling next 30 DAYS STATIC notification error: ${e.message}"
            )
        }

    }

    fun scheduleTipNotification(
        startTimeHour :Int,
        dateTime: String,
        tipInfo: TipInfo,
        soundUri: String
    ){

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(SOUND_URI, soundUri)
            putExtra(NOTIFICATION_TYPE, NotificationType.TipsReminder.name)
            putExtra(TIP_NAME,tipInfo.title)
            putExtra(TIP_IMAGE_URL,tipInfo.mainImage)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            2+tipInfo.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            NotificationReceiverEntryPoint::class.java
        )
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        databaseRepository = entryPoint.getDatabaseRepository()
        val notificationDateTime = LocalDateTime.parse(dateTime, formatter)

        try {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                localDateTimeToMillis(notificationDateTime)+startTimeHour*3600000 + 240_000 ,
                pendingIntent
            )
            Log.d(
                TAG,
                "Scheduling next TIP notification at: ${localDateTimeToMillis(notificationDateTime)+startTimeHour*3600000 + 240_000 }, soundUri = $soundUri"
            )
        }catch (e:Exception){
            Log.e(
                TAG,
                "Scheduling next TIP notification error: ${e.message}"
            )
        }

    }

    fun scheduleChallengeNotification(
        startTime: String,
        goalChallengeDays: Int,
        currentProgressDays: Int,
        rewardChallengeDays: Int,
        soundUri: String
    ){

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(SOUND_URI, soundUri)
            putExtra(START_TIME, startTime)
            putExtra(GOAL_CHALLENGE, goalChallengeDays)
            putExtra(REWARD_DAYS_CHALLENGE, rewardChallengeDays)
            putExtra(CURRENT_PROGRESS_CHALLENGE, currentProgressDays)
            putExtra(NOTIFICATION_TYPE, NotificationType.ChallengeReminder.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            NotificationReceiverEntryPoint::class.java
        )
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        val nextNotificationTimeMillis = LocalDateTime.now().withSecond(0).atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()+600_000
        try {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                nextNotificationTimeMillis,
                pendingIntent
            )
            Log.d(
                TAG,
                "Scheduling next CHALLENGE notification at: $nextNotificationTimeMillis, soundUri = $soundUri"
            )
        }catch (e:Exception){
            Log.e(
                TAG,
                "Scheduling next CHALLENGE notification error: ${e.message}"
            )
        }

    }

    fun scheduleNextNotification(
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String,
        fromVM: Boolean = false,
        isSkipped: Boolean = false,

        ) {

        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            NotificationReceiverEntryPoint::class.java
        )
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()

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
        val (nextNotificationTimeMillis, isWithinRange) = if(isSkipped){
            val dateFromDB = sharedPreferencesRepository.getNextReminder().toLocalDateTime()
            Log.e(TAG, "dateFromDB: $dateFromDB")
            Pair(sharedPreferencesRepository.getNextReminder()+intervalMillis, dateFromDB.hour in getNotificationTimes(startTime, endTime))
        }else {
                calculateNextNotificationTime(
                    startTime,
                    intervalMillis,
                    endTime,
                    now.withSecond(0).withNano(0)
                )
        }
        if (isWithinRange) {
            if (isSkipped)
                sharedPreferencesRepository.saveNextReminder(nextNotificationTimeMillis)
            else
                sharedPreferencesRepository.saveNextReminder(nextNotificationTimeMillis)
        } else {
            val localStartTime = LocalTime.parse(startTime)

            val startMillis = now.plusDays(1).with(localStartTime)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            sharedPreferencesRepository.saveNextReminder(startMillis)
        }
        Log.d(TAG, nextNotificationTimeMillis.toString())
        Log.d(TAG, "isWithinRange: $isWithinRange" )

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
    private fun Long.toLocalDateTime(): LocalDateTime {
        return LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(this),
            ZoneId.systemDefault()
        )
    }

    fun cancelAndRescheduleNotification(
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String,
    ) {

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d(TAG, "Current reminder canceled.")
        }


        scheduleNextNotification(
            startTime = startTime,
            endTime = endTime,
            intervalMillis = intervalMillis,
            customMessage = customMessage,
            soundUri = soundUri,
            isSkipped = true
        )
    }

    fun rescheduleNotificationAfterHours(
        hours: Long,
        startTime: String,
        endTime: String,
        intervalMillis: Long,
        customMessage: String,
        soundUri: String
    ) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            NotificationReceiverEntryPoint::class.java
        )
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(MESSAGE, customMessage)
            putExtra(SOUND_URI, soundUri)
            putExtra(START_TIME, startTime)
            putExtra(END_TIME, endTime)
            putExtra(INTERVAL_MILLIS, intervalMillis)
        }



        val now = LocalDateTime.now()
        var newTime = now.plusHours(hours)
        val needToRound = ( newTime.minute % 15 != 0)
        if (needToRound) newTime = getPreviousQuarterHour(
            newTime,
            intervalMillis
        )
        Log.e(TAG, "NOW: $now, NEW_TIME: $newTime, HOURS: $hours")
        val (nextNotificationTimeMillis, isWithinRange) =
            calculateNextNotificationTime(
                startTime,
                intervalMillis,
                endTime,
                newTime.withSecond(0).withNano(0)
            )

        if (isWithinRange) {
                sharedPreferencesRepository.saveNextReminder(nextNotificationTimeMillis)
        } else {
            val localStartTime = LocalTime.parse(startTime)

            val startMillis = newTime.plusDays(1).with(localStartTime)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            sharedPreferencesRepository.saveNextReminder(startMillis)
        }
        intent.putExtra(IS_WITHIN_RANGE, isWithinRange)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextTimeMillis = sharedPreferencesRepository.getNextReminder()

        try {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                nextTimeMillis,
                pendingIntent
            )
            Log.d(
                TAG,
                "Scheduling next notification at: $nextTimeMillis, soundUri = $soundUri"
            )
        }catch (e:Exception){
            Log.e(
                TAG,
                "Scheduling next notification error: ${e.message}"
            )
        }
    }





    private fun calculateNextNotificationTime(
        startTime: String,
        intervalMillis: Long,
        endTime: String,
        now: LocalDateTime,
    ): Pair<Long, Boolean> {
        Log.d(TAG, "start time:$startTime \n interval: $intervalMillis\n now: $now")

        val nowMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val notificationTimes = getNotificationTimes(startTime, endTime)
        Log.d(TAG, "nowMillis: $nowMillis")
        val nextTime = millisToLocalDateTime(nowMillis + intervalMillis)
        return Pair(nowMillis + intervalMillis, nextTime.hour in notificationTimes)
    }

    fun localDateTimeToMillis(localDateTime: LocalDateTime): Long {
        return localDateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
    private fun millisToLocalDateTime(millis: Long): LocalDateTime {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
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
