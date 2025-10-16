package com.hydroguru.app.presentation.statistics.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.util.getWeekRange
import com.hydroguru.app.ui.mvi.UnidirectionalViewModel
import com.hydroguru.app.ui.mvi.mvi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel(),
    UnidirectionalViewModel<StatisticsContract.State, StatisticsContract.Event, StatisticsContract.Effect> by mvi(
        StatisticsContract.State()
    ) {

    override fun event(event: StatisticsContract.Event) = when (event) {
        is StatisticsContract.Event.SelectPeriod -> selectPeriod(event.context, event.period)
        is StatisticsContract.Event.GetInfo -> getInfo(event.context)
    }

    private fun getInfo(context: Context){
        getUserInfo(context)
    }

    private fun selectPeriod(context: Context, period: StatisticsPeriod) {
        updateUiState {
            copy(selectedPeriod = period)
        }
        getInfoForPeriod(context, period)
    }

    private fun getUserInfo(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val dailyGoal = databaseRepository.getDailyGoalForDate(LocalDate.now())
            val goal = dailyGoal?.goal
            goal?.let {
                updateUiState { copy(intakeGoal = goal) }
                getInfoForPeriod(context)
            }
        }
    }

    private fun getInfoForPeriod(context: Context, period: StatisticsPeriod? = null) {
        viewModelScope.launch(Dispatchers.Default) {
            updateUiState {
                copy(
                    goalsAchievedToWeekDaysMap = mutableMapOf(
                        WeekDay.MONDAY to WeekdayStatistics(0, 0),
                        WeekDay.TUESDAY to WeekdayStatistics(0, 0),
                        WeekDay.WEDNESDAY to WeekdayStatistics(0, 0),
                        WeekDay.THURSDAY to WeekdayStatistics(0, 0),
                        WeekDay.FRIDAY to WeekdayStatistics(0, 0),
                        WeekDay.SATURDAY to WeekdayStatistics(0, 0),
                        WeekDay.SUNDAY to WeekdayStatistics(0, 0),
                    )
                )
            }

            val today = LocalDateTime.now()
            val firstDayOfMonth = today.withDayOfMonth(1)
            val year = firstDayOfMonth.year.toString()
            val month = firstDayOfMonth.monthValue.toString().padStart(2, '0')
            val (startOfWeek, endOfWeek) = getWeekRange(today)

            val selectedPeriod = period ?: state.value.selectedPeriod

            val records = when (selectedPeriod) {
                StatisticsPeriod.ALL_TIME -> databaseRepository.getAllRecords()
                StatisticsPeriod.YEAR -> databaseRepository.getRecordsForYear(date = today)
                StatisticsPeriod.MONTH -> databaseRepository.getRecordsForMonth(year = year, month = month)
                StatisticsPeriod.WEEK -> databaseRepository.getRecordsForWeek(
                    startOfWeek.toString(),
                    endOfWeek.plusDays(1).toString()
                )
            } ?: emptyList()

            val groupedByDay = records.groupBy { it.dateTime.substring(0, 10) }

            val installDateTime = sharedPreferencesRepository.getInstallDateTime()
            val installDate = LocalDateTime.parse(
                installDateTime,
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            ).toLocalDate()
            Log.d("installDate", installDate.toString())

            val todayDate = LocalDate.now()

            val allDates = generateSequence(installDate) { date ->
                if (date.isBefore(todayDate)) date.plusDays(1) else null
            }.toList()

            val fullGroupedByDay = allDates.associate { date ->
                val key = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                key to (groupedByDay[key] ?: emptyList())
            }

            val goalsMap = state.value.goalsAchievedToWeekDaysMap.toMutableMap()

            for ((date, dayRecords) in fullGroupedByDay) {
                val totalForDay = dayRecords.sumOf { it.volume }

                val localDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                val weekDay = when (localDate.dayOfWeek) {
                    java.time.DayOfWeek.MONDAY -> WeekDay.MONDAY
                    java.time.DayOfWeek.TUESDAY -> WeekDay.TUESDAY
                    java.time.DayOfWeek.WEDNESDAY -> WeekDay.WEDNESDAY
                    java.time.DayOfWeek.THURSDAY -> WeekDay.THURSDAY
                    java.time.DayOfWeek.FRIDAY -> WeekDay.FRIDAY
                    java.time.DayOfWeek.SATURDAY -> WeekDay.SATURDAY
                    java.time.DayOfWeek.SUNDAY -> WeekDay.SUNDAY
                }

                val stats = goalsMap[weekDay] ?: WeekdayStatistics(0, 0)
                stats.totalTimes += 1
                if (totalForDay >= state.value.intakeGoal) {
                    stats.goalAchievedTimes += 1
                }
                goalsMap[weekDay] = stats
            }

            val totalDays = fullGroupedByDay.size
            val totalIntake = records.sumOf { it.volume }
            val fullyHydratedDays = fullGroupedByDay.count { it.value.sumOf { r -> r.volume } >= state.value.intakeGoal }
            val goalSkippedDays = totalDays - fullyHydratedDays
            val topGoalsDay = goalsMap.maxByOrNull { it.value.goalAchievedTimes }?.key

            val hoursRange = listOf(7, 9, 12, 15, 18, 21, 0)
            val intakeByHourMap = hoursRange.associateWith { 0 }.toMutableMap()

            for (record in records) {
                val dateTime = LocalDateTime.parse(
                    record.dateTime,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                )
                val hour = dateTime.hour

                if (hour in 7..23 || hour == 0) {
                    val bucket = when {
                        hour in 7..8 -> 6
                        hour in 9..11 -> 9
                        hour in 12..14 -> 12
                        hour in 15..17 -> 15
                        hour in 18..20 -> 18
                        hour in 21..23 -> 21
                        hour == 0 -> 0
                        else -> null
                    }
                    bucket?.let {
                        intakeByHourMap[it] = (intakeByHourMap[it] ?: 0) + record.volume
                    }
                }
            }

            val notificationsReceivedTimes = sharedPreferencesRepository.getNotificationReceivedTimes()
            val notificationsReactedTimes = sharedPreferencesRepository.getNotificationReactedTimes()
            val notificationsIgnoredTimes = notificationsReceivedTimes - notificationsReactedTimes
            val notificationsReactedPercentage = try {
                ((notificationsReactedTimes.toFloat() / notificationsReceivedTimes.toFloat()) * 100).roundToInt()
            } catch (e: Exception) {
                0
            }

            val (threeDaysFullyHydratedTimes, threeDaysSkippedTimes) = calculateThreeDayStreaks(fullGroupedByDay)
            Log.d("DAYS_STR", context.getString(R.string.statistics_days))
            val title = when (period) {
                StatisticsPeriod.ALL_TIME -> {
                    val daysCount = ChronoUnit.DAYS.between(installDate, LocalDate.now()) + 1
                    "$daysCount " + context.getString(R.string.statistics_days)
                }
                StatisticsPeriod.YEAR -> {
                    "${today.year}"
                }
                StatisticsPeriod.MONTH -> {
                    val formatter = DateTimeFormatter.ofPattern("MMMM", Locale.getDefault())
                    today.format(formatter)
                    today.month.getDisplayName(java.time.format.TextStyle.FULL_STANDALONE, Locale.getDefault())
                }
                StatisticsPeriod.WEEK -> {
                    val weekStartFormatter = DateTimeFormatter.ofPattern("d", Locale.getDefault())
                    val weekFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.getDefault())
                    val startFormatted = startOfWeek.format(weekStartFormatter)
                    val endFormatted = endOfWeek.format(weekFormatter)
                    "$startFormatted - $endFormatted"
                }

                null -> {
                    val daysCount = ChronoUnit.DAYS.between(installDate, LocalDate.now()) + 1
                    "$daysCount " + context.getString(R.string.statistics_days)
                }
            }

            val averageIntakePerDayLiters = if (totalDays > 0) {
                (((totalIntake / 1000f) / totalDays) * 10).roundToInt() / 10f
            } else {
                0f
            }

            updateUiState {
                copy(
                    daysOfIntake = totalDays,
                    totalIntake = totalIntake,
                    fullyHydratedDays = fullyHydratedDays,
                    goalSkippedDays = goalSkippedDays,
                    goalsAchievedToWeekDaysMap = goalsMap,
                    topGoalsDay = topGoalsDay ?: WeekDay.MONDAY,
                    intakeByHourMap = intakeByHourMap,
                    notificationsReactedPercent = notificationsReactedPercentage,
                    notificationsReceivedTimes = notificationsReceivedTimes,
                    notificationsIgnoredTimes = notificationsIgnoredTimes,
                    notificationsReactedTimes = notificationsReactedTimes,
                    threeDaysFullyHydratedTimes = threeDaysFullyHydratedTimes,
                    threeDaysSkippedTimes = threeDaysSkippedTimes,
                    title = title,
                    averageIntakePerDayLiters = averageIntakePerDayLiters
                )
            }
        }
    }


    private fun calculateThreeDayStreaks(groupedByDay: Map<String, List<Record>>): Pair<Int, Int> {
        if (groupedByDay.isEmpty()) return 0 to 0

        val daysWithGoal = groupedByDay.mapNotNull { (date, recordsForDay) ->
            val localDate = if (recordsForDay.isNotEmpty()) {
                LocalDateTime.parse(
                    recordsForDay.first().dateTime,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                ).toLocalDate()
            } else {
                LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            }

            val totalForDay = recordsForDay.sumOf { it.volume }

            localDate to (totalForDay >= state.value.intakeGoal)
        }.sortedBy { it.first }

        if (daysWithGoal.size < 3) return 0 to 0

        var threeDaysFullyHydratedTimes = 0
        var threeDaysSkippedTimes = 0

        for (i in 0..daysWithGoal.size - 3) {
            val sub = daysWithGoal.subList(i, i + 3)

            val consecutive = sub[0].first.plusDays(1) == sub[1].first &&
                    sub[1].first.plusDays(1) == sub[2].first

            if (consecutive) {
                if (sub.all { it.second }) {
                    threeDaysFullyHydratedTimes++
                } else if (sub.all { !it.second }) {
                    threeDaysSkippedTimes++
                }
            }
        }

        return threeDaysFullyHydratedTimes to threeDaysSkippedTimes
    }
}