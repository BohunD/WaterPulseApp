package com.waterpulse.app.presentation.notificationsCenter.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.data.notification.NotificationType
import com.waterpulse.app.domain.models.Challenge
import com.waterpulse.app.domain.models.Notification
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    @ApplicationContext private val  context: Context
) : ViewModel(),
    UnidirectionalViewModel<NotificationsContract.State, NotificationsContract.Event, NotificationsContract.Effect> by mvi(
        NotificationsContract.State()
    ) {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    override fun event(event: NotificationsContract.Event) = when(event) {
        is NotificationsContract.Event.DeleteNotification -> {
            deleteNotification(event.notification)
        }
        NotificationsContract.Event.GetData -> {
            getData()
        }
        NotificationsContract.Event.ReadAll -> {
            readAll()
        }

        is NotificationsContract.Event.ReadNotification -> {
            readNotification(event.notification)
        }

        NotificationsContract.Event.CheckBatteryOptimization -> {
            checkBatteryOptimization()
        }

        is NotificationsContract.Event.ChangeTurnOnNotificationsDialogVisibility -> {
            updateUiState{
                copy(showNotificationsRequestDialog = event.visible)
            }
        }

        NotificationsContract.Event.CheckNotificationsRequest -> {
            checkNotificationsRequest()
        }
    }

    private fun checkNotificationsRequest(){
        viewModelScope.launch(Dispatchers.IO) {
            val allNotifications = databaseRepository.getAllNotifications()
            if (isPushNotificationPermissionGranted(context)) {
                val notification =
                    allNotifications.filter { it.notificationTypeName == NotificationType.NotificationsPermissionGranted.name }
                        .firstOrNull()
                notification?.let { databaseRepository.deleteNotification(it) }
            }
        }
    }

    private fun checkBatteryOptimization(){
        viewModelScope.launch(Dispatchers.IO) {
            val allNotifications = databaseRepository.getAllNotifications()
            if (isIgnoringBatteryOptimizations(context)) {
                val notification =
                    allNotifications.filter { it.notificationTypeName == NotificationType.BatterySavingModeActive.name }
                        .firstOrNull()
                notification?.let { databaseRepository.deleteNotification(it) }
            }
        }
    }

    private fun readNotification(notification: Notification){
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.updateNotification(notification.copy(isRead = true))
        }
    }

    private fun deleteNotification(notification: Notification){
        viewModelScope.launch(Dispatchers.Default) {
            try {
                databaseRepository.deleteNotification(notification)
            }catch (e:Exception){
                e.printStackTrace()
            }
        }
    }

    private fun readAll(){
        viewModelScope.launch(Dispatchers.IO) {
            val allNotifications = databaseRepository.getAllNotifications()
            allNotifications.forEach {
                databaseRepository.updateNotification(it.copy(isRead = true))
            }
        }
    }

    private fun getData() {
        viewModelScope.launch(Dispatchers.IO) {
         /*   databaseRepository.addNotification(Notification(0,"lalalala", NotificationType.WaterReminder.name, LocalDateTime.now().format(formatter),false))
            databaseRepository.addNotification(Notification(0,"lalalala1", NotificationType.WaterReminder.name, LocalDateTime.now().format(formatter),false))
            databaseRepository.addNotification(Notification(0,"lalalala2", NotificationType.WaterReminder.name, LocalDateTime.now().format(formatter),false))
*/            checkChallenge()

            databaseRepository.observeNotifications().collectLatest { notifications ->
                val today = LocalDate.now()
                val thirtyDaysAgo = LocalDateTime.now().minusDays(30)

                val todayNotifications = notifications.filter {
                    val notificationDateTime = LocalDateTime.parse(it.dateTime, formatter)
                    notificationDateTime.toLocalDate() == today
                }.sortedByDescending {
                    LocalDateTime.parse(it.dateTime, formatter)
                }

                val last30DaysNotifications = notifications.filter {
                    val notificationDateTime = LocalDateTime.parse(it.dateTime, formatter)
                    notificationDateTime.isAfter(thirtyDaysAgo) && notificationDateTime.toLocalDate() != today
                }.sortedByDescending {
                    LocalDateTime.parse(it.dateTime, formatter)
                }

                updateUiState {
                    copy(
                        todayNotifications = todayNotifications,
                        last30DaysNotifications = last30DaysNotifications
                    )
                }
            }
            if(isIgnoringBatteryOptimizations(context)){
                val notification = databaseRepository.getAllNotifications().filter { it.notificationTypeName == NotificationType.BatterySavingModeActive.name }.firstOrNull()
                Log.d("!isEnergySavingModeEnabled(context)",notification.toString())

                notification?.let { databaseRepository.deleteNotification(it) }
            }
        }
    }
    private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val packageName = context.packageName
            powerManager.isIgnoringBatteryOptimizations(packageName)
        } else {
            true
        }
    }

    private fun isPushNotificationPermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun checkChallenge() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentChallenge = databaseRepository.getUser()?.currentChallenge
            val challengeStartStr = currentChallenge?.startDateTime

            if (!challengeStartStr.isNullOrEmpty()) {
                val challengeStart = LocalDateTime.parse(challengeStartStr, formatter)
                if (challengeStart.isBefore(LocalDateTime.now()) || challengeStart.isEqual(
                        LocalDateTime.now()
                    )
                ) {
                    var validDaysCount = 0
                    val today = LocalDateTime.now()


                    for (i in 0..ChronoUnit.DAYS.between(
                        challengeStart.toLocalDate(),
                        today.toLocalDate()
                    )) {
                        val day = today.minusDays(i.toLong())
                        if (databaseRepository.getRecordsForDay(day).size >= 3) {
                            validDaysCount++
                        }
                    }

                    updateUiState {
                        copy(
                            challengeIsActive = true
                        )
                    }



                }
            }
        }
    }
}