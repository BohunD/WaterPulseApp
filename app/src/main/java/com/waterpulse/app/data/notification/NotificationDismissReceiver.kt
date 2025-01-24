package com.waterpulse.app.data.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class NotificationDismissReceiver : BroadcastReceiver() {


    override fun onReceive(context: Context, intent: Intent) {
        val notificationId = intent.getIntExtra("NOTIFICATION_ID", -1)
        val channelId = intent.getStringExtra("CHANNEL_ID")

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notificationId != -1) {
            notificationManager.cancel(notificationId)
        }

        if (!channelId.isNullOrEmpty()) {
            notificationManager.deleteNotificationChannel(channelId)
            Log.d("NotificationDismissReceiver", "Deleted NotificationChannel: $channelId")
        }
    }
}
