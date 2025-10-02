package com.hydroguru.app.presentation.homeScreen.viewmodel

import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.firebase.auth.AuthCredential
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.Challenge
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.models.SharePlace
import com.hydroguru.app.domain.models.TimeFormat
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.WaterMeasure
import java.time.LocalDate
import java.time.LocalDateTime
import javax.annotation.concurrent.Immutable

enum class HomeScreenTab(val iconId: Int, val textId: Int){
    CALENDAR(R.drawable.ic_calendar, R.string.home_tab_calendar),
    HISTORY(R.drawable.ic_tab_history, R.string.home_tab_history),
}

interface HomeScreenContract {
    @Immutable
    data class State (
        val dbHasRecords: Boolean = false,
        val isProUser: Boolean? = null,
        val showNotLoggedInNotification: Boolean = false,
        val showLoginDialog: Boolean = false,
        val currentIntake: String = "",
        val username: String = "",
        val goalIntake: String = "",
        val currentUser: User?=null,
        val dailyGoals: List<DailyGoal> = listOf(),
        val animationPercentage: Float = 0f,
        val defaultIntakeVolume: Int = 150,
        val backButtonLocked: Boolean = true,
        val currentSessionSavedIntakes: MutableList<Int> = mutableListOf(),
        val todayIntakesList: List<Record> = mutableListOf(),
        val selectedRecordToDelete: Record? = null,
        val showRemoveRecordBottomSheet: Boolean = false,
        val showRemoveReminderBottomSheet: Boolean = false,
        val monthStatisticsList: MutableList<Pair<String, Int>> = mutableListOf(),
        val averageWeekVolume: Int = 0,
        val currentStatisticsDay: LocalDateTime? = null,
        val startAndEndOfMonth: Pair<LocalDateTime, LocalDateTime>?=null,
        val nextMonthBtnEnabled: Boolean = false,
        val currentCalendarMonth: String = "",
        val showDataStoredDeeply: Boolean = false,
        val totalDrank: Int = 0,
        val selectedPeriod: String = DAILY,
        val showHalfGoalAchieved: Boolean? = null,
        val showFullGoalAchieved: Boolean? = null,
        val nextReminderTime: String = "",
        val showNextReminder: Boolean = false,
        val notificationsEnabled: Boolean = true,
        val adLoaded: Boolean = false,
        val rewardedAd: RewardedAd?=null,
        val availableWeeks: List<String> = listOf(),
        val availableDrankPeriods: List<String> = listOf("Daily", "Weekly", "Quarterly"),
        val isLoading: Boolean = false,
        val showCalculateTotalDrankBottomSheet: Boolean = false,
        val showAfterTwoIntakesDialog: Boolean = false,
        val showAfterThreeIntakesDialog: Boolean = false,
        val afterThreeIntakesAdShown: Boolean = false,
        val intakeAfterAd: Int = 0,
        val totalDrankPeriodInterval: String = "",
        val showSalesDialog: Boolean = false,
        val trialAvailable: Boolean = true,
        val showGetMoreInsights: Boolean = false,
        val showUnlockTipsDialog: Boolean = false,
        val showChallengeDialog: Boolean = false,
        val challengeIsActive: Boolean = false,
        val selectedTip: TipInfo?=null,
        val tipsList: List<TipInfo> = listOf(),
        val daysOfChallenge: Int = 0,
        val challengeTargetDays: Int = 0,
        val waterMeasure: WaterMeasure = WaterMeasure.LITERS,
        val selectedChallenge: Challenge?=null,
        val showChallengeFinishedDialog: Boolean = false,
        val finishedChallengeDuration: Int = 0,
        val finishedChallengeReward: Int = 0,
        val showRateUsDialog: Boolean = false,
        val selectedRating: Int = 0,
        val userTimeFormat: String = TimeFormat.TWENTY_FOUR.name,
        val loginSource: LoginSource?=null,
        val showWeekStatisticsAd: Boolean = false,
        val showTotalDrankAd: Boolean = false,
        val showWaterLimitDialogAd: Boolean = false,
        val showUnlockTipDialogAd: Boolean = false,
        val intakesLimitPerSession: Int = 3,
        val getProDialogButtonText: String = "Get Pro",
        val selectedTab: HomeScreenTab = HomeScreenTab.CALENDAR,
        val showIntakeAddedToast: Boolean = false,
        val unreadNotificationsNumber: Int = 0,
        val calendarAnimatedText: String?=null,
        val challengeCompleted: Boolean = false,
        val userViewedMainScreen: Boolean = true,
        val showSetupHealthConnect: Boolean = false
    )

