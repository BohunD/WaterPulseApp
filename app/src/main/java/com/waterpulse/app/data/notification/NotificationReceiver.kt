package com.waterpulse.app.data.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.waterpulse.app.R
import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.domain.models.PushAction
import com.waterpulse.app.domain.models.PushType
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.presentation.mainActivity.MainActivity
import com.waterpulse.app.presentation.util.UnitConverter
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

const val MESSAGE = "MESSAGE"
const val SOUND_URI = "SOUND_URI"
const val START_TIME = "START_TIME"
const val END_TIME = "END_TIME"
const val INTERVAL_MILLIS = "INTERVAL_MILLIS"
const val IS_WITHIN_RANGE = "IS_WITHIN_RANGE"
const val NOTIFICATION_ID = "NOTIFICATION_ID"
const val WATER_VOLUME = "WATER_VOLUME"


class NotificationReceiver : BroadcastReceiver {

    @Inject
    lateinit var databaseRepository: DatabaseRepository

    @Inject
    lateinit var sharedPreferencesRepository: SharedPreferencesRepository

    @Inject
    lateinit var analyticsManager: AnalyticsManager

    constructor()

    @Inject
    constructor(
        databaseRepository: DatabaseRepository,
        sharedPreferencesRepository: SharedPreferencesRepository,
        analyticsManager: AnalyticsManager
    ) {
        this@NotificationReceiver.databaseRepository = databaseRepository
        this@NotificationReceiver.sharedPreferencesRepository = sharedPreferencesRepository
        this@NotificationReceiver.analyticsManager = analyticsManager
    }

    companion object {
        private const val TAG = "NotificationReceiver"
        private val channelMap = ConcurrentHashMap<String, String>()
    }

    override fun onReceive(context: Context, intent: Intent) {
        val entryPoint =
            EntryPointAccessors.fromApplication(context, NotificationReceiverEntryPoint::class.java)
        databaseRepository = entryPoint.getDatabaseRepository()
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        analyticsManager = entryPoint.getAnalyticsManager()

        Log.d(TAG, "OnReceive")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userInfo = databaseRepository.getUser()
                val appSettings = databaseRepository.getAppSettings()
                val notificationsEnabled = appSettings?.notificationsEnabled
                if (notificationsEnabled == true) {
                    val isProUser =
                        userInfo?.subscriptionType == SubscriptionType.PAID
                    val waterMetricsName = userInfo?.waterMeasure
                    var dailyGoal = userInfo?.dailyGoal
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val allRecords =
                        async(Dispatchers.IO) { databaseRepository.getAllRecords() }.await()
                    val today = LocalDateTime.now()
                    val todayRecords = allRecords?.filter { record ->
                        try {
                            val recordDate = LocalDateTime.parse(record.dateTime, formatter)
                            recordDate.year == today.year &&
                                    recordDate.month == today.month &&
                                    recordDate.dayOfMonth == today.dayOfMonth
                        } catch (e: DateTimeParseException) {
                            e.printStackTrace()
                            false
                        }
                    }?.sortedByDescending { record ->
                        LocalDateTime.parse(record.dateTime, formatter)
                    }
                    var currentIntake = todayRecords?.sumOf { it.volume } ?: 0
                    if(waterMetricsName == WaterMeasure.OUNCES.name){
                        dailyGoal = dailyGoal?.let { UnitConverter.millilitersToOunces(it) }
                        currentIntake = UnitConverter.millilitersToOunces(currentIntake)
                    }
                    val percentage = if (dailyGoal != null && dailyGoal > 0) {
                        (currentIntake.toFloat() / dailyGoal.toFloat()) * 100
                    } else {
                        0f
                    }
                    var defaultVolume =  sharedPreferencesRepository.getDefaultWaterVolume()
                    if(waterMetricsName == WaterMeasure.OUNCES.name){
                        defaultVolume = UnitConverter.millilitersToOunces(defaultVolume)
                    }


                    withContext(Dispatchers.Main) {
                        val message = intent.getStringExtra(MESSAGE) ?: "It's time to drink water"
                        val soundUri = intent.getStringExtra(SOUND_URI)
                        val startTime = intent.getStringExtra(START_TIME) ?: "08:00"
                        val endTime = intent.getStringExtra(END_TIME) ?: "19:00"
                        val intervalMillis = intent.getLongExtra(INTERVAL_MILLIS, 3600000)
                        val isWithinRange = intent.getBooleanExtra(IS_WITHIN_RANGE, false)
                        val mlLeft = dailyGoal?.minus(currentIntake)
                        val mlLeftStr = if (mlLeft != null && mlLeft > 0) mlLeft.toString() else "0"
                        val glassesLeft =
                            if (mlLeft != null && mlLeft > 0) (mlLeft / defaultVolume).toString() else "0"
                        var customLayout: RemoteViews? = null
                        val customSmallLayout =
                            RemoteViews(context.packageName, R.layout.notification_small_layout)
                        if (isProUser) {
                            customSmallLayout.setTextViewText(R.id.tv_message, message)
                            customLayout =
                                RemoteViews(
                                    context.packageName,
                                    R.layout.notification_custom_layout
                                )
                            customLayout.setTextViewText(
                                R.id.water_percentage_text,
                                "${percentage.toInt()}%"
                            )
                            customLayout.setTextViewText(R.id.tv_daily_goal, "/${dailyGoal} "+ if(waterMetricsName == WaterMeasure.OUNCES.name) "Oz" else "mL")
                            customLayout.setTextViewText(
                                R.id.tv_current_intake,
                                "$currentIntake " + if(waterMetricsName == WaterMeasure.OUNCES.name) "Oz" else "mL"
                            )
                            customLayout.setTextViewText(R.id.tv_ml_left, mlLeftStr + if(waterMetricsName == WaterMeasure.OUNCES.name) " Oz " else " mL "+ "left")
                            customLayout.setTextViewText(R.id.glasses_number, " $glassesLeft")
                            customLayout.setImageViewResource(
                                R.id.iv_progress,
                                getProgressImage(percentage)
                            )
                        }
                        /*val addWaterIntent = Intent(context, AddWaterReceiver::class.java).apply {
                        putExtra(WATER_VOLUME, defaultVolume)
                        putExtra(NOTIFICATION_ID, 1)
                    }*/

                        /* val addWaterPendingIntent = PendingIntent.getBroadcast(
                         context,
                         0,
                         addWaterIntent,
                         PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                     )
 */
                        //customLayout.setOnClickPendingIntent(R.id.btn_add_intake, openAppPendingIntent)


                        if (isWithinRange) {
                            prepareNotification(
                                context,
                                customSmallLayout,
                                customLayout,
                                soundUri
                            )
                        }

                        val scheduler = NotificationScheduler(context)
                        scheduler.scheduleNextNotification(
                            startTime,
                            endTime,
                            intervalMillis,
                            message,
                            soundUri ?: ""
                        )
                        sharedPreferencesRepository.saveMuteNotificationsDuration("")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching user data: ${e.message}")
            }
        }
    }

