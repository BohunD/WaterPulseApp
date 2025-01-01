package com.waterpulse.app.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import com.waterpulse.app.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter

const val MESSAGE = "MESSAGE"
const val SOUND_URI = "SOUND_URI"
const val START_TIME = "START_TIME"
const val END_TIME = "END_TIME"
const val INTERVAL_MILLIS = "INTERVAL_MILLIS"
private const val REMINDER_CHANNEL = "REMINDER_CHANNEL"

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NotificationReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val message = intent.getStringExtra(MESSAGE) ?: "It's time to drink water"
        val soundUri = intent.getStringExtra(SOUND_URI)
        val startTime = intent.getStringExtra(START_TIME) ?: "08:00"
        val endTime = intent.getStringExtra(END_TIME) ?: "19:00"
        val intervalMillis = intent.getLongExtra(INTERVAL_MILLIS, 3600000)

        Log.d(TAG, "Received notification trigger:")
        Log.d(TAG, "Message: $message")
        Log.d(TAG, "Sound URI: $soundUri")
        Log.d(TAG, "Start Time: $startTime")
        Log.d(TAG, "End Time: $endTime")
        Log.d(TAG, "Interval (millis): $intervalMillis")

        val now = LocalTime.now()
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val start = LocalTime.parse(startTime, formatter)
        val end = LocalTime.parse(endTime, formatter)

        if (now.isBefore(start.minusMinutes(2)) || now.isAfter(end.plusMinutes(2))) {
            Log.d(
                TAG,
                "Current time $now is outside the active period ($start - $end). No notification shown."
            )
            return
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            REMINDER_CHANNEL,
            "Water Reminder",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_logo)
            .setContentTitle("Water Pulse")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSilent(true)
            .build()

        Log.d(TAG, "Showing notification with message: $message")
        notificationManager.notify(1, notification)

        val mediaPlayer = when {
            soundUri.isNullOrEmpty() -> {
                MediaPlayer.create(context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            }
            soundUri.toIntOrNull() != null -> {
                val soundResId = soundUri.toInt()
                MediaPlayer.create(context, soundResId)
            }
            else -> {

                try {
                    MediaPlayer().apply {
                        setDataSource(context, Uri.parse(soundUri))
                        prepare()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error initializing MediaPlayer for URI: $soundUri, error: ${e.message}")
                    null
                }
            }
        }

        mediaPlayer?.let {
            try {
                it.setOnCompletionListener { player -> player.release() }
                it.start()
                Log.d(TAG, "Playing sound using MediaPlayer")
            } catch (e: Exception) {
                Log.e(TAG, "Error playing sound: ${e.message}")
                it.release()
            }
        } ?: Log.e(TAG, "MediaPlayer initialization failed")

        val scheduler = NotificationScheduler(context)
        scheduler.scheduleNextNotification(
            startTime,
            endTime,
            intervalMillis,
            message,
            soundUri ?: ""
        )
    }
}
