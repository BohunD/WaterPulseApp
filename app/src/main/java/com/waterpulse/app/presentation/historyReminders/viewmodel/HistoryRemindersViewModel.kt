package com.waterpulse.app.presentation.historyReminders.viewmodel

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waterpulse.app.data.analytics.RemoteConfigManager
import com.waterpulse.app.data.notification.NotificationScheduler
import com.waterpulse.app.domain.models.AdScreenLocation
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.repository.DatabaseRepository
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.ui.mvi.UnidirectionalViewModel
import com.waterpulse.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HistoryRemindersViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val notificationScheduler: NotificationScheduler,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val remoteConfigManager: RemoteConfigManager
) : ViewModel(),
    UnidirectionalViewModel<HistoryRemindersContract.State, HistoryRemindersContract.Event, HistoryRemindersContract.Effect> by mvi(
        HistoryRemindersContract.State(),
    ) {
    private val today = LocalDateTime.now()
    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    override fun event(event: HistoryRemindersContract.Event) = when (event) {
        HistoryRemindersContract.Event.CancelNextReminder -> {
            cancelAndRescheduleReminder()
        }

        HistoryRemindersContract.Event.DeleteRecord -> {
            deleteRecord()
        }

        HistoryRemindersContract.Event.HideRecordOptions -> {
            hideRecordOptions()
        }

        is HistoryRemindersContract.Event.ShowRecordOptions -> {
            showRecordOptions(event.record)
        }

        is HistoryRemindersContract.Event.ShowRemoveReminderBottomSheet -> {
            if (state.value.notificationsEnabled) {
                updateUiState { copy(showRemoveReminderBottomSheet = event.visible) }
            } else {
            }
        }

        is HistoryRemindersContract.Event.SetDate -> {
            updateUiState { copy(date = event.date) }
            getInfoFromDB()
        }
    }


    @SuppressLint("NewApi")
    private fun deleteRecord() {
        state.value.selectedRecordToDelete?.let { record ->
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    databaseRepository.removeRecord(record)
                    if (firebaseDatabaseRepository.isUserLoggedIn()) {
                        firebaseDatabaseRepository.deleteRecord(record)
                    }
                    getInfoFromDB()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun showRecordOptions(record: Record) {
        updateUiState { copy(showRemoveRecordBottomSheet = true, selectedRecordToDelete = record) }
    }

    private fun hideRecordOptions() {
        updateUiState { copy(showRemoveRecordBottomSheet = false, selectedRecordToDelete = null) }
    }

    private fun getInfoFromDB() {
        viewModelScope.launch {
            val adsShowLocations = remoteConfigManager.getAdsShowLocations()
            updateUiState { copy(showAd = adsShowLocations.contains(AdScreenLocation.HistoryRemindersScreen.key)) }
            val recordsDeferred = async(Dispatchers.IO) { databaseRepository.getAllRecords() }
            val userDeferred = async(Dispatchers.IO) { databaseRepository.getUser() }
            val notificationsEnabled = databaseRepository.getAppSettings()?.notificationsEnabled
            updateUiState { copy(notificationsEnabled = notificationsEnabled ?: false) }
            if (state.value.date.isNotEmpty()) {
                val localDate = LocalDate.parse(state.value.date)
                try {
                    val allRecords = recordsDeferred.await()
                    val user = userDeferred.await()
                    user?.waterMeasure?.let {
                        updateUiState {
                            copy(
                                waterMeasureName = it
                            )
                        }
                    }
                    if (user?.timeFormat?.isEmpty() == false) {
                        updateUiState {
                            copy(
                                timeFormatName = user.timeFormat
                            )
                        }
                    }
                    val todayRecords = allRecords?.filter { record ->
                        try {
                            val recordDate = LocalDateTime.parse(record.dateTime, dateTimeFormatter)
                            recordDate.year == localDate.year &&
                                    recordDate.month == localDate.month &&
                                    recordDate.dayOfMonth == localDate.dayOfMonth
                        } catch (e: DateTimeParseException) {
                            e.printStackTrace()
                            false
                        }
                    }?.sortedByDescending { record ->
                        LocalDateTime.parse(record.dateTime, dateTimeFormatter)
                    }

                    todayRecords?.let { records ->
                        updateUiState {
                            copy(
                                todayIntakesList = records
                            )
                        }
                    }
                    val nextReminder = sharedPreferencesRepository.getNextReminder()
                    if (nextReminder != 0L) {
                        updateUiState {
                            copy(
                                nextReminderTime = convertMillisToTimeString(
                                    nextReminder
                                )
                            )
                        }
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun cancelAndRescheduleReminder(
    ) {
        viewModelScope.launch {
            val appSettings = databaseRepository.getAppSettings()
            val startTime = appSettings?.notificationsStart ?: ""
            val endTime = appSettings?.notificationsEnd ?: ""
            val interval = appSettings?.notificationsIntervalMillis ?: 0L
            val customMessage = appSettings?.customNotificationMessage ?: ""
            val soundUri = appSettings?.selectedSoundJson ?: ""
            if (interval != 0L && endTime.isNotEmpty() && startTime.isNotEmpty()) {
                notificationScheduler.cancelAndRescheduleNotification(
                    startTime = startTime,
                    endTime = endTime,
                    intervalMillis = interval,
                    customMessage = customMessage,
                    soundUri = soundUri
                )
                updateUiState {
                    copy(
                        nextReminderTime = convertMillisToTimeString(
                            sharedPreferencesRepository.getNextReminder()
                        )
                    )
                }
            }
        }


        getInfoFromDB()
    }


    private fun convertMillisToTimeString(millis: Long): String {
        val date = Date(millis)
        val format =  if(state.value.timeFormatName == TimeFormat.TWELVE.name) {
            SimpleDateFormat("hh:mm a", Locale.getDefault())
        }else{
            SimpleDateFormat("HH:mm", Locale.getDefault())

        }
        return format.format(date)
    }
}
