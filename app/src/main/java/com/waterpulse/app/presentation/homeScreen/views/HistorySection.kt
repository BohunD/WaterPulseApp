package com.waterpulse.app.presentation.homeScreen.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.waterpulse.app.presentation.util.UnitConverter
import com.waterpulse.app.presentation.util.gradientBackground
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Composable
fun HistorySectionWithContent(
    state: HomeScreenContract.State,
    onDotsClicked: (Record) -> Unit,
    onReminderDotsClicked: () -> Unit,
    onShowAllClicked: () -> Unit,
    onTurnOnNotificationsClicked: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(18.dp))


            HistoryReminderRow(
                iconId = R.drawable.ic_alarm_black,
                text = stringResource(R.string.next_reminder),
                time = state.nextReminderTime,
            ) {
                onReminderDotsClicked()
            }
            if (!state.showNextReminder) {
                TurnOnNotificationsMessage(onTurnOnNotificationsClicked)
            }
            state.todayIntakesList.forEachIndexed { index, record ->
                if (index <= 3) {
                    DashedVerticalLine(
                        modifier = Modifier
                            .padding(
                                top = if (!state.showNextReminder && index == 0) 0.dp else 4.dp,
                                bottom = 4.dp,
                                start = 28.dp
                            )
                            .height(14.dp),
                    )
                    val historyText = if (state.waterMeasureName == WaterMeasure.LITERS.name)
                        "+ " + record.volume.toString() + " " + stringResource(R.string.ml)
                    else "+ " + UnitConverter.millilitersToOunces(record.volume).toString() + " " + stringResource(R.string.oz)

                    HistoryReminderRow(
                        iconId = R.drawable.ic_drop,
                        text = historyText,
                        time = formatTo12HourTime(record.dateTime)
                    ) {
                        onDotsClicked(record)
                    }
                } else if (index <= 4) {
                    DashedVerticalLine()
                    HistoryReminderRow(
                        iconId = R.drawable.ic_drop,
                        text = "+ ${record.volume} ml",
                        time = formatTo12HourTime(record.dateTime)
                    ) {
                        onDotsClicked(record)
                    }
                }
            }
            Spacer(modifier = Modifier.height(if (state.todayIntakesList.size > 3) 8.dp else 18.dp))
        }
        if (state.todayIntakesList.size > 3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .gradientBackground(
                        colors = listOf(
                            Color.Transparent,
                            colorResource(R.color.ThemeRelatedMain)
                        ),
                        angle = 270f
                    )
                    .padding(start = 16.dp, end = 16.dp)
            ) {
                Text(
                    modifier = Modifier
                        .padding(top = 70.dp, bottom = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(46.dp))
                        .background(colorResource(R.color.ThemeRelatedMain))
                        .border(
                            width = 1.dp,
                            color = colorResource(R.color.ThemeRelatedLines),
                            shape = RoundedCornerShape(46.dp)
                        )
                        .clickable {
                            onShowAllClicked()
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    text = "Show all",
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

    }
}

@Composable
fun TurnOnNotificationsMessage(onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        DashedVerticalLine(modifier = Modifier
            .padding(top = 4.dp, start = 28.dp)
            .height(43.dp))
        Box(
            modifier = Modifier
                .padding(start = 17.dp, end = 29.dp, top = 8.dp)
                .fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_turn_notifications_pointer),
                tint = colorResource(R.color.RecommendedGoalBlueBG),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = (-3.99957).dp, y = (-6.99878).dp)
                    .padding(vertical = 1.2.dp, horizontal = 2.dp)
                    .width(16.41725.dp)
                    .height(20.32249.dp)
            )
            Row(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(6.dp)
                    )
                    .background(colorResource(R.color.RecommendedGoalBlueBG))
                    .clickable { onClick() }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_notifications),
                    tint = colorResource(R.color.PrimaryColorPrimary),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.turn_on_notifications),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.PrimaryColorPrimary),
                    )
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_next_gray),
                    tint = colorResource(R.color.PrimaryColorPrimary),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

fun formatTo12HourTime(inputDateTime: String): String {
    return try {
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        val outputFormatter = DateTimeFormatter.ofPattern("hh:mm a")
        val dateTime = LocalDateTime.parse(inputDateTime, inputFormatter)
        dateTime.format(outputFormatter)
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}


@Composable
fun HistoryReminderRow(
    modifier: Modifier = Modifier.padding(horizontal = 16.dp),
    iconId: Int,
    text: String,
    time: String,
    onDotsClicked: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconId), contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = if (iconId == R.drawable.ic_alarm_black) colorResource(R.color.ThemeRelatedContent) else Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = time,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(400),
                color = colorResource(R.color.ThemeRelatedSecondary),
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Icon(painter = painterResource(R.drawable.ic_three_dots_vertical),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier
                .padding(1.dp)
                .size(24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDotsClicked() })
    }
}


@Composable
fun DashedVerticalLine(
    modifier: Modifier = Modifier
        .padding(vertical = 4.dp, horizontal = 28.dp)
        .height(14.dp),
) {
    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
    val lineColor = colorResource(R.color.ThemeRelatedLines)
    Canvas(
        modifier = modifier
    ) {
        drawLine(
            color = lineColor,
            start = Offset(0f, 0f),
            end = Offset(0f, size.height),
            pathEffect = pathEffect,
            strokeWidth = 1.5.dp.toPx()
        )
    }
}