    sealed interface Event {
        data object AddWaterIntake : Event
        data class LockDefaultWaterIntake(val intake: Int) : Event
        data class ShowRecordOptions(val record: Record) : Event
        data class ShowRemoveReminderBottomSheet(val visible:Boolean) : Event
        data class GetTotalDrank(val period: String) : Event
        data class SetHalfGoalAchievedVisibility(val visible: Boolean) : Event
        data class SetFullGoalAchievedVisibility(val visible: Boolean) : Event
        data object DeleteRecord : Event
        data object HideRecordOptions : Event
        data object ClickBack : Event
        data object GetInfoFromDB : Event
        data object ShowPreviousMonthStatistics : Event
        data object ShowNextMonthStatistics : Event
        data class ChangeDataStoredDeeplyVisibility(val visible: Boolean) : Event
        data object CancelNextReminder: Event
        data object UpdateNextReminder: Event
        data class SetAdLoaded(val loaded: Boolean): Event
        data class OnChangeRewardedAd(val ad: RewardedAd? ): Event
        data class AddAvailableWeek(val week: String ): Event
        data class AddAvailableDrankPeriod(val period: String ): Event
        data object HideNotLoggedInNotification: Event
        data class ChangeLoginDialogVisibility(val visible:Boolean): Event
        data class SignIn(val credential: AuthCredential): Event
        data class ChangeTotalDrankBottomSheetVisibility(val visible:Boolean): Event
        data class ChangeAfterTwoIntakesDialogVisibility(val visible:Boolean): Event
        data class ChangeAfterThreeIntakesDialogVisibility(val visible:Boolean): Event
        data object SetDoNotShowAfterTwoIntakesDialog: Event
        data object SetAfterThreeIntakesAdShown: Event
        data class ChangeSalesDialogVisibility(val visible: Boolean): Event
        data class ChangeGetMoreInsightsVisibility(val visible: Boolean): Event
        data class UpdateTip(val tip: TipInfo): Event
        data class ChangeUnlockTipDialogVisibility(val visible: Boolean): Event
        data class ChangeChallengeDialogVisibility(val visible: Boolean): Event
        data class SelectTip(val tip: TipInfo): Event
        data object UpdateTipsInfo: Event
        data object StartChallenge: Event
        data class SelectChallenge (val challenge: Challenge): Event
        data class ChangeChallengeFinishedDialogVisibility(val visible: Boolean): Event
        data object EnableNotifications: Event
        data class ChangeRateUsDialogVisibility(val visible: Boolean, val rated: Boolean): Event
        data class SelectRating(val rating: Int): Event
        data class LogShareAnalytics(val place: SharePlace):Event
        data class LogViewTipAnalytics(val id: Int):Event
        data class LogUnlockTipAnalytics(val id: Int):Event
        data class SetLoginSource(val source: LoginSource): Event
        data class SelectTab(val tab: HomeScreenTab): Event
        data class ChangeIntakeAddedToastVisibility(val visible: Boolean): Event
        data class SetCalendarText(val text: String?): Event
        data class InsertDailyGoalForDate(val goal: Int, val date: LocalDate): Event
        data object HideNotLoggedInDialog: Event
        data object HideGuide: Event
        data object ForceProUser: Event
        data object HideSetupHealthConnect: Event
    }

    sealed interface Effect {
        data class ShowToast(val text: String): Effect
        data object RefreshUserData: Effect
    }
}