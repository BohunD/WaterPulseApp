package com.hydroguru.app.presentation.reminderScreen.viewmodel

import android.content.res.Resources
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.hydroguru.app.R
import com.hydroguru.app.data.ApplicationResources
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.analytics.AnalyticsManagerImpl
import com.hydroguru.app.data.notification.NotificationType
import com.hydroguru.app.domain.models.AppSettings
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.domain.models.Sound
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.TimeFormat
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.ReminderRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject


@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val reminderRepository: ReminderRepository,
    private val analyticsManager: AnalyticsManager,
    @ApplicationResources private val resources: Resources
    ) : ViewModel(),
    UnidirectionalViewModel<ReminderContract.State, ReminderContract.Event, ReminderContract.Effect> by mvi(
        ReminderContract.State(),
    ) {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")


    override fun event(event: ReminderContract.Event) = when (event) {
        is ReminderContract.Event.EnableNotifications -> {
            if (!event.enabled && !state.value.showMuteNotificationsDialog)
                updateUiState { copy(showMuteNotificationsDialog = true) }
            else if (!event.enabled && state.value.showMuteNotificationsDialog) {
                enableNotifications(false)
                sharedPreferencesRepository.saveMuteNotificationsDuration("")
                updateUiState { copy(showMuteNotificationsDialog = false) }
            } else {
                enableNotifications(event.enabled)
                sharedPreferencesRepository.saveMuteNotificationsDuration("")
            }
        }

        ReminderContract.Event.GetInfoFromDb -> {
            getData()
        }

        is ReminderContract.Event.SelectEndTime -> {
            saveEndTime(event.time)
        }

        is ReminderContract.Event.SelectInterval -> {
            saveInterval(event.interval)
        }

        is ReminderContract.Event.SelectStartTime -> {
            saveStartTime(event.time)
        }

        is ReminderContract.Event.ChangeEndTimeMenuExpanded -> {
            updateUiState {
                copy(isEndTimeMenuExpanded = !state.value.isEndTimeMenuExpanded)
            }
        }

        is ReminderContract.Event.ChangeIntervalMenuExpanded -> {
            updateUiState {
                copy(isIntervalMenuExpanded = !state.value.isIntervalMenuExpanded)
            }
        }

        is ReminderContract.Event.ChangeStartTimeMenuExpanded -> {
            updateUiState {
                copy(isStartTimeMenuExpanded = !state.value.isStartTimeMenuExpanded)
            }
        }

        is ReminderContract.Event.ChangeEditMessageDialogVisibility -> {
            updateUiState {
                copy(showEditMessageDialog = event.visible)
            }
        }

        is ReminderContract.Event.EditMessage -> {
            updateUiState { copy(tempMessage = event.message) }
        }

        ReminderContract.Event.SaveMessage -> {
            saveMessage()
        }

        ReminderContract.Event.ResetTempMessage -> {
            updateUiState { copy(tempMessage = state.value.currentMessage) }
        }

        is ReminderContract.Event.SetIsPlaying -> {
            updateUiState { copy(isPlaying = event.playing) }
        }

        is ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility -> {
            updateUiState { copy(showTurnOnNotificationsDialog = event.visible) }
        }

        ReminderContract.Event.SaveAndApply -> saveAndApply()
        is ReminderContract.Event.SetDisableEnergySavingChecked -> {
            updateUiState {
                copy(disableEnergySavingChecked = event.checked)
            }
        }

        is ReminderContract.Event.SetIsEnergySavingModeActive -> {
            Log.d("REMINDER4", "${event.active} && ${state.value.notificationsEnabled }&& ${state.value.muteDuration.isEmpty()}")
            updateUiState {
                copy(
                    showDisableEnergySavingToggle = event.active && notificationsEnabled && muteDuration.isEmpty(),
                    showDisableEnergySavingMessage = event.active && notificationsEnabled,
                    disableEnergySavingChecked = !event.active
                )
            }
        }

        is ReminderContract.Event.ChangeMuteNotificationsDialogVisibility -> {
            updateUiState {
                copy(showMuteNotificationsDialog = event.visible)
            }
        }

        is ReminderContract.Event.MuteNotificationsFor -> {
            muteFor(event.hours)
        }

        ReminderContract.Event.HideDisableEnergySavingMessage -> {
            updateUiState { copy(showDisableEnergySavingMessage = false) }
        }

        is ReminderContract.Event.LogPermissionGranted -> {
            analyticsManager.logPushPermission(event.granted)
        }
    }

    private fun muteFor(hours: Long) {
        viewModelScope.launch {
            val selectedSound = state.value.selectedSound
            val soundUri =
                if (selectedSound?.uri != null && selectedSound.uri.isNotEmpty()) selectedSound.uri else if (selectedSound?.resId != null) selectedSound.resId.toString() else ""
            sharedPreferencesRepository.saveMuteNotificationsDuration(hours.toString())
            state.value.currentAppSettings?.let {
                with(it) {
                    reminderRepository.rescheduleNotificationAfterHours(
                        hours,
                        notificationsStart,
                        notificationsEnd,
                        notificationsIntervalMillis,
                        customNotificationMessage,
                        soundUri
                    )

                }
            }

        }
        getData()
    }

    private fun getData() {
        viewModelScope.launch(Dispatchers.IO) {
            val appSettings = databaseRepository.getAppSettings()
            if (appSettings == null) {
                databaseRepository.addAppSettings(
                    AppSettings(
                        id = 1,
                        notificationsEnabled = false,
                        notificationsIntervalMillis = 3600000L,
                        notificationsStart = "08:00",
                        notificationsEnd = "22:00",
                        customNotificationMessage = "It’s time to drink water",
                        selectedSoundJson = "",
                        customSoundsJsonList = ""
                    )
                )
            }
            val selectedSound = databaseRepository.getSound() ?: Sound("Default")
            val gson = Gson()
            val soundJson = gson.toJson(selectedSound)
            val user = databaseRepository.getUser()

            val isPro = user?.let {
                it.subscriptionType == SubscriptionType.PAID
            }
            val muteDuration = sharedPreferencesRepository.getMuteNotificationsDuration()
            val muteDurationFormatted = when (muteDuration) {
                "72" -> {
                    "3 days"
                }

                "" -> ""
                else -> {
                    "$muteDuration hours"
                }
            }
            updateUiState {
                copy(
                    currentAppSettings = appSettings?.copy(selectedSoundJson = soundJson),
                    isProUser = isPro ?: false,
                    currentMessage = if (appSettings?.customNotificationMessage != null && appSettings.customNotificationMessage.isNotEmpty()) appSettings.customNotificationMessage else "It’s time to drink water",
                    tempMessage = if (appSettings?.customNotificationMessage != null && appSettings.customNotificationMessage.isNotEmpty()) appSettings.customNotificationMessage else "It’s time to drink water",
                    notificationsEnabled = appSettings?.notificationsEnabled ?: true,
                    selectedStartTime = if (appSettings?.notificationsStart != null && appSettings.notificationsStart.isNotEmpty()) {
                        if (appSettings.notificationsStart.length <= 5 && user?.timeFormat == TimeFormat.TWELVE.name) {
                            UnitConverter.convertTimeFormat(appSettings.notificationsStart)
                        } else appSettings.notificationsStart
                    } else {
                        if (user?.timeFormat == TimeFormat.TWELVE.name) {
                            Log.e("TIME_FORMAT", user.timeFormat.toString())
                            UnitConverter.convertTimeFormat("08:00")
                        } else "08:00"

                    },
                    selectedEndTime = if (appSettings?.notificationsEnd != null && appSettings.notificationsEnd.isNotEmpty()) {
                        if (appSettings.notificationsEnd.length <= 5 && user?.timeFormat == TimeFormat.TWELVE.name) {
                            UnitConverter.convertTimeFormat(appSettings.notificationsEnd)
                        } else appSettings.notificationsEnd
                    } else {
                        if (user?.timeFormat == TimeFormat.TWELVE.name) {
                            UnitConverter.convertTimeFormat("22:00")
                        } else "22:00"
                    },
                    selectedInterval = appSettings?.notificationsIntervalMillis?.let {
                        millisToHours(
                            it
                        )
                    } ?: 3600000f,
                    selectedSound = selectedSound,
                    timeFormat = try {
                        TimeFormat.valueOf(
                            user?.timeFormat ?: TimeFormat.TWENTY_FOUR.name
                        )
                    } catch (e: Exception) {
                        TimeFormat.TWENTY_FOUR
                    },
                    muteDuration = muteDurationFormatted
                )
            }
            Log.d("REMINDER2", muteDuration.toString())

            if (muteDuration.isNotEmpty()) {
                updateUiState { copy(showDisableEnergySavingToggle = false) }
            }
        }
    }

    private fun saveMessage() {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                updateUiState {
                    copy(
                        currentMessage = state.value.tempMessage,
                        currentAppSettings = state.value.currentAppSettings?.copy(
                            customNotificationMessage = state.value.tempMessage
                        )
                    )
                }
            }

            state.value.currentAppSettings?.let { databaseRepository.addAppSettings(it) }
            //getData()
            resetNotifications()
        }
    }

    private fun enableNotifications(enabled: Boolean) {
        Log.d("NEED_TO_ENABLE3", "fun enableNotifications(enabled: Boolean): $enabled")

        updateUiState { copy(notificationsEnabled = enabled) }
        viewModelScope.launch(Dispatchers.IO) {
            val appSettings = databaseRepository.getAppSettings()
            appSettings?.let {
                databaseRepository.addAppSettings(it.copy(notificationsEnabled = enabled))
            }

            if (enabled) {
                val notification = databaseRepository.getAllNotifications()
                    .firstOrNull { it.notificationTypeName == NotificationType.NotificationsDisabled.name }
                Log.e("ENABLE_NOTIFICATIONS", notification.toString() + "\n")
                notification?.let {
                    databaseRepository.deleteNotification(it)
                }
                resetNotifications()
            } else {
                val notification = databaseRepository.getAllNotifications()
                    .firstOrNull { it.notificationTypeName == NotificationType.NotificationsDisabled.name }
                if (notification == null) {
                    databaseRepository.addNotification(
                        Notification(
                            0,
                            resources.getString(R.string.notifications_text_turn_on_notifications),
                            NotificationType.NotificationsDisabled.name,
                            LocalDateTime.now().format(formatter),
                            false
                        )
                    )
                }
                reminderRepository.cancelNotifications()
            }
            getData()
        }
    }

    private fun resetNotifications() {
        reminderRepository.cancelNotifications()
        val selectedSound = state.value.selectedSound
        val soundUri =
            if (selectedSound?.uri != null && selectedSound.uri.isNotEmpty()) selectedSound.uri else if (selectedSound?.resId != null) selectedSound.resId.toString() else ""
        state.value.currentAppSettings?.let {

            with(it) {
                if (notificationsStart.isNotEmpty() && notificationsEnd.isNotEmpty() && notificationsIntervalMillis != 0L) {
                    reminderRepository.scheduleNotifications(
                        startTime = notificationsStart,
                        endTime = notificationsEnd,
                        intervalMillis = notificationsIntervalMillis,
                        customMessage = customNotificationMessage,
                        soundUri = soundUri,
                    )
                }
            }
        }
    }

    private fun saveAndApply() {
        viewModelScope.launch(Dispatchers.IO) {
            state.value.currentAppSettings?.let { databaseRepository.addAppSettings(it) }
            state.value.currentAppSettings?.let { databaseRepository.addAppSettings(it) }
            state.value.currentAppSettings?.let { databaseRepository.addAppSettings(it) }
            updateUiState {
                copy(saveBtnEnabled = false)
            }
            resetNotifications()
        }
    }

    private fun saveStartTime(time: String) {
        val formattedTime = if (time.contains("AM") || time.contains("PM")) {
            UnitConverter.convertTimeFormat(time)
        } else time
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                updateUiState {
                    copy(
                        selectedStartTime = time,
                        currentAppSettings = state.value.currentAppSettings?.copy(notificationsStart = formattedTime),
                        saveBtnEnabled = true
                    )
                }
            }

        }
    }

    private fun saveEndTime(time: String) {
        val formattedTime = if (time.contains("AM") || time.contains("PM")) {
            UnitConverter.convertTimeFormat(time)
        } else time
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                updateUiState {
                    copy(
                        selectedEndTime = time,
                        currentAppSettings = state.value.currentAppSettings?.copy(notificationsEnd = formattedTime),
                        saveBtnEnabled = true
                    )
                }
            }
        }
    }

    private fun saveInterval(interval: Float) {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                updateUiState {
                    copy(
                        selectedInterval = interval,
                        currentAppSettings = state.value.currentAppSettings?.copy(
                            notificationsIntervalMillis = hoursToMillis(interval),
                        ),
                        saveBtnEnabled = true
                    )
                }
            }
        }
    }

    private fun hoursToMillis(hours: Float): Long {
        return (hours * 60 * 60 * 1000).toLong()
    }

    private fun millisToHours(millis: Long): Float {
        return millis / (60 * 60 * 1000).toFloat()
    }
}