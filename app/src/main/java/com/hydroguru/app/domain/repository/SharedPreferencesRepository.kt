package com.hydroguru.app.domain.repository

import com.hydroguru.app.data.healthconnect.GoalReason
import com.hydroguru.app.presentation.welcomePage.LanguageModel
import java.time.LocalDate


interface SharedPreferencesRepository {

    fun saveDefaultWaterVolume(volume: Int)

    fun getDefaultWaterVolume(): Int

    fun saveAppTheme(appTheme: Int)

    fun getAppTheme(): Int

    fun saveNextReminder(reminder: Long)

    fun getNextReminder(): Long

    fun saveGoalAchievedDate(date: String)

    fun getGoalAchievedDate(): String

    fun saveHalfGoalAchievedDate(date: String)

    fun getHalfGoalAchievedDate(): String

    fun setDefaultData()

    fun setIsPurchased(purchased: Boolean)

    fun getIsPurchased(): Boolean

    fun saveTrialEndDate(date: String)

    fun getTrialEndDate(): String

    fun saveNotLoggedInNotificationHiddenTime(dateTime: String)

    fun getNotLoggedInNotificationHiddenTime(): String

    fun saveDoNotShowAfterTwoIntakesDialog()

    fun getDoNotShowAfterTwoIntakesDialog(): Boolean

    fun saveSalesDialogShownDate(date: String)

    fun getSalesDialogShownDate(): String

    fun saveGetMoreInsightsShownDate(date: String)

    fun getGetMoreInsightsShownDate(): String

    fun saveTipsJson(json: String)

    fun getTipsJson(): String

    fun setWelcomePageShowed(showed: Boolean)

    fun getWelcomePageShowed(): Boolean

    fun saveOnboardingAnswersJson(json: String)

    fun getOnboardingAnswersJson(): String

    fun saveChallengeFinishedDialogShowed(showed: Boolean)

    fun getChallengeFinishedDialogShowed(): Boolean

    fun saveMuteNotificationsDuration(duration: String)

    fun getMuteNotificationsDuration(): String

    fun saveUserRatedUs(rated: Boolean)

    fun getUserRatedUs(): Boolean

    fun saveInstallDateTime(dateTime: String)

    fun getInstallDateTime(): String

    fun saveWidgetVolume(volume: Int)

    fun getWidgetVolume(): Int

    fun saveHydrationChallengeNotificationShowedDate(date: LocalDate)

    fun getHydrationChallengeNotificationShowedDate(): LocalDate?

    fun clearData()

    fun save7DaysNotificationSent()

    fun get7DaysNotificationSent(): Boolean

    fun saveUserViewedMainScreen()

    fun getUserViewedMainScreen(): Boolean

    fun saveLanguage(language: LanguageModel)

    fun getLanguage(): LanguageModel

    fun saveNotificationReceivedTimes()

    fun getNotificationReceivedTimes(): Int

    fun saveNotificationReactedTimes()

    fun getNotificationReactedTimes(): Int

    fun saveGoalReasons(reasons: List<GoalReason>)

    fun getGoalReasons(): List<GoalReason>

    fun saveFactorEnabled(factor: String, enabled: Boolean)

    fun getFactorEnabled(factor: String): Boolean
}
