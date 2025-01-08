package com.waterpulse.app.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.gson.Gson
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.domain.repository.DatabaseRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver @Inject constructor(
    val databaseRepository: DatabaseRepository,
) :
    BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val scheduler = NotificationScheduler(context)
            val repository = databaseRepository
            CoroutineScope(Dispatchers.IO).launch {
                val settings = repository.getAppSettings()
                val gson = Gson()
                val sound = gson.fromJson(settings?.selectedSoundJson, Sound::class.java)
                    ?: Sound("Default")
                val soundUri =
                    if (sound.resId != null) sound.resId.toString() else if (!sound.uri.isNullOrEmpty()) sound.uri else ""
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
}

