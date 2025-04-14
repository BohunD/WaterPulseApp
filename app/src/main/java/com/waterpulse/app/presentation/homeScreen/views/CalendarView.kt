package com.waterpulse.app.presentation.homeScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.presentation.util.rememberHapticFeedbackHelper
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import kotlin.math.ceil

@Composable
fun CalendarView(
    selectedDate: LocalDateTime,
    modifier: Modifier = Modifier,
    showDataStoredDeeply: Boolean,
    headerText: String,
    nextButtonEnabled: Boolean,
    dailyGoal: String,
    statisticsList: List<Pair<String, Int>>,
    event: (Event) -> Unit,
    onDayClicked: (LocalDate) -> Unit
) {
    val firstDayOfMonth = selectedDate.withDayOfMonth(1)
    val daysInMonth = when (firstDayOfMonth.month) {
        Month.FEBRUARY -> {
            val year = firstDayOfMonth.year
            if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        }
        Month.APRIL, Month.JUNE, Month.SEPTEMBER, Month.NOVEMBER -> 30
        else -> 31
    }
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val weeks = ceil((daysInMonth + firstDayOfWeek) / 7.0).toInt()

    val today = LocalDateTime.now()
    val isToday: (Int) -> Boolean = { day ->
        day == today.dayOfMonth &&
                selectedDate.month == today.month &&
                selectedDate.year == today.year
    }

    val statisticsMap = statisticsList.associate { it.first.toIntOrNull()?.toString()?.padStart(2, '0') to it.second }

    val hapticHelper = rememberHapticFeedbackHelper()
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorResource(R.color.ThemeRelatedMain))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_black),
                contentDescription = null,
                tint = if (showDataStoredDeeply) colorResource(R.color.ThemeRelatedTertiary) else colorResource(
                    R.color.ThemeRelatedContent
                ),
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(
                        color = colorResource(R.color.ThemeRelatedLines),
                        width = 1.dp,
                        shape = CircleShape
                    )
                    .then(
                        if (showDataStoredDeeply) {
                            Modifier
                        } else {
                            Modifier.clickable {
                                hapticHelper.low()
                                event(Event.ShowPreviousMonthStatistics)
                            }
                        }
                    )
                    .padding(2.dp)
                    .padding(6.dp)
            )
            val month = if (headerText.isNotEmpty()) headerText.substring(
                0,
                headerText.indexOf(' ')
            ) else ""
            val year = if (headerText.isNotEmpty()) headerText.substring(
                headerText.indexOf(' '),
                headerText.length
            ) else ""
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$month ",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = year,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    )
                )
            }

            Icon(
                painter = painterResource(R.drawable.ic_arrow_next_gray),
                contentDescription = null,
                tint = if (nextButtonEnabled || showDataStoredDeeply) colorResource(R.color.ThemeRelatedContent) else colorResource(
                    R.color.ThemeRelatedTertiary
                ),
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(
                        color = colorResource(R.color.ThemeRelatedLines),
                        width = 1.dp,
                        shape = CircleShape
                    )
                    .padding(2.dp)
                    .then(
                        if (nextButtonEnabled || showDataStoredDeeply) {
                            Modifier.clickable {
                                hapticHelper.low()
                                event(Event.ShowNextMonthStatistics)
                            }
                        } else Modifier
                    )
                    .padding(6.dp)
            )
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(32.dp)
                    .gradientBackground(
                        colors = listOf(
                            colorResource(R.color.ThemeRelatedLines),
                            colorResource(R.color.transparent),
                        ), angle = 270f
                    )
            )
            Column(
                modifier = modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                repeat(weeks) { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        repeat(7) { dayOfWeek ->
                            val dayIndex = week * 7 + dayOfWeek - firstDayOfWeek + 1
                            if (dayIndex in 1..daysInMonth) {
                                val dayKey = dayIndex.toString().padStart(2, '0')
                                val intake = statisticsMap[dayKey] ?: 0
                                val icon = getCalendarDropIcon(intake, dailyGoal.toIntOrNull() ?: 0)
                                val selectedDay =
                                    firstDayOfMonth.toLocalDate().withDayOfMonth(dayIndex)

                                Box(Modifier.weight(1f)) {
                                    Column(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .border(
                                                color = if (isToday(dayIndex)) colorResource(R.color.PrimaryColorPrimary) else Color.Transparent,
                                                width = 2.dp,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                hapticHelper.low()
                                                onDayClicked(selectedDay)
                                            }
                                            .padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = dayIndex.toString(),
                                            style = TextStyle(
                                                fontSize = 14.sp,
                                                fontFamily = FontFamily(Font(R.font.lato)),
                                                fontWeight = FontWeight(600),
                                                color = colorResource(R.color.ThemeRelatedContent),
                                            )
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Image(
                                            painter = painterResource(id = icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(50.dp))
        }
    }
}

fun getCalendarDropIcon(intake: Int, dailyGoal: Int): Int {

    val percentage = (intake.toFloat() / dailyGoal * 100).toInt()

    return when {
        percentage >= 100 -> R.drawable.ic_calendar_drop_100
        percentage >= 75 -> R.drawable.ic_calendar_drop_75
        percentage >= 50 -> R.drawable.ic_calendar_drop_50
        percentage >= 25 -> R.drawable.ic_calendar_drop_25
        percentage > 0 -> R.drawable.ic_calendar_drop_10
        else -> R.drawable.ic_calendar_drop_0
    }
}