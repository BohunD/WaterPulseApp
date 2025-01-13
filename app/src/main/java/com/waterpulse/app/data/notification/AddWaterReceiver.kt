package com.waterpulse.app.data.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.repository.DatabaseRepository
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject



@AndroidEntryPoint
class AddWaterReceiver  : BroadcastReceiver {
    @Inject
    lateinit var databaseRepository: DatabaseRepository
    constructor()

    @Inject
    constructor(databaseRepository: DatabaseRepository) {
        this@AddWaterReceiver.databaseRepository = databaseRepository
    }
    override fun onReceive(context: Context, intent: Intent) {
        val entryPoint =
            EntryPointAccessors.fromApplication(context, NotificationReceiverEntryPoint::class.java)
        databaseRepository = entryPoint.getDatabaseRepository()
        val waterVolume = intent.getIntExtra(WATER_VOLUME, 250)
        val notificationId = intent.getIntExtra(NOTIFICATION_ID, 0)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val formattedDateTime = LocalDateTime.now().format(formatter).toString()
                databaseRepository.addRecord(Record(volume = waterVolume, dateTime = formattedDateTime) )
                Log.d("AddWaterReceiver", "Added $waterVolume mL to the database.")
            } catch (e: Exception) {
                Log.e("AddWaterReceiver", "Error adding water intake: ${e.message}")
            }
            withContext(Dispatchers.Main){
                val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(notificationId)
            }
        }
    }
}