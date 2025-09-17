package com.hydroguru.app.presentation.reminderScreen.views


import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.TimeFormat
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.reminderScreen.viewmodel.ReminderContract
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import java.util.Locale

private val timeList = listOf(
    "00:00",
    "01:00",
    "02:00",
    "03:00",
    "04:00",
    "05:00",
    "06:00",
    "07:00",
    "08:00",
    "09:00",
    "10:00",
    "11:00",
    "12:00",
    "13:00",
    "14:00",
    "15:00",
    "16:00",
    "17:00",
    "18:00",
    "19:00",
    "20:00",
    "21:00",
    "22:00",
    "23:00",
)

val intervalsList = listOf(0.25f, 0.5f, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f)

private fun getIntervalText(context: Context, interval: Float): String {
    return if (interval == 0f) {
        "-"
    } else if (interval < 1) {
        context.getString(R.string.reminder_every) +  " ${(60 * interval).toInt()} " + context.getString(
            R.string.reminder_minute_abbreviated
        )
    } else {
        context.getString(R.string.reminder_every) +  " ${String.format(Locale.ROOT, "%.0f", interval)} "+ context.getString(
            R.string.reminder_hour_abbreviated
        )
    }
}

@Composable
fun ScheduleColumn(
    state: ReminderContract.State,
    event: (ReminderContract.Event) -> Unit,
) {
    val context = LocalContext.current
    val isActive = state.notificationsEnabled
    val hapticFeedbackHelper = rememberHapticFeedbackHelper()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(if (isActive) R.color.ThemeRelatedMain else R.color.ThemeRelatedBG))
            .then(
                if (isActive) Modifier else Modifier.border(
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedMain),
                    shape = RoundedCornerShape(16.dp)
                )
            )
            .padding(16.dp)
    ) {
        val headerTextColor =
            colorResource(if (isActive) R.color.ThemeRelatedContent else R.color.ThemeRelatedSecondary)
        val bodyTextColor =
            colorResource(if (isActive) R.color.ThemeRelatedSecondary else R.color.ThemeRelatedTertiary)

        Text(
            text = stringResource(R.string.reminder_schedule_title),
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(1000),
                color = headerTextColor,
            )
        )
        Spacer(modifier = Modifier.height(13.dp))
        HorizontalDivider(
            color = colorResource(R.color.ThemeRelatedLines), modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp
        )
        Spacer(modifier = Modifier.height(13.dp))
        RowWithDropdownMenu(
            isActive = isActive,
            headerText = stringResource(R.string.reminder_start_option_title),
            bodyText = stringResource(R.string.reminder_start_option_body),
            isExpanded = state.isStartTimeMenuExpanded,
            selectedItem = if (isActive) state.selectedStartTime else "--:--",
            items = if(state.timeFormat == TimeFormat.TWENTY_FOUR) timeList else timeList.map { UnitConverter.convertTimeFormat(it) },
            headerTextColor = headerTextColor,
            bodyTextColor = bodyTextColor,
            onDismiss = { event(ReminderContract.Event.ChangeStartTimeMenuExpanded) },
            onSelectItem = { item, _ ->
                event(ReminderContract.Event.SelectStartTime(item))
            }
        )
        Spacer(modifier = Modifier.height(13.dp))
        RowWithDropdownMenu(
            isActive = isActive,
            headerText = stringResource(R.string.reminder_end_option_title),
            bodyText = stringResource(R.string.reminder_end_option_body),
            isExpanded = state.isEndTimeMenuExpanded,
            selectedItem = if (isActive) state.selectedEndTime else "--:--",
            items = if(state.timeFormat == TimeFormat.TWENTY_FOUR) timeList else timeList.map { UnitConverter.convertTimeFormat(it) },
            headerTextColor = headerTextColor,
            bodyTextColor = bodyTextColor,
            onDismiss = { event(ReminderContract.Event.ChangeEndTimeMenuExpanded) },
            onSelectItem = { item, _ ->
                event(ReminderContract.Event.SelectEndTime(item))
            }
        )
        Spacer(modifier = Modifier.height(13.dp))
        HorizontalDivider(
            color = colorResource(R.color.ThemeRelatedLines), modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp
        )
        Spacer(modifier = Modifier.height(13.dp))
        RowWithDropdownMenu(
            isActive = isActive,
            headerText = stringResource(R.string.reminder_interval_option_title),
            bodyText = stringResource(R.string.reminder_interval_option_description),
            isExpanded = state.isIntervalMenuExpanded,
            selectedItem = if (isActive) getIntervalText(context = context, state.selectedInterval) else "-",
            items = intervalsList.map { getIntervalText(context, it) },
            headerTextColor = headerTextColor,
            bodyTextColor = bodyTextColor,
            onDismiss = { event(ReminderContract.Event.ChangeIntervalMenuExpanded) },
            onSelectItem = { _, index ->
                event(ReminderContract.Event.SelectInterval(intervalsList[index]))
            }
        )
        if(state.saveBtnEnabled) {

        Spacer(modifier = Modifier.height(13.dp))
        HorizontalDivider(
            color = colorResource(R.color.ThemeRelatedLines), modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp
        )
        Spacer(modifier = Modifier.height(13.dp))

            RoundedButton(
                text = stringResource(R.string.reminder_save_apply),
                containerColorId = R.color.PrimaryColorPrimary,
                textColorId = R.color.white,
                textSize = 16.sp,
                paddingValues = PaddingValues(),
                height = 40.dp
            ) {

                hapticFeedbackHelper.medium()
                event(ReminderContract.Event.SaveAndApply)

            }
        }
    }
}

