package com.hydroguru.app.presentation.util

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

fun getWeekRange(date: LocalDateTime): Pair<LocalDateTime, LocalDateTime> {
    val startOfWeek = date.toLocalDate()
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .atStartOfDay()

    val endOfWeek = date.toLocalDate()
        .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        .atTime(LocalTime.MAX)

    return startOfWeek to endOfWeek
}