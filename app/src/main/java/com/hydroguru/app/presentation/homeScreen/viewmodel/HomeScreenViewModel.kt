package com.hydroguru.app.presentation.homeScreen.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.firebase.auth.AuthCredential
import com.hydroguru.app.R
import com.hydroguru.app.data.ApplicationResources
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.analytics.RemoteConfigManager
import com.hydroguru.app.data.healthconnect.GOAL_REASON_ADD
import com.hydroguru.app.data.healthconnect.HealthConnectUtils
import com.hydroguru.app.data.notification.NotificationScheduler
import com.hydroguru.app.data.notification.NotificationType
import com.hydroguru.app.domain.models.AdScreenLocation
import com.hydroguru.app.domain.models.Challenge
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.HealthConnectDataType
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.TimeFormat
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.UserType
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.domain.repository.AuthenticationRepository
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.RemoteConfigRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.common.formatNumberWithSpaces
import com.hydroguru.app.presentation.joinPro.SubscriptionManager
import com.hydroguru.app.presentation.util.convertJsonToTipInfoList
import com.hydroguru.app.presentation.util.getWeekRange
import com.hydroguru.app.presentation.widget.HorizontalWidget
import com.hydroguru.app.presentation.widget.VerticalWidget
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale
import javax.inject.Inject

const val DAILY = "Daily"

private const val WEEKLY = "Weekly"

private const val QUARTERLY = "Quarterly"

private const val YEARLY = "Yearly"

private const val ALL = "All"

private const val DAYS_TRIAL = 3