    private fun prepareNotification(
        context: Context,
        customSmallLayout: RemoteViews,
        customLayout: RemoteViews?,
        soundUri: String?,
    ) {

        val channelId = getOrCreateChannel(context, soundUri)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val pushType = if (customLayout != null) PushType.LARGE else PushType.SMALL

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification_click", true)
            putExtra("push_type", pushType.name)
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT
        )

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.notification_logo, 1)
            .setContentTitle("")
            .setContentText("")
            .setCustomContentView(customSmallLayout)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            //.setSilent(true)
            .setContentIntent(openAppPendingIntent)
        //.setDeleteIntent(dismissPendingIntent)
        customLayout?.let {
            notificationBuilder.setCustomBigContentView(it)
        } ?: notificationBuilder.setStyle(NotificationCompat.DecoratedCustomViewStyle())

        val notification = notificationBuilder.build()
        notificationManager.notify(1, notification)

        analyticsManager.logPushAction(action = PushAction.SHOW, type = pushType)
    }

    private fun getOrCreateChannel(context: Context, soundUri: String?): String {
        val normalizedUri = soundUri ?: "default"
        return channelMap.computeIfAbsent(normalizedUri) {
            val channelId = "REMINDER_CHANNEL_${normalizedUri.hashCode()}"
            createNotificationChannel(context, channelId, soundUri)
            channelId
        }
    }

    private fun createNotificationChannel(context: Context, channelId: String, soundUri: String?) {
        val notificationManager =
            context.getSystemService(NotificationManager::class.java)

        val importance = NotificationManager.IMPORTANCE_HIGH
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()

        val channel = NotificationChannel(channelId, "Water Reminder", importance).apply {
            description = "Reminder notification channel"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(getSoundUri(soundUri, context), audioAttributes)
        }

        notificationManager.createNotificationChannel(channel)
    }


    private fun getSoundUri(
        soundUri: String?,
        context: Context,
    ): Uri? {
        return when {
            soundUri.isNullOrEmpty() -> {
                try {
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting default notification URI: ${e.message}")
                    null
                }
            }

            soundUri.toIntOrNull() != null -> {
                try {
                    val soundResId = soundUri.toInt()
                    Uri.parse("android.resource://${context.packageName}/$soundResId")
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting resource URI: ${e.message}")
                    null
                }
            }

            else -> {
                try {
                    val uri = Uri.parse(soundUri)
                    val descriptor = context.contentResolver.openAssetFileDescriptor(uri, "r")
                    descriptor?.close()
                    uri
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting custom URI: $soundUri, error: ${e.message}")
                    null
                }
            }
        }
    }


    private fun getProgressImage(progress: Float): Int {
        return when {
            progress == 0f -> R.drawable.notification_progress_0
            progress > 0f && progress <= 10f -> R.drawable.notification_progress_10
            progress > 10f && progress <= 20f -> R.drawable.notification_progress_20
            progress > 20f && progress <= 30f -> R.drawable.notification_progress_30
            progress > 30f && progress <= 40f -> R.drawable.notification_progress_40
            progress > 40f && progress <= 50f -> R.drawable.notification_progress_50
            progress > 50f && progress <= 60f -> R.drawable.notification_progress_60
            progress > 60f && progress <= 70f -> R.drawable.notification_progress_70
            progress > 70f && progress <= 80f -> R.drawable.notification_progress_80
            progress > 80f && progress <= 90f -> R.drawable.notification_progress_90
            progress > 90f && progress <= 100f -> R.drawable.notification_progress_100
            else -> R.drawable.notification_progress_100
        }
    }
}