@Composable
private fun RowWithDropdownMenu(
    isActive: Boolean,
    headerText: String,
    bodyText: String,
    isExpanded: Boolean,
    selectedItem: String,
    items: List<String>,
    headerTextColor: Color,
    bodyTextColor: Color,
    onDismiss: () -> Unit,
    onSelectItem: (String, Int) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(
                text = headerText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = headerTextColor,
                )
            )
            Text(
                text = bodyText,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = bodyTextColor,
                )
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        ScheduleDropdownMenu(
            isExpanded = isExpanded,
            selectedItem = selectedItem,
            items = items,
            textColor = headerTextColor,
            onDismiss = {
                if (isActive) onDismiss()
            },
            onExpand = {
                if (isActive) onDismiss()
            },
            onSelectItem = { item, index ->
                if (isActive) {
                    onSelectItem(item, index)
                    onDismiss()
                }
            }
        )
    }
}

@Composable
private fun ScheduleDropdownMenu(
    isExpanded: Boolean,
    selectedItem: String,
    textColor: Color,
    items: List<String>,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    onSelectItem: (String, Int) -> Unit,
) {
    var rowHeight by remember { mutableIntStateOf(0) }
    val bottomAngle = if (isExpanded) 0.dp else 12.dp
    Box {
        Row(
            modifier = Modifier

                .clip(
                    RoundedCornerShape(
                        topEnd = 12.dp,
                        topStart = 12.dp,
                        bottomStart = bottomAngle,
                        bottomEnd = bottomAngle
                    )
                )
                .clickable {
                    onExpand()
                }

                .background(
                    if (isExpanded) colorResource(R.color.PrimaryColorPrimaryBG)
                    else colorResource(R.color.ThemeRelatedGrayOnWhite)
                )
                .then(
                    if (isExpanded)
                        Modifier.border(
                            shape = RoundedCornerShape(
                                topEnd = 12.dp,
                                topStart = 12.dp,
                                bottomStart = bottomAngle,
                                bottomEnd = bottomAngle
                            ), width = 1.dp, color = colorResource(R.color.PrimaryColorPrimary)
                        ) else Modifier
                )
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedItem,
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = textColor,
                ),
                modifier = Modifier.onGloballyPositioned {
                    rowHeight = it.size.height
                }

            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                painter = painterResource(R.drawable.ic_caret_down),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .size(16.dp)
                    .rotate(if (isExpanded) 180f else 0f)
            )
        }
        Column {
            Spacer(Modifier.height((rowHeight / 1.5f + 2).dp))
            DropdownMenu(
                modifier = Modifier
                    .border(
                        shape = RoundedCornerShape(
                            topEnd = 0.dp,
                            topStart = 0.dp,
                            bottomStart = 16.dp,
                            bottomEnd = 16.dp
                        ), width = 1.dp, color = colorResource(R.color.ThemeRelatedLines)
                    )
                    .crop(vertical = 12.dp)
                    .height(176.dp)

                    .background(colorResource(R.color.ThemeRelatedMain)),
                expanded = isExpanded,

                shape = RoundedCornerShape(bottomEnd = 16.dp, bottomStart = 16.dp),
                containerColor = Color.Transparent,
                onDismissRequest = { onDismiss() }) {
                items.forEachIndexed { index, item ->
                    Text(
                        text = item,
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = textColor,
                        ),
                        modifier = Modifier
                            .clickable { onSelectItem(item, index) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        thickness = 1.dp, color = colorResource(R.color.ThemeRelatedLines)
                    )
                }
            }
        }
    }
}

fun Modifier.crop(
    horizontal: Dp = 0.dp,
    vertical: Dp = 0.dp,
): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    fun Dp.toPxInt(): Int = this.toPx().toInt()

    layout(
        placeable.width - (horizontal * 2).toPxInt(),
        placeable.height - (vertical * 2).toPxInt()
    ) {
        placeable.placeRelative(-horizontal.toPx().toInt(), -vertical.toPx().toInt())
    }
}