package com.hydroguru.app.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.gson.Gson
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.Sound
import com.hydroguru.app.domain.repository.DatabaseRepository
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var databaseRepository: DatabaseRepository


    override fun onReceive(context: Context, intent: Intent) {
        val entryPoint =
            EntryPointAccessors.fromApplication(context, NotificationReceiverEntryPoint::class.java)
        databaseRepository = entryPoint.getDatabaseRepository()
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            createNotificationChannel(context)

            val scheduler = NotificationScheduler(context)
            CoroutineScope(Dispatchers.IO).launch {
                val settings = databaseRepository.getAppSettings()
                val gson = Gson()
                val sound = gson.fromJson(settings?.selectedSoundJson, Sound::class.java)
                    ?: Sound(context.getString(R.string.reminder_sounds_sound_default))
                val soundUri = sound.resId?.toString() ?: sound.uri.orEmpty()

                settings?.let {
                    scheduler.scheduleNextNotification(
                        it.notificationsStart,
                        it.notificationsEnd,
                        it.notificationsIntervalMillis,
                        it.customNotificationMessage,
                        soundUri
                    )
                }
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
            val channelId = "hydroguru_notifications"
            val channelName = "Water Pulse Notifications"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Channel for Water Pulse app notifications"
            }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)

    }
}