@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val notificationScheduler: NotificationScheduler,
    private val authenticationRepository: AuthenticationRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val analyticsManager: AnalyticsManager,
    private val remoteConfigManager: RemoteConfigManager,
    private val subscriptionManager: SubscriptionManager,
    @ApplicationContext private val context: Context,
    @ApplicationResources private val resources: Resources,
) : ViewModel(),
    UnidirectionalViewModel<HomeScreenContract.State, HomeScreenContract.Event, HomeScreenContract.Effect> by mvi(
        HomeScreenContract.State(),
    ) {

    private val mutex = Mutex()
    private val today = LocalDateTime.now()

    override fun event(event: HomeScreenContract.Event) = when (event) {
        HomeScreenContract.Event.AddWaterIntake -> {
            saveRecord()
        }

        HomeScreenContract.Event.ClickBack -> {
            deleteCurrentSessionIntakes()
        }

        is HomeScreenContract.Event.LockDefaultWaterIntake -> {
            lockDefaultIntake(event.intake)
        }

        HomeScreenContract.Event.GetInfoFromDB -> {
            getInfoFromDB()
        }

        HomeScreenContract.Event.DeleteRecord -> {
            deleteRecord()
        }

        is HomeScreenContract.Event.ShowRecordOptions -> {
            showRecordOptions(event.record)
        }

        HomeScreenContract.Event.HideRecordOptions -> {
            hideRecordOptions()
        }

        HomeScreenContract.Event.ShowNextMonthStatistics -> {
            showNextWeekStatistics()
        }

        HomeScreenContract.Event.ShowPreviousMonthStatistics -> {
            showPreviousWeekStatistics()
        }

        is HomeScreenContract.Event.ChangeDataStoredDeeplyVisibility -> {
            updateUiState { copy(showDataStoredDeeply = event.visible) }
        }

        is HomeScreenContract.Event.GetTotalDrank -> {
            getTotalDrank(event.period)
        }

        is HomeScreenContract.Event.SetFullGoalAchievedVisibility -> {
            updateUiState { copy(showFullGoalAchieved = event.visible) }
        }

        is HomeScreenContract.Event.SetHalfGoalAchievedVisibility -> {
            updateUiState { copy(showHalfGoalAchieved = event.visible) }
        }

        HomeScreenContract.Event.CancelNextReminder -> {
            cancelAndRescheduleReminder()
        }

        is HomeScreenContract.Event.ShowRemoveReminderBottomSheet -> {
            updateUiState { copy(showRemoveReminderBottomSheet = event.visible) }
        }

        HomeScreenContract.Event.UpdateNextReminder -> {
            updateNextReminder()
        }

        is HomeScreenContract.Event.SetAdLoaded -> {
            updateUiState { copy(adLoaded = event.loaded) }
        }

        is HomeScreenContract.Event.OnChangeRewardedAd -> {
            updateUiState { copy(rewardedAd = event.ad) }
        }

        is HomeScreenContract.Event.AddAvailableWeek -> {
            val weeks = state.value.availableWeeks.toMutableList()
            if (!weeks.contains(event.week)) {
                weeks.add(event.week)
                updateUiState {
                    copy(availableWeeks = weeks)
                }
            } else {
            }
        }

        is HomeScreenContract.Event.AddAvailableDrankPeriod -> {
            val periods = state.value.availableDrankPeriods.toMutableList()
            if (!periods.contains(event.period)) {
                periods.add(event.period)
                updateUiState {
                    copy(availableDrankPeriods = periods)
                }
            } else {
            }
        }

        HomeScreenContract.Event.HideNotLoggedInNotification -> {
            hideNotLoggedInNotification()
        }

        is HomeScreenContract.Event.ChangeLoginDialogVisibility -> {
            updateUiState {
                copy(showLoginDialog = event.visible)
            }
        }

        is HomeScreenContract.Event.SignIn -> {
            signIn(event.credential)
        }

        is HomeScreenContract.Event.ChangeTotalDrankBottomSheetVisibility -> {
            updateUiState { copy(showCalculateTotalDrankBottomSheet = event.visible) }
        }

        is HomeScreenContract.Event.ChangeAfterThreeIntakesDialogVisibility -> {
            updateUiState { copy(showAfterThreeIntakesDialog = event.visible) }
        }

        is HomeScreenContract.Event.ChangeAfterTwoIntakesDialogVisibility -> {
            changeAfterTwoIntakesDialogVisibility(event.visible)
        }

        HomeScreenContract.Event.SetDoNotShowAfterTwoIntakesDialog -> {
            sharedPreferencesRepository.saveDoNotShowAfterTwoIntakesDialog()
        }

        HomeScreenContract.Event.SetAfterThreeIntakesAdShown -> {
            updateUiState { copy(afterThreeIntakesAdShown = true) }
        }

        is HomeScreenContract.Event.ChangeSalesDialogVisibility -> {
            changeSalesDialogVisibility(event.visible)
        }

        is HomeScreenContract.Event.ChangeGetMoreInsightsVisibility -> {
            changeGetMoreInsightsVisibility(event.visible)
        }

        is HomeScreenContract.Event.UpdateTip -> {
            updateTip(event.tip)
        }

        is HomeScreenContract.Event.ChangeUnlockTipDialogVisibility -> {
            updateUiState {
                copy(showUnlockTipsDialog = event.visible)
            }
        }

        is HomeScreenContract.Event.SelectTip -> {
            updateUiState {
                copy(selectedTip = event.tip)
            }
        }

        HomeScreenContract.Event.UpdateTipsInfo -> {
            updateTipsInfo()
        }

        is HomeScreenContract.Event.ChangeChallengeDialogVisibility -> {
            updateUiState {
                copy(showChallengeDialog = event.visible)
            }
        }

        HomeScreenContract.Event.StartChallenge -> {
            startChallenge()
        }

        is HomeScreenContract.Event.SelectChallenge -> {
            updateUiState {
                copy(selectedChallenge = event.challenge)
            }
        }

        is HomeScreenContract.Event.ChangeChallengeFinishedDialogVisibility -> {
            updateUiState { copy(showChallengeFinishedDialog = event.visible) }
        }

        HomeScreenContract.Event.EnableNotifications -> {
            enableNotifications()
        }

        is HomeScreenContract.Event.ChangeRateUsDialogVisibility -> {
            updateUiState {
                copy(showRateUsDialog = event.visible)
            }
            if (event.rated)
                sharedPreferencesRepository.saveUserRatedUs(true)
            else {
            }
        }

        is HomeScreenContract.Event.SelectRating -> {
            updateUiState {
                copy(selectedRating = event.rating)
            }
        }

        is HomeScreenContract.Event.LogShareAnalytics -> {
            analyticsManager.logShareClick(event.place)
        }

        is HomeScreenContract.Event.LogUnlockTipAnalytics -> {
            analyticsManager.logTipUnlock(event.id.toString())
        }

        is HomeScreenContract.Event.LogViewTipAnalytics -> {
            analyticsManager.logTipClick(event.id.toString())
        }

        is HomeScreenContract.Event.SetLoginSource -> {
            updateUiState {
                copy(loginSource = event.source)
            }
        }

        is HomeScreenContract.Event.SelectTab -> {
            updateUiState {
                copy(selectedTab = event.tab)
            }
        }

        is HomeScreenContract.Event.ChangeIntakeAddedToastVisibility -> {
            updateUiState {
                copy(showIntakeAddedToast = event.visible)
            }
        }

        is HomeScreenContract.Event.SetCalendarText -> {
            updateUiState {
                copy(calendarAnimatedText = event.text)
            }
        }

        HomeScreenContract.Event.HideNotLoggedInDialog -> {
            updateUiState {
                copy(showNotLoggedInNotification = false)
            }
        }

        HomeScreenContract.Event.HideGuide -> {
            sharedPreferencesRepository.saveUserViewedMainScreen()
        }

        is HomeScreenContract.Event.InsertDailyGoalForDate -> {
            insertDailyGoalForDate(event.goal, event.date)
        }

        HomeScreenContract.Event.ForceProUser -> forceProUser()
        HomeScreenContract.Event.HideSetupHealthConnect -> {
            updateUiState {
                copy(showSetupHealthConnect = false)
            }
        }
    }

    private fun insertDailyGoalForDate(goal: Int, date: LocalDate) {
        viewModelScope.launch {
            databaseRepository.insertDailyGoal(
                DailyGoal(
                    date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                    goal = goal,
                    updatedAt = LocalDateTime.of(date, LocalTime.now())
                        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                )
            )
        }
    }

    private fun enableNotifications() {
        viewModelScope.launch(Dispatchers.IO) {
            val appSettings = databaseRepository.getAppSettings()
            appSettings?.let {
                databaseRepository.updateAppSettings(it.copy(notificationsEnabled = true))
            }
        }
    }

    private fun updateTipsInfo() {
        viewModelScope.launch {
            getTipsInfo()
        }
    }

    private fun changeAfterTwoIntakesDialogVisibility(visible: Boolean) {
        val doNotShow = sharedPreferencesRepository.getDoNotShowAfterTwoIntakesDialog()
        if (!doNotShow && visible) {
            updateUiState { copy(showAfterTwoIntakesDialog = true) }
        } else {
            updateUiState { copy(showAfterTwoIntakesDialog = false) }
        }
    }


    init {
        updateDefaultIntake()
        updateUiState { copy(currentStatisticsDay = LocalDateTime.now()) }
        getTotalDrank(DAILY)
        getInfoFromRemoteConfig()
    }

    private fun getInfoFromRemoteConfig() {
        val adsShowLocations = remoteConfigManager.getAdsShowLocations()
        updateUiState {
            copy(
                showWeekStatisticsAd = adsShowLocations.contains(AdScreenLocation.WeekStatisticsSection.key),
                showTotalDrankAd = adsShowLocations.contains(AdScreenLocation.TotalDrankSection.key),
                showWaterLimitDialogAd = adsShowLocations.contains(AdScreenLocation.WaterLimitDialog.key),
                showUnlockTipDialogAd = adsShowLocations.contains(AdScreenLocation.UnlockTipDialog.key),
                intakesLimitPerSession = remoteConfigManager.getLockWaterAddPerSession(),
                getProDialogButtonText = if (remoteConfigManager.isPromoDialogWithBuy()) "Start 3 days free trial" else "Get Pro"
            )
        }

    }

    private fun updateTip(tip: TipInfo) {
        viewModelScope.launch {
            databaseRepository.updateTip(tip)
        }
    }

    private fun changeGetMoreInsightsVisibility(visible: Boolean) {
        if (visible) {
            val date = dateTimeFormatter.format(today)
            sharedPreferencesRepository.saveGetMoreInsightsShownDate(date)
        }
        updateUiState {
            copy(
                showGetMoreInsights = visible
            )
        }
    }

    private fun changeSalesDialogVisibility(visible: Boolean) {

        val date = dateTimeFormatter.format(today)
        if (visible) {
            val dateFromPrefsStr = sharedPreferencesRepository.getSalesDialogShownDate()
            val installDateStr = try {
                sharedPreferencesRepository.getInstallDateTime()
            } catch (e: Exception) {
                null
            }
            val installDate = try {
                LocalDateTime.parse(installDateStr, dateTimeFormatter)
            } catch (e: Exception) {
                null
            }
            if (dateFromPrefsStr.isEmpty() && installDate != null && LocalDateTime.now()
                    .isAfter(installDate.plusDays(1))
            ) {
                sharedPreferencesRepository.saveSalesDialogShownDate(date)
                updateUiState {
                    copy(showSalesDialog = true)
                }
            } else {
                if (dateFromPrefsStr.isNotEmpty()) {
                    val dateFromPrefs = try {
                        LocalDateTime.parse(dateFromPrefsStr, dateTimeFormatter)
                    } catch (e: Exception) {
                        null
                    }
                    if (dateFromPrefs != null && !(dateFromPrefs.month == today.month
                                && dateFromPrefs.dayOfMonth == today.dayOfMonth)
                        && installDate != null
                        && LocalDateTime.now().isAfter(installDate.plusDays(1))
                    ) {
                        sharedPreferencesRepository.saveSalesDialogShownDate(date)
                        updateUiState {
                            copy(showSalesDialog = true)
                        }
                    } else {
                        updateUiState {
                            copy(showSalesDialog = false)
                        }
                    }
                }
            }
        } else {
            updateUiState {
                copy(showSalesDialog = false)
            }
        }

    }

    private fun startChallenge() {
        viewModelScope.launch {
            val user = databaseRepository.getUser()
            state.value.selectedChallenge?.let { challenge ->
                user?.copy(currentChallenge = challenge)
                    ?.let {
                        databaseRepository.updateUser(user = it)
                    }
                if (firebaseDatabaseRepository.isUserLoggedIn()) {
                    val firebaseUser = firebaseDatabaseRepository.getUserInfo()
                    firebaseUser?.copy(
                        currentChallenge = challenge
                    )
                        ?.let {
                            firebaseDatabaseRepository.updateUser(it)
                        }
                }
            }

            sharedPreferencesRepository.saveChallengeFinishedDialogShowed(false)
            checkChallenge()

        }
    }

    private fun stopChallenge() {
        viewModelScope.launch {
            val user = databaseRepository.getUser()
            val currentChallenge = user?.currentChallenge
            currentChallenge?.let {
                databaseRepository.updateUser(
                    user = user.copy(
                        currentChallenge = currentChallenge.copy(
                            startDateTime = null
                        )
                    )
                )
            }
            if (firebaseDatabaseRepository.isUserLoggedIn()) {
                val firebaseUser = firebaseDatabaseRepository.getUserInfo()
                currentChallenge?.copy()?.let { challenge ->
                    firebaseUser?.copy(
                        currentChallenge = challenge.copy(startDateTime = null)
                    )?.let {
                        firebaseDatabaseRepository.updateUser(it)
                    }
                }
            }
            updateUiState {
                copy(
                    challengeIsActive = false,
                    challengeTargetDays = 0,
                    daysOfChallenge = 0
                )
            }
        }
    }

    private fun checkChallenge() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentChallenge = databaseRepository.getUser()?.currentChallenge
            val challengeStartStr = currentChallenge?.startDateTime

            if (!challengeStartStr.isNullOrEmpty()) {
                val challengeStart = LocalDateTime.parse(challengeStartStr, dateTimeFormatter)
                if (challengeStart.isBefore(LocalDateTime.now()) || challengeStart.isEqual(
                        LocalDateTime.now()
                    )
                ) {
                    var validDaysCount = 0
                    val daysDifference = ChronoUnit.DAYS.between(challengeStart, today).toInt()

                    val yesterdayRecords = databaseRepository.getRecordsForDay(today.minusDays(1))
                    val dayBeforeYesterdayRecords =
                        databaseRepository.getRecordsForDay(today.minusDays(2))

                    if (yesterdayRecords.size < 3 && dayBeforeYesterdayRecords.size < 3 && daysDifference >= 2) {
                        stopChallenge()
                        return@launch
                    }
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
                            daysOfChallenge = validDaysCount,
                            challengeTargetDays = currentChallenge.durationDays ?: 0,
                            challengeIsActive = true
                        )
                    }

                    if (validDaysCount >= currentChallenge.durationDays!! && !state.value.challengeCompleted) {
                        completeChallenge()
                        updateUiState { copy(challengeCompleted = true) }
                    }

                }
            } else {
                updateUiState {
                    copy(
                        daysOfChallenge = 0,
                        challengeTargetDays = 0,
                        challengeIsActive = false,
                    )
                }
                val user = databaseRepository.getUser()
                if (user?.currentChallenge?.startDateTime != null && user.currentChallenge.durationDays != null && user.currentChallenge?.rewardProDays != null && user?.currentChallenge?.finishDateTime != null) {
                    user?.copy(
                        currentChallenge = Challenge(null, null, null, null),
                    )?.let {
                        databaseRepository.updateUser(
                            user = it
                        )
                    }
                }
                if (firebaseDatabaseRepository.isUserLoggedIn()) {
                    val firebaseUser = firebaseDatabaseRepository.getUserInfo()
                    firebaseUser?.let {
                        firebaseDatabaseRepository.updateUser(
                            it.copy(
                                currentChallenge = Challenge(null, null, null, null),
                            )
                        )
                    }
                }
            }

        }
    }

    private suspend fun completeChallenge() {
        val dialogShowed =
            sharedPreferencesRepository.getChallengeFinishedDialogShowed()
        val user = databaseRepository.getUser()
        val completedChallenges = user?.completedChallenges ?: emptyList()
        val newList = mutableListOf<Challenge>()
        completedChallenges.forEach { newList.add(it) }
        user?.currentChallenge?.let {
            newList.add(
                it.copy(
                    finishDateTime = today.format(
                        dateTimeFormatter
                    )
                )
            )
        }
        updateUiState {
            copy(
                challengeIsActive = false,
                showChallengeFinishedDialog = !dialogShowed,
                finishedChallengeReward = user?.currentChallenge?.rewardProDays
                    ?: user?.completedChallenges?.last()?.rewardProDays ?: 0,
                finishedChallengeDuration = user?.currentChallenge?.durationDays
                    ?: user?.completedChallenges?.last()?.durationDays ?: 0,
            )
        }

        val daysTrial = user?.currentChallenge?.rewardProDays?.toLong() ?: 0L
        val formattedDateTime = today.plusDays(daysTrial).format(dateTimeFormatter)
        sharedPreferencesRepository.saveTrialEndDate(formattedDateTime)

        if (user != null) {
            databaseRepository.updateUser(
                user.copy(
                    subscriptionType = SubscriptionType.PAID,
                    currentChallenge = Challenge(null, null, null, null),
                    completedChallenges = newList
                )
            )
        }
        if (firebaseDatabaseRepository.isUserLoggedIn()) {
            val firebaseUser = firebaseDatabaseRepository.getUserInfo()
            firebaseUser?.let {
                firebaseDatabaseRepository.updateUser(
                    it.copy(
                        currentChallenge = Challenge(null, null, null, null),
                        completedChallenges = newList,
                        subscriptionType = SubscriptionType.PAID
                    )
                )
            }
        }
        getInfoFromDB()
        viewModelScope.launch {
            emitSideEffect(
                HomeScreenContract.Effect.RefreshUserData
            )
        }
    }


    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    private fun hideNotLoggedInNotification() {
        val formattedDateTime = today.format(dateTimeFormatter)
        sharedPreferencesRepository.saveNotLoggedInNotificationHiddenTime(formattedDateTime)
        updateUiState { copy(showNotLoggedInNotification = false) }
    }

    private fun getTotalDrank(period: String) {
        updateUiState { copy(selectedPeriod = period) }

        viewModelScope.launch(Dispatchers.IO) {
            val totalVolume = when (period) {
                DAILY -> getDailyDrank()
                WEEKLY -> getWeeklyDrank()
                QUARTERLY -> getQuarterlyDrank()
                YEARLY -> getYearlyDrank()
                ALL -> getAllDrank()
                else -> 0
            }
            withContext(Dispatchers.IO) {
                updateUiState { copy(totalDrank = totalVolume) }
            }
        }
    }

    private suspend fun getDailyDrank(): Int {
        val records = databaseRepository.getRecordsForDay(today)
        updateUiState {
            copy(totalDrankPeriodInterval = today.format(DateTimeFormatter.ofPattern("dd MMM yyyy")))
        }
        return records.sumOf { it.volume }
    }

    private suspend fun getWeeklyDrank(): Int {
        val (startOfWeek, endOfWeek) = getWeekRange(today)
        val records = databaseRepository.getRecordsForWeek(
            startOfWeek.toString(),
            endOfWeek.plusDays(1).toString()
        )
        updateUiState {
            copy(
                totalDrankPeriodInterval = "${startOfWeek.format(DateTimeFormatter.ofPattern("dd MMM"))} - ${
                    endOfWeek.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy")
                    )
                }"
            )
        }
        return records.sumOf { it.volume }
    }

    private suspend fun getQuarterlyDrank(): Int {
        val quarter = (today.monthValue - 1) / DAYS_TRIAL + 1
        val year = today.year

        val startOfQuarter = LocalDate.of(year, (quarter - 1) * DAYS_TRIAL + 1, 1)
        val endOfQuarter = startOfQuarter.plusMonths(2)
            .withDayOfMonth(startOfQuarter.plusMonths(2).lengthOfMonth())
        updateUiState {
            copy(
                totalDrankPeriodInterval = "${startOfQuarter.format(DateTimeFormatter.ofPattern("dd MMM"))} - ${
                    endOfQuarter.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy")
                    )
                }"
            )
        }
        val records = databaseRepository.getRecordsForQuarter(today)
        return records.sumOf { it.volume }
    }

    private suspend fun getYearlyDrank(): Int {
        val year = today.year
        val startOfYear = LocalDate.of(year, 1, 1)
        val endOfYear = LocalDate.of(year, 12, 31)

        val records = databaseRepository.getRecordsForYear(today)

        updateUiState {
            copy(
                totalDrankPeriodInterval = "${startOfYear.format(DateTimeFormatter.ofPattern("dd MMM"))} - ${
                    endOfYear.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy")
                    )
                }"
            )
        }
        return records.sumOf { it.volume }
    }


    private suspend fun getAllDrank(): Int {
        val records = databaseRepository.getAllRecords()

        if (records.isNullOrEmpty()) {
            updateUiState { copy(totalDrankPeriodInterval = "No data") }
            return 0
        }

        val firstRecordDate = records.minByOrNull { it.dateTime }?.dateTime?.let {
            LocalDate.parse(it, dateTimeFormatter)
        }
        val lastRecordDate = records.maxByOrNull { it.dateTime }?.dateTime?.let {
            LocalDate.parse(it, dateTimeFormatter)
        }

        updateUiState {
            copy(
                totalDrankPeriodInterval = "${firstRecordDate?.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))} - ${
                    lastRecordDate?.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy")
                    )
                }"
            )
        }

        return records.sumOf { it.volume }
    }


    private fun convertMillisToTimeString(millis: Long): String {
        val date = Date(millis)
        val format = if (state.value.userTimeFormat == TimeFormat.TWELVE.name) {
            SimpleDateFormat("hh:mm a", Locale.getDefault())
        } else {
            SimpleDateFormat("HH:mm", Locale.getDefault())

        }
        return format.format(date)
    }

    private fun cancelAndRescheduleReminder(
    ) {
        if (state.value.notificationsEnabled) {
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
                    emitSideEffect(HomeScreenContract.Effect.ShowToast("The next reminder has been canceled. Water intake recorded"))
                }
            }

        }
    }

    private fun getInfoFromDB() {
        checkChallenge()
        viewModelScope.launch(Dispatchers.IO) {
            val isStepsChecked = sharedPreferencesRepository.getFactorEnabled(HealthConnectDataType.STEPS.name)
            val isSleepChecked = sharedPreferencesRepository.getFactorEnabled(HealthConnectDataType.SLEEP.name)
            val isActiveCaloriesChecked = sharedPreferencesRepository.getFactorEnabled(HealthConnectDataType.ACTIVE_CALORIES.name)

            val userDeferred = async(Dispatchers.IO) { databaseRepository.getUser() }
            val dailyGoalDeferred =
                async(Dispatchers.IO) { databaseRepository.getDailyGoalForDate(LocalDate.now()) }
            val dailyGoalsDeferred = async(Dispatchers.IO) { databaseRepository.getDailyGoals() }
            val recordsDeferred = async(Dispatchers.IO) { databaseRepository.getAllRecords() }
            val trialEndDateStr = sharedPreferencesRepository.getTrialEndDate()
            var userViewedMainScreen = sharedPreferencesRepository.getUserViewedMainScreen()

            try {
                if (!userViewedMainScreen) {
                    val showGuide = remoteConfigRepository.fetchShowGuide()
                    userViewedMainScreen = !showGuide
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }


            updateUiState { copy(userViewedMainScreen = userViewedMainScreen) }

            val appSettings = databaseRepository.getAppSettings()
            val soundUri = appSettings?.selectedSoundJson ?: ""
            notificationScheduler.schedule3DaysStaticNotification(
                LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).plusDays(3)
                    .format(dateTimeFormatter),
                soundUri
            )
            notificationScheduler.schedule30DaysStaticNotification(
                LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).plusDays(30)
                    .format(dateTimeFormatter),
                soundUri
            )
            if (!sharedPreferencesRepository.get7DaysNotificationSent()) {
                notificationScheduler.schedule7DaysStaticNotification(
                    LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).plusDays(3)
                        .format(dateTimeFormatter),
                    soundUri
                )
                sharedPreferencesRepository.save7DaysNotificationSent()
            }
            val getMoreInsightsShownDateStr =
                sharedPreferencesRepository.getGetMoreInsightsShownDate()
            try {
                val user = userDeferred.await()
                var dailyGoalModel = dailyGoalDeferred.await()
                var dailyGoals = dailyGoalsDeferred.await()
                updateUiState {
                    copy(dailyGoals = dailyGoals, currentUser = user)
                }
                if (dailyGoalModel == null && user != null) {
                    databaseRepository.insertAutoDailyGoal()

                    dailyGoalModel = databaseRepository.getDailyGoalForDate(LocalDate.now())
                }
                var dynamicDailyGoal: Int? = dailyGoalModel?.goal
                val goalsReasons = sharedPreferencesRepository.getGoalReasons()
                goalsReasons.forEach {  reason->
                    if(reason.reason == context.getString(HealthConnectDataType.STEPS.displayNameId) && !isStepsChecked){
                        if(dynamicDailyGoal!=null) { if(reason.action == GOAL_REASON_ADD) dynamicDailyGoal-=reason.waterVolume else  dynamicDailyGoal+=reason.waterVolume}
                    }
                    if(reason.reason == context.getString(HealthConnectDataType.ACTIVE_CALORIES.displayNameId) && !isActiveCaloriesChecked){
                        if(dynamicDailyGoal!=null) { if(reason.action == GOAL_REASON_ADD) dynamicDailyGoal-=reason.waterVolume else  dynamicDailyGoal+=reason.waterVolume}
                    }
                    if(reason.reason == context.getString(HealthConnectDataType.SLEEP.displayNameId) && !isSleepChecked){
                        if(dynamicDailyGoal!=null) { if(reason.action == GOAL_REASON_ADD) dynamicDailyGoal-=reason.waterVolume else  dynamicDailyGoal+=reason.waterVolume}
                    }
                }
                val dailyGoal = dynamicDailyGoal ?: user?.dailyGoal ?: 1000
                val allRecords = recordsDeferred.await()
                try {
                    if (!allRecords.isNullOrEmpty()) {
                        val firstRecordDate =
                            LocalDate.parse(allRecords.sortedBy {
                                LocalDate.parse(
                                    it.dateTime,
                                    dateTimeFormatter
                                )
                            }
                                .first().dateTime, dateTimeFormatter)
                        if (firstRecordDate.isAfter(LocalDate.now().minusDays(3))) {
                            updateUiState {
                                copy(
                                    calendarAnimatedText =
                                        resources.getString(R.string.home_animated_text)
                                )
                            }
                        }

                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                if (state.value.currentSessionSavedIntakes.isNotEmpty() && allRecords != null && allRecords.size % 5 == 0 && !sharedPreferencesRepository.getUserRatedUs()) {
                    updateUiState { copy(showRateUsDialog = true) }
                }
                if (user != null) {
                    if (user.username.isNotEmpty()) {
                        updateUiState {
                            copy(username = user.username)
                        }
                    }
                    if (user.waterMeasure.isNotEmpty()) {
                        updateUiState {
                            copy(
                                waterMeasure = try {
                                    WaterMeasure.valueOf(user.waterMeasure)
                                } catch (e: Exception) {
                                    WaterMeasure.LITERS
                                }
                            )
                        }
                    }
                    if (user.timeFormat.isNotEmpty()) {
                        updateUiState {
                            copy(userTimeFormat = user.timeFormat)
                        }
                    }

                }
                val todayRecords = allRecords?.filter { record ->
                    try {
                        val recordDate = LocalDateTime.parse(record.dateTime, dateTimeFormatter)
                        recordDate.year == today.year &&
                                recordDate.month == today.month &&
                                recordDate.dayOfMonth == today.dayOfMonth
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

                val currentIntake = if (HealthConnectUtils.isHealthConnectEnabled()) {
                    try {
                        (HealthConnectUtils.readCurrentHydration().metricValue.toFloat() * 1000).toInt()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        todayRecords?.sumOf { it.volume } ?: 0
                    }
                } else {
                    todayRecords?.sumOf { it.volume } ?: 0
                }

                var currentPercentage = if (dailyGoal > 0) {
                    currentIntake.toFloat() / dailyGoal.toFloat()
                } else {
                    0f
                }
                val showNotLoggedInNotification = user?.userType == UserType.GUEST && (
                        sharedPreferencesRepository.getNotLoggedInNotificationHiddenTime()
                            .takeIf { it.isNotEmpty() }
                            ?.let { LocalDateTime.parse(it, dateTimeFormatter) }
                            ?.plusDays(1)
                            ?.withHour(0)?.withMinute(0)?.withSecond(0)
                            ?.let { it <= today.withHour(0).withMinute(0).withSecond(0) }
                            ?: true
                        )
                if (currentPercentage >= 1f) {
                    currentPercentage = 1f
                }
                val dbHasRecords = databaseRepository.hasRecords()
                updateUiState {
                    copy(
                        dbHasRecords = dbHasRecords,
                        isProUser = user?.subscriptionType == SubscriptionType.PAID,
                        showNotLoggedInNotification = showNotLoggedInNotification
                    )
                }
                getTipsInfo()

                if (getMoreInsightsShownDateStr.isNotEmpty()) {
                    val getMoreInsightsShownDate =
                        LocalDateTime.parse(getMoreInsightsShownDateStr, dateTimeFormatter)
                    val sevenDaysAgo = LocalDateTime.now().minusDays(7)

                    if (getMoreInsightsShownDate.isBefore(sevenDaysAgo)) {
                        changeGetMoreInsightsVisibility(visible = true)
                    }
                } else {
                    changeGetMoreInsightsVisibility(visible = true)
                }

                if (trialEndDateStr.isNotEmpty() && !subscriptionManager.hasActiveSubscription.value) {
                    val trialEndDate = LocalDateTime.parse(trialEndDateStr, dateTimeFormatter)
                    val userFromDb = databaseRepository.getUser()
                    if (trialEndDate.isAfter(today)) {
                        userFromDb?.let {
                            databaseRepository.updateUser(it.copy(subscriptionType = SubscriptionType.PAID))
                        }
                    } else {
                        userFromDb?.let {
                            databaseRepository.updateUser(it.copy(subscriptionType = SubscriptionType.FREE))
                        }
                        updateUiState {
                            copy(trialAvailable = false)
                        }
                        emitSideEffect(HomeScreenContract.Effect.RefreshUserData)
                    }
                }

                if (todayRecords?.isNotEmpty() == true) {

                    updateUiState {
                        copy(
                            goalIntake = formatNumberWithSpaces(dailyGoal.toString()),
                            currentIntake = formatNumberWithSpaces(currentIntake.toString()),
                            animationPercentage = currentPercentage,
                            backButtonLocked = state.value.currentSessionSavedIntakes.isEmpty(),
                        )
                    }
                } else {
                    updateUiState {
                        copy(
                            goalIntake = dailyGoal.toString(),
                            currentIntake = "0",
                            animationPercentage = 0f,
                        )
                    }
                }
                if (state.value.currentIntake.isNotEmpty() && state.value.goalIntake.isNotEmpty())
                    manageGoalDialogVisibility()
                getRecordsForMonth(today)
                getTotalDrank(state.value.selectedPeriod)
                val notificationsEnabled =
                    databaseRepository.getAppSettings()?.notificationsEnabled == true
                updateUiState { copy(notificationsEnabled = notificationsEnabled) }
                if (notificationsEnabled) {
                    updateNextReminder()
                }

                val records = databaseRepository.getAllRecords()
                val allNotifications = databaseRepository.getAllNotifications()
                val unreadNotificationsNumber = allNotifications.filter { !it.isRead }.size
                updateUiState {
                    copy(
                        unreadNotificationsNumber = unreadNotificationsNumber
                    )
                }
                val twoDaysAgo = LocalDateTime.now().minusDays(2)
                val threeDaysAgo = LocalDateTime.now().minusDays(3)
                val thirtyDaysAgo = LocalDateTime.now().minusDays(30)

                val showYellowAlert = if (!records.isNullOrEmpty()) {
                    val recentRecords = records.filter {
                        val recordDateTime = LocalDateTime.parse(it.dateTime, dateTimeFormatter)
                        recordDateTime.isAfter(twoDaysAgo)
                    }
                    recentRecords.size < 4
                } else false

                val showRedAlert = if (!records.isNullOrEmpty()) {
                    val threeDayRecords = records.filter {
                        val recordDateTime = LocalDateTime.parse(it.dateTime, dateTimeFormatter)
                        recordDateTime.isAfter(threeDaysAgo)
                    }
                    threeDayRecords.isEmpty()
                } else false

                if (showRedAlert && allNotifications
                        .none { it.notificationTypeName == NotificationType.RedAlarm.name }
                ) {
                    databaseRepository.addNotification(
                        Notification(
                            0,
                            text = context.getString(R.string.notifications_drink_water),
                            dateTime = LocalDateTime.now().format(dateTimeFormatter),
                            isRead = false,
                            notificationTypeName = NotificationType.RedAlarm.name
                        )
                    )
                } else if (showYellowAlert && allNotifications
                        .none { it.notificationTypeName == NotificationType.OrangeAlarm.name }
                ) {
                    databaseRepository.addNotification(
                        Notification(
                            0,
                            text = context.getString(R.string.notifications_get_back_on_hydration_game),
                            dateTime = LocalDateTime.now().format(dateTimeFormatter),
                            isRead = false,
                            notificationTypeName = NotificationType.OrangeAlarm.name
                        )
                    )
                }


                if (!isIgnoringBatteryOptimizations(context) && allNotifications
                        .none { it.notificationTypeName == NotificationType.BatterySavingModeActive.name }
                ) {
                    databaseRepository.addNotification(
                        Notification(
                            0,
                            context.getString(R.string.notifications_turn_off_battery_optimization),
                            notificationTypeName = NotificationType.BatterySavingModeActive.name,
                            isRead = false,
                            dateTime = LocalDateTime.now().format(dateTimeFormatter)
                        )
                    )
                } else if (isIgnoringBatteryOptimizations(context)) {
                    val notification =
                        allNotifications.filter { it.notificationTypeName == NotificationType.BatterySavingModeActive.name }
                            .firstOrNull()
                    notification?.let { databaseRepository.deleteNotification(it) }
                }
                if (!isPushNotificationPermissionGranted(context) && allNotifications
                        .none { it.notificationTypeName == NotificationType.NotificationsPermissionGranted.name }
                ) {
                    databaseRepository.addNotification(
                        Notification(
                            0,
                            "You need to allow sending notifications TODO",
                            notificationTypeName = NotificationType.NotificationsPermissionGranted.name,
                            isRead = false,
                            dateTime = LocalDateTime.now().format(dateTimeFormatter)
                        )
                    )
                } else if (isPushNotificationPermissionGranted(context)) {
                    val notification =
                        allNotifications.filter { it.notificationTypeName == NotificationType.NotificationsPermissionGranted.name }
                            .firstOrNull()
                    notification?.let { databaseRepository.deleteNotification(it) }
                }
                if (!areNotificationsEnabled() && allNotifications
                        .none { it.notificationTypeName == NotificationType.NotificationsDisabled.name }
                ) {
                    databaseRepository.addNotification(
                        Notification(
                            0,
                            "Turn on notifications. Stay informed about your hydration schedule and receive essential updates tailored to your needs.",
                            notificationTypeName = NotificationType.NotificationsDisabled.name,
                            isRead = false,
                            dateTime = LocalDateTime.now().format(dateTimeFormatter)
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun getTipsInfo() {
        val tipsJson = remoteConfigRepository.fetchTipsJson()
        if (tipsJson != sharedPreferencesRepository.getTipsJson() || databaseRepository.getAllTips()
                .isEmpty()
        ) {
            sharedPreferencesRepository.saveTipsJson(tipsJson)
            val tips = convertJsonToTipInfoList(tipsJson)
            databaseRepository.clearTips()
            tips.forEachIndexed { index, tipInfo ->
                if (index > 1) {
                    val unlockDateTime =
                        LocalDate.now().plusDays((index - 1).toLong()).atStartOfDay()
                            .format(dateTimeFormatter)
                    databaseRepository.addTip(
                        tipInfo.copy(
                            isLocked = true,
                            unlockDateTime = unlockDateTime
                        )
                    )
                } else {
                    databaseRepository.addTip(tipInfo)
                }
            }
        }
        val tipsFromDb = databaseRepository.getAllTips()

        tipsFromDb.forEach { tip ->
            if (tip.isLocked && tip.unlockDateTime?.isNotEmpty() == true) {
                val unlockDateTime = try {
                    LocalDateTime.parse(tip.unlockDateTime, dateTimeFormatter)
                } catch (e: Exception) {
                    null
                }
                val now = LocalDateTime.now()

                val duration = Duration.between(now, unlockDateTime).abs()

                if (unlockDateTime != null && (LocalDateTime.now()
                        .isAfter(unlockDateTime) || LocalDateTime.now()
                        .isEqual(unlockDateTime) || duration.seconds < 1)
                ) {
                    databaseRepository.updateTip(
                        tip.copy(
                            isLocked = false,
                            isViewed = false,
                        )
                    )
                }
            }
        }
        val updatedTips = databaseRepository.getAllTips()

        val unlockedTips = updatedTips.filter { !it.isLocked }

        val lockedTips = if (state.value.isProUser == true) {
            updatedTips.filter { it.isLocked }.map { it.copy(isLocked = false) }
        } else {
            updatedTips.filter { it.isLocked }.take(2)
        }


        val finalTipsList = (unlockedTips + lockedTips).sortedBy { it.isViewed }


        val appSettings = databaseRepository.getAppSettings()
        val soundUri = appSettings?.selectedSoundJson ?: ""
        val startTime =
            databaseRepository.getAppSettings()?.notificationsStart?.substring(0, 2)?.toInt() ?: 0
        lockedTips.forEach {
            if (it.unlockDateTime != null) {
                notificationScheduler.scheduleTipNotification(
                    startTime,
                    it.unlockDateTime,
                    it,
                    soundUri
                )
            }
        }
        updateUiState {
            copy(tipsList = finalTipsList)
        }
    }


    private fun updateNextReminder() {
        viewModelScope.launch(Dispatchers.IO) {
            val nextReminder = sharedPreferencesRepository.getNextReminder()

            val intervalNotNull =
                databaseRepository.getAppSettings()?.notificationsIntervalMillis != 0L
            val startTimeNotNull =
                databaseRepository.getAppSettings()?.notificationsStart?.isNotEmpty() == true
            val endTimeNotNull =
                databaseRepository.getAppSettings()?.notificationsEnd?.isNotEmpty() == true
            updateUiState {
                copy(
                    nextReminderTime = convertMillisToTimeString(nextReminder),
                    showNextReminder = state.value.notificationsEnabled && intervalNotNull && startTimeNotNull && endTimeNotNull,
                )
            }
        }
    }

    private fun showPreviousWeekStatistics() {
        state.value.currentStatisticsDay?.let { currentDay ->
            val previousMonthDay = currentDay.minusMonths(1)
            getRecordsForMonth(previousMonthDay)
            updateUiState {
                copy(
                    currentStatisticsDay = previousMonthDay,
                    nextMonthBtnEnabled = canShowNextWeekStatistics(previousMonthDay)
                )
            }
        }
    }

    private fun showNextWeekStatistics() {
        state.value.currentStatisticsDay?.let { currentDay ->
            if (!canShowNextWeekStatistics(currentDay)) {
                return
            }
            val nextMonthDay = currentDay.plusMonths(1)
            getRecordsForMonth(nextMonthDay)
            updateUiState {
                copy(
                    currentStatisticsDay = nextMonthDay,
                    nextMonthBtnEnabled = canShowNextWeekStatistics(nextMonthDay)
                )
            }
        }
    }

    private fun canShowNextWeekStatistics(date: LocalDateTime): Boolean {
        val startOfNextWeek = getWeekRange(date.plusDays(7)).first
        val canShow = startOfNextWeek.isBefore(today) || startOfNextWeek.isEqual(today)

        return canShow
    }


    private fun getRecordsForMonth(day: LocalDateTime) {
        val firstDayOfMonth = day.withDayOfMonth(1)
        val lastDayOfMonth = firstDayOfMonth.plusMonths(1).minusDays(1)
        val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
        val formattedMonth = firstDayOfMonth.format(monthFormatter)
        updateUiState {
            copy(
                startAndEndOfMonth = Pair(firstDayOfMonth, lastDayOfMonth),
                currentCalendarMonth = formattedMonth
            )
        }
        var totalVolumeForMonth = 0
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val year = firstDayOfMonth.year.toString()
                val month = firstDayOfMonth.monthValue.toString().padStart(2, '0')
                val records = databaseRepository.getRecordsForMonth(year, month)

                val daysInMonth = lastDayOfMonth.dayOfMonth
                val daysOfMonth = (1..daysInMonth).map { it.toString().padStart(2, '0') }

                val monthlyStatistics = records
                    .groupBy { record ->
                        LocalDateTime.parse(
                            record.dateTime,
                            dateTimeFormatter
                        ).dayOfMonth.toString()
                            .padStart(2, '0')
                    }
                    .map { (day, recordsForDay) ->
                        val totalVolumeForDay = recordsForDay.sumOf { it.volume }
                        totalVolumeForMonth += totalVolumeForDay
                        day to totalVolumeForDay
                    }
                    .toMap()

                val monthStatisticsList: MutableList<Pair<String, Int>> = daysOfMonth.map { day ->
                    day to (monthlyStatistics[day] ?: 0)
                }.toMutableList()

                updateUiState {
                    copy(
                        monthStatisticsList = monthStatisticsList,
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    private fun showRecordOptions(record: Record) {
        updateUiState { copy(showRemoveRecordBottomSheet = true, selectedRecordToDelete = record) }
    }

    private fun hideRecordOptions() {
        updateUiState { copy(showRemoveRecordBottomSheet = false, selectedRecordToDelete = null) }
    }

    private fun deleteCurrentSessionIntakes() {
        viewModelScope.launch(Dispatchers.IO) {
            mutex.withLock {
                if (state.value.currentSessionSavedIntakes.isNotEmpty()) {
                    try {
                        state.value.currentSessionSavedIntakes.removeAt(state.value.currentSessionSavedIntakes.size - 1)
                        databaseRepository.removeLastRecord()
                        getInfoFromDB()
                        if (firebaseDatabaseRepository.isUserLoggedIn()) {
                            firebaseDatabaseRepository.deleteLastRecord()
                        }
                        val horizontalWidgetIntent = Intent(HorizontalWidget.UPDATE_ACTION)
                        LocalBroadcastManager
                            .getInstance(context)
                            .sendBroadcast(horizontalWidgetIntent)
                        val verticalWidgetIntent = Intent(VerticalWidget.UPDATE_ACTION)
                        LocalBroadcastManager
                            .getInstance(context)
                            .sendBroadcast(verticalWidgetIntent)
                    } catch (e: Exception) {
                        Log.e("DELETE_INTAKE", "Error during deletion: ${e.message}")
                    }
                }
                updateUiState {
                    copy(
                        backButtonLocked = state.value.currentSessionSavedIntakes.isEmpty(),
                        showIntakeAddedToast = false
                    )
                }
            }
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
                    val horizontalWidgetIntent = Intent(HorizontalWidget.UPDATE_ACTION)
                    LocalBroadcastManager
                        .getInstance(context)
                        .sendBroadcast(horizontalWidgetIntent)
                    val verticalWidgetIntent = Intent(VerticalWidget.UPDATE_ACTION)
                    LocalBroadcastManager
                        .getInstance(context)
                        .sendBroadcast(verticalWidgetIntent)
                    getInfoFromDB()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun lockDefaultIntake(intake: Int) {
        sharedPreferencesRepository.saveDefaultWaterVolume(intake)
        updateDefaultIntake()
    }

    private fun updateDefaultIntake() {
        try {
            viewModelScope.launch {
                val defaultVolume = sharedPreferencesRepository.getDefaultWaterVolume()
                if (defaultVolume == 0)
                    updateUiState { copy(defaultIntakeVolume = 150) }
                else
                    updateUiState { copy(defaultIntakeVolume = defaultVolume) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun manageGoalDialogVisibility() {
        viewModelScope.launch(Dispatchers.IO) {

            state.value.goalIntake.let {
                val dbContains50 = databaseRepository.getAllNotifications()
                    .filter { it.notificationTypeName == NotificationType.FiftyPercentGoal.name }
                    .any {
                        it.dateTime.substring(0, 10) == LocalDateTime.now()
                            .format(dateTimeFormatter)
                            .substring(0, 10)
                    }
                val dbContains100 = databaseRepository.getAllNotifications()
                    .filter { it.notificationTypeName == NotificationType.OneHundredPercentGoal.name }
                    .any {
                        it.dateTime.substring(0, 10) == LocalDateTime.now()
                            .format(dateTimeFormatter)
                            .substring(0, 10)
                    }

                val todayDate = LocalDate.now().toString()
                if (state.value.showFullGoalAchieved == null) {
                    if ((state.value.currentIntake.replace(" ", "")
                            .toInt() >= (state.value.goalIntake.replace(" ", "")
                            .toInt()) && todayDate != sharedPreferencesRepository.getGoalAchievedDate() && !dbContains100)
                    ) {
                        updateUiState { copy(showFullGoalAchieved = true) }
                        sharedPreferencesRepository.saveGoalAchievedDate(todayDate)
                    } else if ((state.value.currentIntake.replace(" ", "")
                            .toInt() >= (state.value.goalIntake.replace(" ", "")
                            .toInt() / 2) && state.value.showHalfGoalAchieved == null)
                        && todayDate != sharedPreferencesRepository.getHalfGoalAchievedDate()
                        && !dbContains50
                    ) {
                        updateUiState { copy(showHalfGoalAchieved = true) }
                        sharedPreferencesRepository.saveHalfGoalAchievedDate(todayDate)
                    }
                }
            }
        }
    }


    private suspend fun saveRecordToFirebaseDB(record: Record) {

        firebaseDatabaseRepository.saveRecord(
            record
        )
    }


    private fun saveRecord() {
        val intake = state.value.defaultIntakeVolume

        if (intake != 0) {
            if ((state.value.currentSessionSavedIntakes.size >= state.value.intakesLimitPerSession) && !state.value.afterThreeIntakesAdShown && state.value.isProUser == false && state.value.showWaterLimitDialogAd) {
                updateUiState {
                    copy(showAfterThreeIntakesDialog = true, intakeAfterAd = intake)
                }
            } else {
                val now = LocalDateTime.now()
                val formattedDateTime = now.format(dateTimeFormatter)
                if (state.value.currentSessionSavedIntakes.size == 2) {
                    changeAfterTwoIntakesDialogVisibility(true)
                }
                viewModelScope.launch(Dispatchers.IO) {
                    val nextReminderTimeMillis = sharedPreferencesRepository.getNextReminder()
                    updateUiState { copy(showIntakeAddedToast = true) }
                    val currentInterval =
                        databaseRepository.getAppSettings()?.notificationsIntervalMillis
                    val nowDate = LocalDateTime.now()
                    val nowMillis =
                        nowDate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    val cancelRule = currentInterval?.div(4)
                    cancelRule?.let {
                        if (nextReminderTimeMillis - nowMillis <= cancelRule) {
                            cancelAndRescheduleReminder()
                        }
                    }
                    val record = Record(
                        id = 0, volume = intake, dateTime = formattedDateTime
                    )
                    databaseRepository.addRecord(
                        record
                    )
                    val horizontalWidgetIntent = Intent(HorizontalWidget.UPDATE_ACTION)
                    LocalBroadcastManager
                        .getInstance(context)
                        .sendBroadcast(horizontalWidgetIntent)
                    val verticalWidgetIntent = Intent(VerticalWidget.UPDATE_ACTION)
                    LocalBroadcastManager
                        .getInstance(context)
                        .sendBroadcast(verticalWidgetIntent)
                    state.value.currentSessionSavedIntakes.add(intake)
                    getInfoFromDB()
                    val records = databaseRepository.getAllRecords()
                    if (firebaseDatabaseRepository.isUserLoggedIn()) {
                        saveRecordToFirebaseDB(databaseRepository.getLastRecord())
                    }
                    val allNotifications = databaseRepository.getAllNotifications()
                    if (allNotifications.map { it.notificationTypeName == NotificationType.OrangeAlarm.name }
                            .isNotEmpty()
                    ) {
                        val twoDaysAgo = LocalDateTime.now().minusDays(2)
                        val showYellowAlert = if (!records.isNullOrEmpty()) {
                            val recentRecords = records.filter {
                                val recordDateTime =
                                    LocalDateTime.parse(it.dateTime, dateTimeFormatter)
                                recordDateTime.isAfter(twoDaysAgo)
                            }
                            recentRecords.size < 4
                        } else false
                        if (!showYellowAlert) {
                            databaseRepository.getAllNotifications()
                                .firstOrNull { it.notificationTypeName == NotificationType.OrangeAlarm.name }
                                ?.let {
                                    databaseRepository.deleteNotification(it)
                                }
                        }
                    }
                    val todayNotifications = databaseRepository.getAllNotifications().filter {
                        it.dateTime.substring(0, 10) == LocalDateTime.now()
                            .format(dateTimeFormatter).substring(0, 10)
                    }
                    try {
                        databaseRepository.deleteNotification(todayNotifications.last())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    if (databaseRepository.getAllNotifications()
                            .map { it.notificationTypeName == NotificationType.RedAlarm.name }
                            .isNotEmpty()
                    ) {
                        databaseRepository.getAllNotifications()
                            .firstOrNull { it.notificationTypeName == NotificationType.RedAlarm.name }
                            ?.let {
                                databaseRepository.deleteNotification(it)
                            }
                    }

                }
                updateUiState { copy(afterThreeIntakesAdShown = false, intakeAfterAd = 0) }
            }
            checkChallenge()
        }
    }


    private fun signIn(credential: AuthCredential) {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                updateUiState { copy(isLoading = true) }
            }
            try {
                val result = authenticationRepository.signInWithCredential(credential)
                val userEmail = result.getOrNull()?.email
                val creationDateMillis = result.getOrNull()?.metadata?.creationTimestamp.toString()

                if (result.isSuccess) {
                    state.value.loginSource?.let { analyticsManager.logLogin(it) }
                    val userInfo = firebaseDatabaseRepository.getUserInfo()
                    val userExists =
                        (userInfo != null && userInfo.id != "")
                    if (userExists) {
                        syncFirebaseWithLocalDB(userInfo!!)
                    } else {
                        saveUserToDB(creationDateMillis, userEmail)
                        this.cancel()
                    }
                }
                getInfoFromDB()
                Log.e("SIGN_IN", "SUCCESS")

            } catch (e: Exception) {
                Log.e("SIGN_IN_ERROR", e.message.toString())
            } finally {
                updateUiState { copy(showLoginDialog = false, isLoading = false) }
            }
        }
    }

    private suspend fun syncFirebaseWithLocalDB(user: User) {
        try {
            val firebaseRecords = firebaseDatabaseRepository.getRecords()
            firebaseRecords.forEach { record ->
                databaseRepository.addRecord(record)
            }
            if (databaseRepository.getUser()?.subscriptionType == SubscriptionType.PAID) {
                databaseRepository.addUser(user.copy(subscriptionType = SubscriptionType.PAID))
                firebaseDatabaseRepository.updateUser(user.copy(subscriptionType = SubscriptionType.PAID))
            } else
                databaseRepository.addUser(user)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveUserToDB(
        accountCreatedDateTime: String? = null,
        userEmail: String? = null,
    ) {


        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            if (user != null) {
                firebaseDatabaseRepository.saveUserInfo(user)
            } else {
                databaseRepository.addUser(
                    User(
                        id = "1",
                        username = "",
                        photoUrl = "",
                        email = userEmail ?: "",
                        age = 0,
                        weight = 0,
                        userType = UserType.AUTHORIZED,
                        subscriptionType = SubscriptionType.FREE,
                        accountCreatedDateTime = accountCreatedDateTime ?: "",
                        accountUpdatedDateTime = "",
                        currentChallenge = Challenge(null, null, null, null),
                        completedChallenges = listOf()
                    )
                )
            }

            //emitSideEffect(ProfileScreenContract.Effect.GoToRegistration)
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

    suspend fun areNotificationsEnabled(): Boolean {
        return databaseRepository.getAppSettings()?.notificationsEnabled ?: false
    }

    private fun forceProUser() {
        viewModelScope.launch {
            databaseRepository.getUser()?.let { localUser ->
                databaseRepository.updateUser(localUser.copy(subscriptionType = SubscriptionType.PAID))

                if (firebaseDatabaseRepository.isUserLoggedIn()) {
                    firebaseDatabaseRepository.getUserInfo()?.let { remoteUser ->
                        firebaseDatabaseRepository.updateUser(remoteUser.copy(subscriptionType = SubscriptionType.PAID))
                    }
                }

                updateUiState { copy(isProUser = true) }
            }
        }

    }
}