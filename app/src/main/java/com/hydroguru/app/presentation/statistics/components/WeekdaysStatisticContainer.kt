package com.hydroguru.app.presentation.statistics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.presentation.statistics.LocalStateComposition
import com.hydroguru.app.presentation.statistics.viewmodel.WeekDay
import com.hydroguru.app.presentation.statistics.viewmodel.WeekdayStatistics

@Composable
internal fun ColumnScope.WeekdaysStatisticContainer() {
    val state = LocalStateComposition.current
    state.topGoalsDay.let { topDay ->
        val annotatedText = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Black)) {
                append(stringResource(topDay.displayNameResId))
            }

            append(" ")
            append(stringResource(R.string.statistics_most_hydrated_day_title))
        }
        Text(
            modifier = Modifier.padding(start = 16.dp, end = 32.dp),
            text = annotatedText,
            fontSize = 24.sp,
            color = colorResource(R.color.ThemeRelatedContent),
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(8.dp))

        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = stringResource(
                R.string.statistics_most_hydrated_day_description,
                stringResource(topDay.displayNameResId)
            ),
            lineHeight = 14.sp,
            fontSize = 12.sp,
            color = colorResource(R.color.ThemeRelatedSecondary),
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .shadow(6.dp, RoundedCornerShape(20.dp))
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(color = colorResource(R.color.ThemeRelatedMain))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.goalsAchievedToWeekDaysMap.forEach { weekday ->
                    if (weekday.key == WeekDay.MONDAY || weekday.key == WeekDay.TUESDAY || weekday.key == WeekDay.WEDNESDAY || weekday.key == WeekDay.THURSDAY) {
                        WeekdayItem(modifier = Modifier.weight(1f), weekday.key, weekday.value)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.goalsAchievedToWeekDaysMap.forEach { weekday ->
                    if (weekday.key == WeekDay.FRIDAY || weekday.key == WeekDay.SATURDAY || weekday.key == WeekDay.SUNDAY) {
                        WeekdayItem(modifier = Modifier.weight(1f), weekday.key, weekday.value)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekdayItem(
    modifier: Modifier,
    weekday: WeekDay,
    weekdayStatistics: WeekdayStatistics,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(weekday.shortNameResId),
            color = colorResource(R.color.ThemeRelatedContent),
            fontSize = 14.sp,
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .height(3.dp)
                .fillMaxWidth()
                .clip(CircleShape)
                .background(color = colorResource(R.color.ThemeRelatedLines))
        ) {
            weekdayStatistics.let { stat ->
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .fillMaxWidth(stat.goalAchievedTimes / stat.totalTimes.toFloat())
                        .clip(CircleShape)
                        .background(color = colorResource(R.color.PrimaryColorPrimary))
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = "${weekdayStatistics.goalAchievedTimes} " + stringResource(R.string.statistics_days),
            color = colorResource(R.color.ThemeRelatedSecondary),
            fontSize = 12.sp,
            fontFamily = FontFamily(Font(R.font.nunito_light)),
            fontWeight = FontWeight.Black
        )

    }
}