package com.hydroguru.app.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.analytics.AnalyticsManagerImpl
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.domain.models.PushAction
import com.hydroguru.app.domain.models.PushType
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.presentation.mainActivity.MainActivity
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class MyFirebaseMessagingService : FirebaseMessagingService {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val TAG = "MyFirebaseMessagingService"
    @Inject
    lateinit var databaseRepository: DatabaseRepository


    @Inject
    lateinit var analyticsManager: AnalyticsManager

    constructor()

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val entryPoint =
            EntryPointAccessors.fromApplication(this.applicationContext, NotificationReceiverEntryPoint::class.java)
        databaseRepository = entryPoint.getDatabaseRepository()
        analyticsManager = entryPoint.getAnalyticsManager()
        remoteMessage.notification?.let { notification ->
            CoroutineScope(Dispatchers.IO).launch {
                Log.e(TAG, "RECEIVE FCM NOTIFICATION")
                try {
                    val userInfo = databaseRepository.getUser()
                    val appSettings = databaseRepository.getAppSettings()
                    val notificationsEnabled = appSettings?.notificationsEnabled
                    if (notificationsEnabled == true) {
                        val isProUser = userInfo?.subscriptionType == SubscriptionType.PAID

                        val soundUri = databaseRepository.getAppSettings()?.selectedSoundJson

                        withContext(Dispatchers.Main) {
                            var customLayout: RemoteViews? = null
                            val customSmallLayout = RemoteViews(
                                packageName,
                                R.layout.notification_small_layout
                            )
                            customSmallLayout.setTextViewText(
                                R.id.tv_message,
                                notification.body
                            )
                            customSmallLayout.setTextViewText(
                                R.id.time_to_hyd,
                                notification.title
                            )
                            if (isProUser) {
                                customLayout = RemoteViews(
                                    packageName,
                                    R.layout.notification_tip_custom_layout
                                )

                            }

                            prepareNotification(
                                notificationId = 5,
                                context = this@MyFirebaseMessagingService,
                                customSmallLayout = customSmallLayout,
                                customLayout = customLayout,
                                soundUri = soundUri
                            )

                            databaseRepository.addNotification(
                                Notification(
                                    id = 0,
                                    notificationTypeName = NotificationType.RemoteNotification.name,
                                    text = "${notification.title} ${notification.body}",
                                    dateTime = LocalDateTime.now().format(formatter),
                                    isRead = false
                                )
                            )
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing notification: ${e.message}")
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token: $token")
    }

    private fun prepareNotification(
        notificationId: Int = 1,
        context: Context,
        customSmallLayout: RemoteViews,
        customLayout: RemoteViews?,
        soundUri: String?
    ) {
        val channelId = getOrCreateChannel(context, soundUri)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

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
            .setContentIntent(openAppPendingIntent)

        customLayout?.let {
            notificationBuilder.setCustomBigContentView(it)
        } ?: notificationBuilder.setStyle(NotificationCompat.DecoratedCustomViewStyle())

        val notification = notificationBuilder.build()
        notificationManager.notify(notificationId, notification)

        analyticsManager.logPushAction(action = PushAction.SHOW, type = PushType.DRINK)
    }

    private fun getOrCreateChannel(context: Context, soundUri: String?): String {
        val channelId = "default_channel_id"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Default Channel",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                soundUri?.let {
                    setSound(android.net.Uri.parse(it), android.media.AudioAttributes.Builder().build())
                }
            }
            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
        return channelId
    }
}