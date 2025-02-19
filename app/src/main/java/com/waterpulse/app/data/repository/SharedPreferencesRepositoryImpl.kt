package com.waterpulse.app.data.repository

import android.content.SharedPreferences
import android.util.Log
import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.models.WeightMeasure
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPreferencesRepositoryImpl @Inject constructor(private val sharedPreferences: SharedPreferences) :
    SharedPreferencesRepository {
    companion object {
        private const val DEFAULT_WATER_VOLUME_KEY = "default_water_volume"
        private const val APP_THEME_KEY = "app_theme_key"
        private const val NEXT_REMINDER_KEY = "next_reminder_key"
        private const val IS_PURCHASED_KEY = "is_purchased_key"
        private const val GOAL_ACHIEVED_DATE_KEY = "goal_achieved_key"
        private const val HALF_GOAL_ACHIEVED_DATE_KEY = "half_goal_achieved_key"
        private const val TRIAL_END_DATE_KEY = "trial_end_date_key"
        private const val NOT_LOGGED_IN_NOTIFICATION_HIDDEN_TIME_KEY =
            "not_logged_in_notification_hidden_time_key"
        private const val DO_NOT_SHOW_AFTER_TWO_INTAKES_DIALOG_KEY =
            "do_not_show_after_2_dialogs_key"
        private const val SALES_DIALOG_SHOWN_DATE = "sales_dialog_shown_date"
        private const val GET_MORE_INSIGHTS_SHOWN_DATE_KEY = "get_more_insights_shown_date"
        private const val TIPS_JSON_KEY = "tips_json"
        private const val WELCOME_PAGE_SHOWED_KEY = "welcome_page_showed"
        private const val ONBOARDING_ANSWERS_KEY = "onboarding_answers"
        private const val WATER_MEASURE_KEY = "water_measure"
        private const val WEIGHT_MEASURE_KEY = "weight_measure"
        private const val TIME_FORMAT_KEY = "time_format"


        private const val APP_THEME_AUTO = -1
    }


    override fun saveDefaultWaterVolume(volume: Int) {
        sharedPreferences.edit().putInt(DEFAULT_WATER_VOLUME_KEY, volume).apply()
        Log.d("SAVE_DEFAULT", volume.toString())
    }

    override fun getDefaultWaterVolume(): Int {
        val volume= sharedPreferences.getInt(DEFAULT_WATER_VOLUME_KEY, 150)
        Log.d("GET_DEFAULT", volume.toString())
        return volume
    }

    override fun saveAppTheme(appTheme: Int) {
        sharedPreferences.edit().putInt(APP_THEME_KEY, appTheme).apply()

    }

    override fun getAppTheme(): Int {
        val themeName = sharedPreferences.getInt(APP_THEME_KEY, APP_THEME_AUTO)
        return try {
            themeName
        } catch (e: IllegalArgumentException) {
            APP_THEME_AUTO
        }
    }

    override fun saveNextReminder(reminder: Long) {
        sharedPreferences.edit().putLong(NEXT_REMINDER_KEY, reminder).apply()
        Log.d("SAVE_SHARED", reminder.toString())
    }

    override fun getNextReminder(): Long {
        val reminder = sharedPreferences.getLong(NEXT_REMINDER_KEY, 0)
        return try {
            reminder
        } catch (e: IllegalArgumentException) {
            Log.d("GET_SHARED_CATCh", e.message.toString())
            0
        }
    }

    override fun saveGoalAchievedDate(date: String) {
        sharedPreferences.edit().putString(GOAL_ACHIEVED_DATE_KEY, date).apply()

    }

    override fun getGoalAchievedDate(): String {
        val date = sharedPreferences.getString(GOAL_ACHIEVED_DATE_KEY, "") ?: ""
        return try {
            date
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun saveHalfGoalAchievedDate(date: String) {
        sharedPreferences.edit().putString(HALF_GOAL_ACHIEVED_DATE_KEY, date).apply()
    }

    override fun getHalfGoalAchievedDate(): String {
        val date = sharedPreferences.getString(HALF_GOAL_ACHIEVED_DATE_KEY, "") ?: ""
        return try {
            date
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun setDefaultData() {
        saveDefaultWaterVolume(150)
        saveAppTheme(APP_THEME_AUTO)
    }

    override fun setIsPurchased(purchased: Boolean) {
        sharedPreferences.edit().putBoolean(IS_PURCHASED_KEY, purchased).apply()
    }

    override fun getIsPurchased(): Boolean {
        val isPurchased = sharedPreferences.getBoolean(IS_PURCHASED_KEY, false)
        return try {
            isPurchased
        } catch (e: IllegalArgumentException) {
            Log.d("GET_SHARED_CATCh", e.message.toString())
            false
        }
    }

    override fun saveTrialEndDate(date: String) {
        sharedPreferences.edit().putString(TRIAL_END_DATE_KEY, date).apply()
    }

    override fun getTrialEndDate(): String {
        val trialEndDate = sharedPreferences.getString(TRIAL_END_DATE_KEY, "")
        return try {
            trialEndDate ?: ""
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun saveNotLoggedInNotificationHiddenTime(dateTime: String) {
        sharedPreferences.edit().putString(NOT_LOGGED_IN_NOTIFICATION_HIDDEN_TIME_KEY, dateTime)
            .apply()
    }

    override fun getNotLoggedInNotificationHiddenTime(): String {
        val hiddenTime = sharedPreferences.getString(NOT_LOGGED_IN_NOTIFICATION_HIDDEN_TIME_KEY, "")
        return try {
            hiddenTime ?: ""
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun saveDoNotShowAfterTwoIntakesDialog() {
        sharedPreferences.edit().putBoolean(DO_NOT_SHOW_AFTER_TWO_INTAKES_DIALOG_KEY, true)
            .apply()
    }

    override fun getDoNotShowAfterTwoIntakesDialog(): Boolean {
        val flag = sharedPreferences.getBoolean(DO_NOT_SHOW_AFTER_TWO_INTAKES_DIALOG_KEY, false)
        return try {
            flag
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    override fun saveSalesDialogShownDate(date: String) {
        sharedPreferences.edit().putString(SALES_DIALOG_SHOWN_DATE, date)
            .apply()
    }

    override fun getSalesDialogShownDate(): String {
        val date = sharedPreferences.getString(SALES_DIALOG_SHOWN_DATE, "")
        return try {
            date ?: ""
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun saveGetMoreInsightsShownDate(date: String) {
        sharedPreferences.edit().putString(GET_MORE_INSIGHTS_SHOWN_DATE_KEY, date)
            .apply()
    }

    override fun getGetMoreInsightsShownDate(): String {
        val date = sharedPreferences.getString(GET_MORE_INSIGHTS_SHOWN_DATE_KEY, "")
        return try {
            date ?: ""
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun saveTipsJson(json: String) {
        sharedPreferences.edit().putString(TIPS_JSON_KEY, json)
            .apply()
    }

    override fun getTipsJson(): String {
        val json = sharedPreferences.getString(TIPS_JSON_KEY, "")
        return try {
            json ?: ""
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun setWelcomePageShowed(showed: Boolean) {
        sharedPreferences.edit().putBoolean(WELCOME_PAGE_SHOWED_KEY, showed).apply()
    }

    override fun getWelcomePageShowed(): Boolean {
        val showed = sharedPreferences.getBoolean(WELCOME_PAGE_SHOWED_KEY, false)
        return try {
            showed
        } catch (e: IllegalArgumentException) {
            Log.d("GET_SHARED_CATCh", e.message.toString())
            false
        }
    }

    override fun saveOnboardingAnswersJson(json: String) {
        sharedPreferences.edit().putString(ONBOARDING_ANSWERS_KEY, json)
            .apply()
    }

    override fun getOnboardingAnswersJson(): String {
        val json = sharedPreferences.getString(ONBOARDING_ANSWERS_KEY, "")
        return try {
            json ?: ""
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    /*override fun saveWaterMeasure(waterMeasure: WaterMeasure) {
        sharedPreferences.edit().putString(WATER_MEASURE_KEY, waterMeasure.name).apply()
    }

    override fun getWaterMeasure(): WaterMeasure? {
        return try {
            WaterMeasure.valueOf(
                sharedPreferences.getString(
                    WATER_MEASURE_KEY,
                    null
                )!!
            )
        } catch (e: Exception) {
            null
        }
    }

    override fun saveWeightMeasure(weightMeasure: WeightMeasure) {
        sharedPreferences.edit().putString(WEIGHT_MEASURE_KEY, weightMeasure.name).apply()
    }

    override fun getWeightMeasure(): WeightMeasure? {
        return try {
            WeightMeasure.valueOf(
                sharedPreferences.getString(
                    WEIGHT_MEASURE_KEY,
                    null
                )!!
            )
        } catch (e: Exception) {
            null
        }
    }

    override fun saveTimeFormat(timeFormat: TimeFormat) {
        sharedPreferences.edit().putString(TIME_FORMAT_KEY, timeFormat.name).apply()
    }

    override fun getTimeFormat(): TimeFormat? {
        return try {
            TimeFormat.valueOf(
                sharedPreferences.getString(
                    TIME_FORMAT_KEY,
                    null
                )!!
            )
        } catch (e: Exception) {
            null
        }
    }*/

}