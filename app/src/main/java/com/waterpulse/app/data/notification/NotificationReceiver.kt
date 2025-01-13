package com.waterpulse.app.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.waterpulse.app.R
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.presentation.mainActivity.MainActivity
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject

const val MESSAGE = "MESSAGE"
const val SOUND_URI = "SOUND_URI"
const val START_TIME = "START_TIME"
const val END_TIME = "END_TIME"
const val INTERVAL_MILLIS = "INTERVAL_MILLIS"
private const val REMINDER_CHANNEL = "REMINDER_CHANNEL"
const val IS_WITHIN_RANGE = "IS_WITHIN_RANGE"
const val NOTIFICATION_ID = "NOTIFICATION_ID"
const val WATER_VOLUME = "WATER_VOLUME"

object MediaPlayerSingleton {
    var mediaPlayer: MediaPlayer? = null
}

class NotificationReceiver : BroadcastReceiver {

    @Inject
    lateinit var databaseRepository: DatabaseRepository
    @Inject
    lateinit var sharedPreferencesRepository: SharedPreferencesRepository

    constructor()

    @Inject
    constructor(databaseRepository: DatabaseRepository, sharedPreferencesRepository: SharedPreferencesRepository) {
        this@NotificationReceiver.databaseRepository = databaseRepository
        this@NotificationReceiver.sharedPreferencesRepository = sharedPreferencesRepository
    }

