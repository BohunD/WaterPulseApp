package com.waterpulse.app.domain.repository

import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.models.WeightMeasure
import java.sql.Time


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

    /*fun saveWaterMeasure(waterMeasure: WaterMeasure)

    fun getWaterMeasure(): WaterMeasure?

    fun saveWeightMeasure(weightMeasure: WeightMeasure)

    fun getWeightMeasure(): WeightMeasure?

    fun saveTimeFormat(timeFormat: TimeFormat)

    fun getTimeFormat(): TimeFormat?*/
}
