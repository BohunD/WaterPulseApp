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
import com.bumptech.glide.Glide
import com.waterpulse.app.R
import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.data.notification.NotificationScheduler.Companion.REQUEST_ID_30_DAYS
import com.waterpulse.app.data.notification.NotificationScheduler.Companion.REQUEST_ID_3_DAYS
import com.waterpulse.app.data.notification.NotificationScheduler.Companion.REQUEST_ID_7_DAYS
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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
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
const val NOTIFICATION_TYPE = "NOTIFICATION_TYPE"
const val GOAL_CHALLENGE = "GOAL_CHALLENGE"
const val CURRENT_PROGRESS_CHALLENGE = "CURRENT_PROGRESS_CHALLENGE"
const val REWARD_DAYS_CHALLENGE = "REWARD_DAYS_CHALLENGE"
const val TIP_NAME = "TIP_NAME"
const val TIP_IMAGE_URL = "TIP_IMAGE_URL"
const val NOTIFICATION_TEXT = "NOTIFICATION_TEXT"

enum class NotificationType {
    WaterReminder,
    TipsReminder,
    Static3Days,
    Static7Days,
    Static30Days,
    ChallengeReminder,
    OrangeAlarm,
    RedAlarm,
    BatterySavingModeActive,
    NotificationsPermissionGranted,
    NotificationsDisabled,
    FiftyPercentGoal,
    OneHundredPercentGoal,
    RemoteNotification,

}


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
        analyticsManager: AnalyticsManager,
    ) {
        this@NotificationReceiver.databaseRepository = databaseRepository
        this@NotificationReceiver.sharedPreferencesRepository = sharedPreferencesRepository
        this@NotificationReceiver.analyticsManager = analyticsManager
    }

    companion object {
        private const val TAG = "NotificationReceiver"
        private val channelMap = ConcurrentHashMap<String, String>()
        private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    }

    override fun onReceive(context: Context, intent: Intent) {
        val entryPoint =
            EntryPointAccessors.fromApplication(context, NotificationReceiverEntryPoint::class.java)
        databaseRepository = entryPoint.getDatabaseRepository()
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        analyticsManager = entryPoint.getAnalyticsManager()
        val notificationType = intent.getStringExtra(NOTIFICATION_TYPE)
        when (notificationType) {
            NotificationType.TipsReminder.name -> {
                onTipsReceive(intent, context)
            }

            NotificationType.ChallengeReminder.name -> {
                onChallengeReceive(intent, context)
            }
            NotificationType.Static3Days.name->{
                onStatic3DaysReceived(intent, context)
            }
            NotificationType.Static7Days.name->{
                onStatic7DaysReceived(intent, context)
            }
            NotificationType.Static30Days.name->{
                onStatic30DaysReceived(intent, context)
            }

            else -> {
                Log.d(TAG, "OnReceive")
                onWaterIntakeReceive(intent, context)
            }
        }
    }

    private fun onStatic3DaysReceived(intent: Intent, context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            Log.e(TAG, "RECEIVE 3 DAYS NOTIFICATION")
            try {
                val appSettings = databaseRepository.getAppSettings()
                val notificationsEnabled = appSettings?.notificationsEnabled


                val text =
                    intent.getStringExtra(NOTIFICATION_TEXT) ?: ""

                withContext(Dispatchers.Main) {
                    val soundUri = intent.getStringExtra(SOUND_URI)
                    val customSmallLayout =
                        RemoteViews(
                            context.packageName,
                            R.layout.notification_small_layout
                        )
                    customSmallLayout.setTextViewText(
                        R.id.time_to_hyd,
                        text
                    )
                    customSmallLayout.setTextViewText(
                        R.id.tv_message,
                        ""
                    )
                    if (notificationsEnabled == true) {

                        prepareNotification(
                            REQUEST_ID_3_DAYS,
                            context = context,
                            customSmallLayout = customSmallLayout,
                            customLayout = null,
                            soundUri = soundUri
                        )
                        databaseRepository.addNotification(
                            com.waterpulse.app.domain.models.Notification(
                                id = 0, notificationTypeName = NotificationType.Static3Days.name,
                                text = text,
                                dateTime = LocalDateTime.now().format(formatter),
                                isRead = false
                            )
                        )


                    }
                }


            } catch (e: Exception) {
                Log.e(TAG, "RECEIVER 3 DAYS ERROR: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private fun onStatic7DaysReceived(intent: Intent, context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            Log.e(TAG, "RECEIVE 7 DAYS NOTIFICATION")
            try {
                val appSettings = databaseRepository.getAppSettings()
                val notificationsEnabled = appSettings?.notificationsEnabled


                val text =
                    intent.getStringExtra(NOTIFICATION_TEXT) ?: ""

                withContext(Dispatchers.Main) {
                    val soundUri = intent.getStringExtra(SOUND_URI)
                    val customSmallLayout =
                        RemoteViews(
                            context.packageName,
                            R.layout.notification_small_layout
                        )
                    customSmallLayout.setTextViewText(
                        R.id.time_to_hyd,
                        text
                    )
                    customSmallLayout.setTextViewText(
                        R.id.tv_message,
                        ""
                    )
                    if (notificationsEnabled == true) {

                        prepareNotification(
                            REQUEST_ID_7_DAYS,
                            context = context,
                            customSmallLayout = customSmallLayout,
                            customLayout = null,
                            soundUri = soundUri
                        )
                        databaseRepository.addNotification(
                            com.waterpulse.app.domain.models.Notification(
                                id = 0, notificationTypeName = NotificationType.Static3Days.name,
                                text = text,
                                dateTime = LocalDateTime.now().format(formatter),
                                isRead = false
                            )
                        )


                    }
                    val scheduler = NotificationScheduler(context)
                    scheduler.schedule7DaysStaticNotification(
                        dateTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0)
                            .plusDays(7).format(
                                formatter
                            ),
                        soundUri ?: ""
                    )
                }


            } catch (e: Exception) {
                Log.e(TAG, "RECEIVER 7 DAYS ERROR: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private fun onStatic30DaysReceived(intent: Intent, context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            Log.e(TAG, "RECEIVE 30 DAYS NOTIFICATION")
            try {
                val appSettings = databaseRepository.getAppSettings()
                val notificationsEnabled = appSettings?.notificationsEnabled


                val text =
                    intent.getStringExtra(NOTIFICATION_TEXT) ?: ""

                withContext(Dispatchers.Main) {
                    val soundUri = intent.getStringExtra(SOUND_URI)
                    val customSmallLayout =
                        RemoteViews(
                            context.packageName,
                            R.layout.notification_small_layout
                        )
                    customSmallLayout.setTextViewText(
                        R.id.time_to_hyd,
                        text
                    )
                    customSmallLayout.setTextViewText(
                        R.id.tv_message,
                        ""
                    )
                    if (notificationsEnabled == true) {

                        prepareNotification(
                            REQUEST_ID_30_DAYS,
                            context = context,
                            customSmallLayout = customSmallLayout,
                            customLayout = null,
                            soundUri = soundUri
                        )
                        databaseRepository.addNotification(
                            com.waterpulse.app.domain.models.Notification(
                                id = 0, notificationTypeName = NotificationType.Static3Days.name,
                                text = text,
                                dateTime = LocalDateTime.now().format(formatter),
                                isRead = false
                            )
                        )


                    }
                }


            } catch (e: Exception) {
                Log.e(TAG, "RECEIVER 30 DAYS ERROR: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private fun onWaterIntakeReceive(intent: Intent, context: Context) {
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
                    if (waterMetricsName == WaterMeasure.OUNCES.name) {
                        dailyGoal = dailyGoal?.let { UnitConverter.millilitersToOunces(it) }
                        currentIntake = UnitConverter.millilitersToOunces(currentIntake)
                    }
                    val percentage = if (dailyGoal != null && dailyGoal > 0) {
                        (currentIntake.toFloat() / dailyGoal.toFloat()) * 100
                    } else {
                        0f
                    }
                    var defaultVolume = sharedPreferencesRepository.getDefaultWaterVolume()
                    if (waterMetricsName == WaterMeasure.OUNCES.name) {
                        defaultVolume = UnitConverter.millilitersToOunces(defaultVolume)
                    }


                    withContext(Dispatchers.Main) {
                        val message =
                            intent.getStringExtra(MESSAGE) ?: "It's time to drink water"
                        val soundUri = intent.getStringExtra(SOUND_URI)
                        val startTime = intent.getStringExtra(START_TIME) ?: "08:00"
                        val endTime = intent.getStringExtra(END_TIME) ?: "19:00"
                        val intervalMillis = intent.getLongExtra(INTERVAL_MILLIS, 3600000)
                        val isWithinRange = intent.getBooleanExtra(IS_WITHIN_RANGE, false)
                        val mlLeft = dailyGoal?.minus(currentIntake)
                        val mlLeftStr =
                            if (mlLeft != null && mlLeft > 0) mlLeft.toString() else "0"
                        val glassesLeft =
                            if (mlLeft != null && mlLeft > 0) (mlLeft / defaultVolume).toString() else "0"
                        var customLayout: RemoteViews? = null
                        val customSmallLayout =
                            RemoteViews(
                                context.packageName,
                                R.layout.notification_small_layout
                            )
                        if (isProUser) {
                            customSmallLayout.setTextViewText(R.id.tv_message, message)
                            customLayout =
                                RemoteViews(
                                    context.packageName,
                                    R.layout.notification_custom_layout
                                )
                            customLayout?.let {
                                it.setProgressBar(
                                    R.id.progress_bar,
                                    100,
                                    percentage.toInt(),
                                    false
                                )
                                it.setTextViewText(
                                    R.id.tv_daily_goal,
                                    "/${dailyGoal} " + if (waterMetricsName == WaterMeasure.OUNCES.name) "Oz" else "mL"
                                )
                                it.setTextViewText(
                                    R.id.tv_current_intake,
                                    "$currentIntake " + if (waterMetricsName == WaterMeasure.OUNCES.name) "Oz" else "mL"
                                )
                                it.setTextViewText(
                                    R.id.tv_ml_left,
                                    mlLeftStr + if (waterMetricsName == WaterMeasure.OUNCES.name) " Oz " else " mL " + "left"
                                )
                                it.setTextViewText(
                                    R.id.glasses_number,
                                    " $glassesLeft"
                                )
                            }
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

                        val scheduler = NotificationScheduler(context)

                        if (isWithinRange) {
                            Log.d(TAG, "isWithinRange")
                            prepareNotification(

                                context = context,
                                customSmallLayout = customSmallLayout,
                                customLayout = customLayout,
                                soundUri = soundUri
                            )
                            val textList = listOf(
                                "Time to take a sip! Your body will thank you for this tiny act of self-care.",
                                "Hydration check! Have you had any water lately? Let’s keep it going!",
                                "Just a little reminder — even one glass makes a difference. Stay refreshed!",
                                "Keep that energy up — a quick drink of water can do wonders!",
                                "Hey, wellness warrior! Take a moment to hydrate and reset your focus."
                            )
                            val randomText = textList.random()
                            databaseRepository.addNotification(
                                com.waterpulse.app.domain.models.Notification(
                                    id = 0,
                                    notificationTypeName = NotificationType.WaterReminder.name,
                                    text = randomText,
                                    dateTime = LocalDateTime.now().format(formatter),
                                    isRead = false
                                )
                            )
                            val startDateStr = userInfo?.currentChallenge?.startDateTime
                            val finishDateStr = userInfo?.currentChallenge?.finishDateTime
                            if (!finishDateStr.isNullOrEmpty() && !startDateStr.isNullOrEmpty() && sharedPreferencesRepository.getHydrationChallengeNotificationShowedDate() != LocalDate.now()) {

                                val startDate = LocalDateTime.parse(startDateStr, formatter)
                                val goalChallenge =
                                    userInfo?.currentChallenge?.durationDays ?: 0

                                var validDaysCount = 0
                                for (i in 0..ChronoUnit.DAYS.between(
                                    startDate.toLocalDate(),
                                    today.toLocalDate()
                                )) {
                                    val day = today.minusDays(i.toLong())
                                    if (databaseRepository.getRecordsForDay(day).size >= 3) {
                                        validDaysCount++
                                    }
                                }


                                val rewardDays =
                                    userInfo?.currentChallenge?.rewardProDays ?: 0
                                scheduler.scheduleChallengeNotification(
                                    startTime,
                                    goalChallenge,
                                    validDaysCount,
                                    rewardDays,
                                    soundUri ?: ""
                                )
                                sharedPreferencesRepository.saveHydrationChallengeNotificationShowedDate(
                                    LocalDate.now()
                                )
                            }
                        }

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

    private fun onTipsReceive(intent: Intent, context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            Log.e(TAG, "RECEIVE TIP NOTIFICATION")
            try {
                val userInfo = databaseRepository.getUser()
                val appSettings = databaseRepository.getAppSettings()
                val notificationsEnabled = appSettings?.notificationsEnabled
                if (notificationsEnabled == true) {
                    val isProUser =
                        userInfo?.subscriptionType == SubscriptionType.PAID

                    val tipName =
                        intent.getStringExtra(TIP_NAME) ?: ""

                    val tipImageUrl =
                        intent.getStringExtra(TIP_IMAGE_URL) ?: ""

                    withContext(Dispatchers.Main) {
                        val soundUri = intent.getStringExtra(SOUND_URI)
                        var customLayout: RemoteViews? = null
                        val customSmallLayout =
                            RemoteViews(
                                context.packageName,
                                R.layout.notification_small_layout
                            )
                        customSmallLayout.setTextViewText(
                            R.id.tv_message,
                            "Available in the app"
                        )
                        customSmallLayout.setTextViewText(
                            R.id.time_to_hyd,
                            "New tips "
                        )
                        customSmallLayout.setTextViewText(R.id.tip_name, "“$tipName”")
                        if (isProUser) {


                            customLayout =
                                RemoteViews(
                                    context.packageName,
                                    R.layout.notification_tip_custom_layout
                                )
                            customLayout.setTextViewText(R.id.tv_tip_name, "”$tipName“")
                            val bitmap = withContext(Dispatchers.IO) {
                                try {
                                    Glide.with(context.applicationContext)
                                        .asBitmap()
                                        .load(tipImageUrl)
                                        .placeholder(R.drawable.empty_image)
                                        .error(R.drawable.empty_image)
                                        .submit(512, 512)
                                        .get()
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error loading image: ${e.message}")
                                    null
                                }
                            }
                            if (bitmap != null) {
                                customLayout.setImageViewBitmap(R.id.tip_image, bitmap)
                            } else {
                                customLayout.setImageViewResource(
                                    R.id.tip_image,
                                    R.drawable.empty_image
                                )
                            }

                        }

                        prepareNotification(
                            2,
                            context = context,
                            customSmallLayout = customSmallLayout,
                            customLayout = customLayout,
                            soundUri = soundUri
                        )
                        databaseRepository.addNotification(
                            com.waterpulse.app.domain.models.Notification(
                                id = 0, notificationTypeName = NotificationType.TipsReminder.name,
                                text = "Hey there! Don't forget to check out the new tips on \"$tipName\" for some super helpful info! ",
                                dateTime = LocalDateTime.now().format(formatter),
                                isRead = false
                            )
                        )


                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun onChallengeReceive(intent: Intent, context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userInfo = databaseRepository.getUser()
                if (!userInfo?.currentChallenge?.finishDateTime.isNullOrEmpty()) {
                    val appSettings = databaseRepository.getAppSettings()
                    val notificationsEnabled = appSettings?.notificationsEnabled
                    if (notificationsEnabled == true) {
                        val isProUser =
                            userInfo?.subscriptionType == SubscriptionType.PAID

                        val goalChallenge =
                            intent.getIntExtra(GOAL_CHALLENGE, 0) ?: 0
                        val currentProgress =
                            intent.getIntExtra(CURRENT_PROGRESS_CHALLENGE, 0) ?: 0
                        val rewardDays =
                            intent.getIntExtra(REWARD_DAYS_CHALLENGE, 0) ?: 0
                        val percentage =
                            currentProgress.toFloat() / goalChallenge.toFloat() * 100
                        Log.e("PERCENTAGE", percentage.toString())


                        withContext(Dispatchers.Main) {
                            val soundUri = intent.getStringExtra(SOUND_URI)
                            var customLayout: RemoteViews? = null
                            val customSmallLayout =
                                RemoteViews(
                                    context.packageName,
                                    R.layout.notification_small_layout
                                )
                            if (isProUser) {
                                val startDateStr = userInfo?.currentChallenge?.startDateTime
                                val startDate = LocalDateTime.parse(startDateStr, formatter)
                                val today = LocalDateTime.now()
                                var validDaysCount = 0
                                for (i in 0..ChronoUnit.DAYS.between(
                                    startDate.toLocalDate(),
                                    today.toLocalDate()
                                )) {
                                    val day = today.minusDays(i.toLong())
                                    if (databaseRepository.getRecordsForDay(day).size >= 3) {
                                        validDaysCount++
                                    }
                                }
                                customSmallLayout.setTextViewText(
                                    R.id.tv_message,
                                    "${goalChallenge - currentProgress} Days left to get $rewardDays Days Free Pro"
                                )
                                customSmallLayout.setTextViewText(
                                    R.id.time_to_hyd,
                                    "New Tips “Hydration Basics”"
                                )
                                customLayout =
                                    RemoteViews(
                                        context.packageName,
                                        R.layout.notification_challenge_custom_layout
                                    )
                                customLayout?.let {
                                    it.setProgressBar(
                                        R.id.progress_bar,
                                        100,
                                        percentage.toInt(),
                                        false
                                    )
                                    it.setTextViewText(
                                        R.id.tv_days_left,
                                        (goalChallenge - currentProgress).toString()
                                    )
                                    it.setTextViewText(
                                        R.id.tv_days_pro, rewardDays.toString()
                                    )
                                    it.setTextViewText(
                                        R.id.tv_progress,
                                        "$validDaysCount/$goalChallenge"
                                    )

                                }
                            }

                            prepareNotification(
                                2,
                                context = context,
                                customSmallLayout = customSmallLayout,
                                customLayout = customLayout,
                                soundUri = soundUri
                            )

                            databaseRepository.addNotification(
                                com.waterpulse.app.domain.models.Notification(
                                    id = 0,
                                    notificationTypeName = NotificationType.ChallengeReminder.name,
                                    text = "Great job on completing ${currentProgress+1} out of $goalChallenge challenge days! Keep up the fantastic work and finish strong!",
                                    dateTime = LocalDateTime.now().format(formatter),
                                    isRead = false
                                )
                            )

                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun prepareNotification(
        notificationId: Int = 1,
        context: Context,
        customSmallLayout: RemoteViews,
        customLayout: RemoteViews?,
        soundUri: String?,
    ) {

        val channelId = getOrCreateChannel(context, soundUri)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification_click", true)
            putExtra("push_type", PushType.DRINK.name)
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
        notificationManager.notify(notificationId, notification)

        analyticsManager.logPushAction(action = PushAction.SHOW, type = PushType.DRINK)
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

