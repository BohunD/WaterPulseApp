package com.hydroguru.app.presentation.statistics.viewmodel

import android.content.Context
import androidx.compose.runtime.Immutable
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure

enum class StatisticsPeriod(val displayNameResId: Int){
    ALL_TIME(R.string.statistic_period_all_time),
    YEAR(R.string.statistic_period_year),
    MONTH(R.string.statistic_period_this_month),
    WEEK(R.string.statistic_period_week)
}

enum class WeekDay(val displayNameResId: Int, val shortNameResId: Int){
    MONDAY(R.string.statistic_weekday_monday, R.string.statistic_weekday_monday_short),
    TUESDAY(R.string.statistic_weekday_tuesday, R.string.statistic_weekday_tuesday_short),
    WEDNESDAY(R.string.statistic_weekday_wednesday, R.string.statistic_weekday_wednesday_short),
    THURSDAY(R.string.statistic_weekday_thursday, R.string.statistic_weekday_thursday_short),
    FRIDAY(R.string.statistic_weekday_friday, R.string.statistic_weekday_friday_short),
    SATURDAY(R.string.statistic_weekday_saturday, R.string.statistic_weekday_saturday_short),
    SUNDAY(R.string.statistic_weekday_sunday, R.string.statistic_weekday_sunday_short),
}

data class WeekdayStatistics(
    var goalAchievedTimes: Int,
    var totalTimes: Int,
)

interface StatisticsContract {

    @Immutable
    data class State(
        val intakeGoal: Int = 0,
        val selectedPeriod: StatisticsPeriod = StatisticsPeriod.ALL_TIME,
        val title: String = "",
        val daysOfIntake: Int = 1,
        val totalIntake: Int = 0,
        val averageIntakePerDayLiters: Float = 0f,
        val topGoalsDay: WeekDay = WeekDay.MONDAY,
        val goalsAchievedToWeekDaysMap: MutableMap<WeekDay, WeekdayStatistics> = mutableMapOf(
            WeekDay.MONDAY to WeekdayStatistics(0,0),
            WeekDay.TUESDAY to WeekdayStatistics(0,0),
            WeekDay.WEDNESDAY to WeekdayStatistics(0,0),
            WeekDay.THURSDAY to WeekdayStatistics(0,0),
            WeekDay.FRIDAY to WeekdayStatistics(0,0),
            WeekDay.SATURDAY to WeekdayStatistics(0,0),
            WeekDay.SUNDAY to WeekdayStatistics(0,0),
        ),
        val intakeByHourMap: Map<Int, Int> = mutableMapOf(
            7 to 0,
            8 to 0,
            9 to 0,
            10 to 0,
            11 to 0,
            12 to 0,
            13 to 0,
            14 to 0,
            15 to 0,
            16 to 0,
            17 to 0,
            18 to 0,
            19 to 0,
            20 to 0,
            21 to 0,
            22 to 0,
            23 to 0,
            0 to 0,
        ),
        val fullyHydratedDays: Int = 100,
        val goalSkippedDays: Int = 200,
        val notificationsReceivedTimes: Int = 0,
        val notificationsReactedTimes: Int = 0,
        val notificationsIgnoredTimes: Int = 0,
        val notificationsReactedPercent: Int = 0,
        val threeDaysFullyHydratedTimes: Int = 0,
        val threeDaysSkippedTimes: Int = 0,
        val currentWaterMeasure: WaterMeasure = WaterMeasure.LITERS
    )

    sealed interface Event{
        data class SelectPeriod(val context: Context, val period: StatisticsPeriod): Event
        data class GetInfo(val context: Context): Event
    }

    sealed interface Effect{

    }
}