    companion object {
        private const val TAG = "NotificationReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val entryPoint =
            EntryPointAccessors.fromApplication(context, NotificationReceiverEntryPoint::class.java)
        databaseRepository = entryPoint.getDatabaseRepository()
        sharedPreferencesRepository = entryPoint.sharedPreferencesRepository()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userInfo = databaseRepository.getUser()

                val dailyGoal = userInfo?.dailyGoal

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
                val currentIntake = todayRecords?.sumOf { it.volume } ?: 0
                val percentage = if (dailyGoal != null && dailyGoal > 0) {
                    (currentIntake.toFloat() / dailyGoal.toFloat()) * 100
                } else {
                    0f
                }
                val defaultVolume = sharedPreferencesRepository.getDefaultWaterVolume()


                withContext(Dispatchers.Main) {
                    val message = intent.getStringExtra(MESSAGE) ?: "It's time to drink water"
                    val soundUri = intent.getStringExtra(SOUND_URI)
                    val startTime = intent.getStringExtra(START_TIME) ?: "08:00"
                    val endTime = intent.getStringExtra(END_TIME) ?: "19:00"
                    val intervalMillis = intent.getLongExtra(INTERVAL_MILLIS, 3600000)
                    val isWithinRange = intent.getBooleanExtra(IS_WITHIN_RANGE, false)

                    Log.d(TAG, "Received notification trigger:")
                    Log.d(TAG, "Message: $message")
                    Log.d(TAG, "Sound URI: $soundUri")
                    Log.d(TAG, "Start Time: $startTime")
                    Log.d(TAG, "End Time: $endTime")
                    Log.d(TAG, "Interval (millis): $intervalMillis")
                    Log.d(
                        TAG,
                        "Daily Goal: $dailyGoal, Current Volume: $currentIntake, Percentage: $percentage%"
                    )
                    val mlLeft = dailyGoal?.minus(currentIntake)
                    val mlLeftStr = if (mlLeft != null && mlLeft > 0) mlLeft.toString() else ""
                    val glassesLeft = if (mlLeft != null && mlLeft > 0) (mlLeft / defaultVolume).toString() else "0"
                    val customLayout =
                        RemoteViews(context.packageName, R.layout.notification_custom_layout)
                    val customSmallLayout =
                        RemoteViews(context.packageName, R.layout.notification_small_layout)
                    customLayout.setTextViewText(
                        R.id.water_percentage_text,
                        "${percentage.toInt()}%"
                    )
                    customLayout.setTextViewText(R.id.tv_daily_goal, "/${dailyGoal} mL")
                    customLayout.setTextViewText(R.id.tv_current_intake, "${currentIntake} mL")
                    customLayout.setTextViewText(R.id.tv_ml_left, "$mlLeftStr mL left")
                    customLayout.setTextViewText(R.id.glasses_number, " $glassesLeft")
                    customLayout.setImageViewResource(
                        R.id.iv_progress,
                        getProgressImage(percentage)
                    )
                    val addWaterIntent = Intent(context, AddWaterReceiver::class.java).apply {
                        putExtra(WATER_VOLUME, defaultVolume)
                        putExtra(NOTIFICATION_ID, 1)
                    }

                    val addWaterPendingIntent = PendingIntent.getBroadcast(
                        context,
                        0,
                        addWaterIntent,
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )

                    customLayout.setOnClickPendingIntent(R.id.btn_add_intake, addWaterPendingIntent)


                    if (isWithinRange) {
                        val notificationManager =
                            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                        val channel = NotificationChannel(
                            REMINDER_CHANNEL,
                            "Water Reminder",
                            NotificationManager.IMPORTANCE_HIGH
                        )
                        notificationManager.createNotificationChannel(channel)

                        val openAppIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        val openAppPendingIntent = PendingIntent.getActivity(
                            context,
                            0,
                            openAppIntent,
                            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT
                        )

                        val dismissIntent = Intent(context, NotificationDismissReceiver::class.java)
                        val dismissPendingIntent = PendingIntent.getBroadcast(
                            context,
                            0,
                            dismissIntent,
                            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
                        )

                        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL)
                            .setSmallIcon(R.drawable.notification_logo, 1)
                            .setContentTitle("")
                            .setContentText("")
                            .setCustomContentView(customSmallLayout)
                            .setCustomBigContentView(customLayout)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setAutoCancel(true)
                            .setSilent(true)
                            .setContentIntent(openAppPendingIntent)
                            .setDeleteIntent(dismissPendingIntent)
                            .build()

                        notificationManager.notify(1, notification)

                        val mediaPlayer = when {
                            soundUri.isNullOrEmpty() -> {
                                try {
                                    MediaPlayer().apply {
                                        val defaultUri =
                                            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                                        setDataSource(context, defaultUri)
                                        setAudioAttributes(
                                            android.media.AudioAttributes.Builder()
                                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                                .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                                                .build()
                                        )
                                        prepare()
                                    }
                                } catch (e: Exception) {
                                    Log.e(
                                        TAG,
                                        "Error initializing MediaPlayer with default URI: ${e.message}"
                                    )
                                    null
                                }
                            }

                            soundUri.toIntOrNull() != null -> {
                                try {
                                    val soundResId = soundUri.toInt()
                                    MediaPlayer().apply {
                                        val resourceUri =
                                            Uri.parse("android.resource://${context.packageName}/$soundResId")
                                        setDataSource(context, resourceUri)
                                        setAudioAttributes(
                                            android.media.AudioAttributes.Builder()
                                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                                .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                                                .build()
                                        )
                                        prepare()
                                    }
                                } catch (e: Exception) {
                                    Log.e(
                                        TAG,
                                        "Error initializing MediaPlayer with resource URI: ${e.message}"
                                    )
                                    null
                                }
                            }

                            else -> {
                                try {
                                    MediaPlayer().apply {
                                        val descriptor =
                                            context.contentResolver.openAssetFileDescriptor(
                                                Uri.parse(soundUri), "r"
                                            )
                                        descriptor?.let {
                                            setDataSource(
                                                it.fileDescriptor,
                                                it.startOffset,
                                                it.length
                                            )
                                            setAudioAttributes(
                                                android.media.AudioAttributes.Builder()
                                                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                                                    .build()
                                            )
                                            prepare()
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.e(
                                        TAG,
                                        "Error initializing MediaPlayer for URI: $soundUri, error: ${e.message}"
                                    )
                                    null
                                }
                            }
                        }


                        mediaPlayer?.let {
                            try {
                                MediaPlayerSingleton.mediaPlayer = it
                                it.setOnCompletionListener { player -> player.release() }
                                it.start()
                                Log.d(TAG, "Playing sound using MediaPlayer")
                            } catch (e: Exception) {
                                Log.e(TAG, "Error playing sound: ${e.message}")
                                it.release()
                            }
                        } ?: Log.e(TAG, "MediaPlayer initialization failed")
                    }

                    val scheduler = NotificationScheduler(context)
                    scheduler.scheduleNextNotification(
                        startTime,
                        endTime,
                        intervalMillis,
                        message,
                        soundUri ?: ""
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching user data: ${e.message}")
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

