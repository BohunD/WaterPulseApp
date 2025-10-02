package com.hydroguru.app.presentation.homeScreen.views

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import kotlinx.coroutines.delay
import java.text.BreakIterator
import java.text.StringCharacterIterator
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import kotlin.math.ceil

@Composable
fun CalendarView(
    selectedDate: LocalDateTime,
    modifier: Modifier = Modifier,
    user: User?,
    showDataStoredDeeply: Boolean,
    headerText: String,
    nextButtonEnabled: Boolean,
    dailyGoals: List<DailyGoal>,
    statisticsList: List<Pair<String, Int>>,
    calendarAnimatedText: String?,
    event: (Event) -> Unit,
    onDayClicked: (LocalDate) -> Unit,
    onAboutApp: () -> Unit,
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

    val statisticsMap = statisticsList.associate {
        it.first.toIntOrNull()?.toString()?.padStart(2, '0') to it.second
    }
    val goalsMap = dailyGoals.associateBy { LocalDate.parse(it.date) }

    fun resolveDailyGoalForDate(date: LocalDate): Int {
        return goalsMap[date]?.goal ?: (user?.dailyGoal ?: 1000)
    }

    val hapticHelper = rememberHapticFeedbackHelper()
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .shadow(
                    shape = RoundedCornerShape(24.dp),
                    spotColor = colorResource(R.color.ThemeRelatedContent).copy(0.5f),
                    elevation = 8.dp
                )
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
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
                    .padding(start = 20.dp)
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
            ).substring(0,3) else ""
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
                    .padding(end = 20.dp)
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
            Column(
                modifier = modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {

                if (calendarAnimatedText != null) {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_logo_smile),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.height(54.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Box(modifier = Modifier.weight(1f)) {
                            Icon(
                                painter = painterResource(R.drawable.ic_turn_notifications_pointer),
                                contentDescription = null,
                                tint = colorResource(R.color.PrimaryColorPrimary),
                                modifier = Modifier
                                    .rotate(270f)
                                    .size(25.dp)
                                    .align(Alignment.CenterStart)
                            )
                            AnimatedTypingText(
                                fullText = calendarAnimatedText,
                                textStyle = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(400),
                                    color = colorResource(R.color.white),
                                ),
                                modifier = Modifier
                                    .padding(start = 7.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colorResource(R.color.PrimaryColorPrimary))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(14.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(
                                        colorResource(R.color.white).copy(alpha = 0.2f)
                                    )
                                    .clickable { event(Event.SetCalendarText(null)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_cross),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(17.dp))

                }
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

                                val selectedDay =
                                    firstDayOfMonth.toLocalDate().withDayOfMonth(dayIndex)
                                val goalForDay = resolveDailyGoalForDate(selectedDay)

                                val icon = getCalendarDropIcon(intake, goalForDay)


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
                                        Icon(
                                            painter = painterResource(id = icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                            tint = if (icon == R.drawable.ic_drop_gray) colorResource(
                                                R.color.ThemeRelatedLines
                                            ) else Color.Unspecified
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
        AppTermsPolicyRow(onAboutApp)
    }
}

@Composable
fun AppTermsPolicyRow(
    onAboutApp: () -> Unit,
) {
    Spacer(Modifier.height(16.dp))
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.home_hydro_guru_2025),
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.sf_pro)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,
                letterSpacing = 0.1.sp,
            )
        )

        Text(
            text = stringResource(R.string.home_app_terms_policy),
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.sf_pro)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,
                letterSpacing = 0.1.sp,
                textDecoration = TextDecoration.Underline,
            ),
            modifier = Modifier.clickable(interactionSource = null, indication = null, onClick = {
                onAboutApp()
            })
        )
    }
}

@Composable
fun AnimatedTypingText(
    fullText: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle,
) {
    val breakIterator = remember(fullText) { BreakIterator.getCharacterInstance() }
    var animatedText by remember { mutableStateOf("") }

    LaunchedEffect(fullText) {
        while (true) {
            animatedText = ""
            delay(500)
            breakIterator.text = StringCharacterIterator(fullText)
            var nextIndex = breakIterator.next()
            while (nextIndex != BreakIterator.DONE) {
                animatedText = fullText.substring(0, nextIndex)
                nextIndex = breakIterator.next()
                delay(50)
            }
            delay(1500)
        }
    }

    Text(
        text = animatedText,
        style = textStyle,
        modifier = modifier
    )
}

fun getCalendarDropIcon(intake: Int, dailyGoal: Int): Int {

    val percentage = (intake.toFloat() / dailyGoal * 100).toInt()

    return when {
        percentage >= 100 -> R.drawable.ic_calendar_drop_100
        percentage >= 75 -> R.drawable.ic_calendar_drop_75
        percentage >= 50 -> R.drawable.ic_calendar_drop_50
        percentage >= 25 -> R.drawable.ic_calendar_drop_25
        percentage > 0 -> R.drawable.ic_calendar_drop_10
        else -> R.drawable.ic_drop_gray
    }
}