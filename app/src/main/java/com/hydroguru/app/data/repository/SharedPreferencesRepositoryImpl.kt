package com.hydroguru.app.data.repository

import android.content.SharedPreferences
import android.util.Log
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hydroguru.app.data.healthconnect.GoalReason
import com.hydroguru.app.presentation.welcomePage.LanguageModel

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
        private const val CHALLENGE_FINISHED_DIALOG_SHOWED_KEY = "challenge_finished_dialog_showed"
        private const val NOTIFICATIONS_MUTE_DURATION_KEY = "notifications_mute_duration"
        private const val USER_RATED_US_KEY = "user_rated_us"
        private const val INSTALL_DATE_TIME_KEY = "install_date_time"
        private const val WIDGET_VOLUME_KEY = "widget_volume"
        private const val CHALLENGE_NOTIFICATION_SHOWED_DATE = "challenge_notification_showed_date"
        private const val STATIC_3_DAYS_SENT = "STATIC_3_DAYS_SENT"
        private const val USER_VIEWED_MAIN_SCREEN_KEY = "user_viewed_main_screen"
        private const val LANGUAGE_KEY = "language"
        private const val NOTIFICATIONS_RECEIVED_KEY = "notifications_received"
        private const val NOTIFICATIONS_REACTED_KEY = "notifications_reacted"
        private const val GOAL_REASON_KEY = "goal_reasons_json"
        private const val FACTOR_PREFIX = "factor_enabled_"

        private const val APP_THEME_AUTO = -1
        private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }


    override fun saveDefaultWaterVolume(volume: Int) {
        sharedPreferences.edit().putInt(DEFAULT_WATER_VOLUME_KEY, volume).apply()
        Log.d("SAVE_DEFAULT", volume.toString())
    }

    override fun getDefaultWaterVolume(): Int {
        val volume = sharedPreferences.getInt(DEFAULT_WATER_VOLUME_KEY, 150)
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

    override fun saveChallengeFinishedDialogShowed(showed: Boolean) {
        sharedPreferences.edit().putBoolean(CHALLENGE_FINISHED_DIALOG_SHOWED_KEY, showed).apply()
    }

    override fun getChallengeFinishedDialogShowed(): Boolean {
        val showed = sharedPreferences.getBoolean(CHALLENGE_FINISHED_DIALOG_SHOWED_KEY, false)
        return try {
            showed
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    override fun saveMuteNotificationsDuration(duration: String) {
        sharedPreferences.edit().putString(NOTIFICATIONS_MUTE_DURATION_KEY, duration).apply()
    }

    override fun getMuteNotificationsDuration(): String {
        return try {
            val duration = sharedPreferences.getString(NOTIFICATIONS_MUTE_DURATION_KEY, "")
            duration ?: ""
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
            ""
        }
    }

    override fun saveUserRatedUs(rated: Boolean) {
        sharedPreferences.edit().putBoolean(USER_RATED_US_KEY, rated).apply()
    }

    override fun getUserRatedUs(): Boolean {
        return try {
            val rated = sharedPreferences.getBoolean(USER_RATED_US_KEY, false)
            rated
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    override fun saveInstallDateTime(dateTime: String) {
        sharedPreferences.edit().putString(INSTALL_DATE_TIME_KEY, dateTime).apply()
    }

    override fun getInstallDateTime(): String {
        return try {
            val dateTime = sharedPreferences.getString(INSTALL_DATE_TIME_KEY, "")?: ""
            dateTime
        } catch (e: IllegalArgumentException) {
            ""
        }
    }

    override fun saveWidgetVolume(volume: Int) {
        sharedPreferences.edit().putInt(WIDGET_VOLUME_KEY, volume).apply()
    }

    override fun getWidgetVolume(): Int {
        return try {
            val volume = sharedPreferences.getInt(WIDGET_VOLUME_KEY, 250)
            volume
        } catch (e: IllegalArgumentException) {
            250
        }
    }

    override fun saveHydrationChallengeNotificationShowedDate(date: LocalDate) {
        val dateTimeStr = date.format(dateFormatter)
        sharedPreferences.edit().putString(CHALLENGE_NOTIFICATION_SHOWED_DATE, dateTimeStr).apply()
    }

    override fun getHydrationChallengeNotificationShowedDate(): LocalDate? {
        return try {
            val dateTimeStr = sharedPreferences.getString(CHALLENGE_NOTIFICATION_SHOWED_DATE, null)
            dateTimeStr?.let { LocalDate.parse(it, dateFormatter) }
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    override fun clearData() {
        sharedPreferences.edit().clear().apply()
    }

    override fun save7DaysNotificationSent() {
        sharedPreferences.edit().putBoolean(STATIC_3_DAYS_SENT, true).apply()
    }

    override fun get7DaysNotificationSent(): Boolean {
        return try {
           sharedPreferences.getBoolean(STATIC_3_DAYS_SENT, false)
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    override fun saveUserViewedMainScreen() {
        sharedPreferences.edit { putBoolean(USER_VIEWED_MAIN_SCREEN_KEY, true) }
    }

    override fun getUserViewedMainScreen(): Boolean {
        return try {
            sharedPreferences.getBoolean(USER_VIEWED_MAIN_SCREEN_KEY, false)
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    override fun saveLanguage(language: LanguageModel) {
        sharedPreferences.edit { putString(LANGUAGE_KEY, language.name) }
    }

    override fun getLanguage(): LanguageModel {
        return try {
            val savedLanguage = sharedPreferences.getString(LANGUAGE_KEY, "ENGLISH")
            LanguageModel.valueOf(savedLanguage?:"ENGLISH")
        } catch (e: IllegalArgumentException) {
            LanguageModel.ENGLISH
        }
    }

    override fun saveNotificationReceivedTimes() {
        val times = sharedPreferences.getInt(NOTIFICATIONS_RECEIVED_KEY, 0)
        sharedPreferences.edit { putInt(NOTIFICATIONS_RECEIVED_KEY, times+1) }
    }

    override fun getNotificationReceivedTimes(): Int {
        return sharedPreferences.getInt(NOTIFICATIONS_RECEIVED_KEY, 0)
    }

    override fun saveNotificationReactedTimes() {
        val times = sharedPreferences.getInt(NOTIFICATIONS_REACTED_KEY, 0)
        sharedPreferences.edit { putInt(NOTIFICATIONS_REACTED_KEY, times+1) }    }

    override fun getNotificationReactedTimes(): Int {
        return sharedPreferences.getInt(NOTIFICATIONS_REACTED_KEY, 0)
    }

    override fun saveGoalReasons(reasons: List<GoalReason>) {
        val json = Gson().toJson(reasons)
        sharedPreferences.edit { putString(GOAL_REASON_KEY, json) }
    }

    override fun getGoalReasons(): List<GoalReason> {
        val json = sharedPreferences.getString(GOAL_REASON_KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<GoalReason>>() {}.type
        return Gson().fromJson(json, type)
    }

    override fun saveFactorEnabled(factor: String, enabled: Boolean) {
        sharedPreferences.edit { putBoolean("$FACTOR_PREFIX$factor", enabled) }
    }

    override fun getFactorEnabled(factor: String): Boolean {
        return sharedPreferences.getBoolean("$FACTOR_PREFIX$factor", true)
    }
}