package com.waterpulse.app.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class NotificationDismissReceiver : BroadcastReceiver() {


    override fun onReceive(context: Context, intent: Intent) {
        MediaPlayerSingleton.mediaPlayer?.let {
            it.stop()
            it.release()
            MediaPlayerSingleton.mediaPlayer = null
            Log.d("NotificationDismissReceiver", "MediaPlayer stopped and released.")
        }
    }
}
