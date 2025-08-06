package com.hydroguru.app.presentation.homeScreen.views

import android.view.LayoutInflater
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.models.TimeFormat
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.historyReminders.SmallNativeAd
import com.hydroguru.app.presentation.historyReminders.viewmodel.HistoryRemindersContract
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.util.UnitConverter
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Composable
fun HistorySectionWithContent(
    mainViewModel: MainActivityViewModel,
    state: HomeScreenContract.State,
    onDotsClicked: (Record) -> Unit,
    onReminderDotsClicked: () -> Unit,
    onTurnOnNotificationsClicked: () -> Unit,
) {
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    LaunchedEffect(Unit) {
        if (!mainViewModel.isProUser.value && nativeAd == null) {
            nativeAd = mainViewModel.nativeAd.firstOrNull { it != null }
            if (nativeAd == null)
                mainViewModel.loadNativeAd()
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(18.dp))


            HistoryReminderRow(
                iconId = R.drawable.ic_next_reminder,
                text = stringResource(R.string.next_reminder),
                time = state.nextReminderTime,
            ) {
                onReminderDotsClicked()
            }
            if (!state.showNextReminder) {
                TurnOnNotificationsMessage { onTurnOnNotificationsClicked() }
            }
            state.todayIntakesList.forEachIndexed { index, record ->
                val historyText = if (state.waterMeasureName == WaterMeasure.LITERS.name)
                    "+" + record.volume.toString() + " " + stringResource(R.string.ml)
                else "+" + UnitConverter.millilitersToOunces(record.volume)
                    .toString() + " " + stringResource(R.string.oz)

                if (index <= 2) {
                    if (index == 1 && nativeAd != null && !mainViewModel.isProUser.value) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            LaunchedEffect(index) {
                                mainViewModel.useNativeAd()
                                mainViewModel.loadNativeAd()
                                mainViewModel.trackAdShown(
                                    AnalyticsEvent.AdPlace.HISTORY_SCREEN,
                                    AnalyticsEvent.AdType.NATIVE
                                )
                            }
                            DashedVerticalLine(
                                modifier = Modifier
                                    .padding(start = 20.dp, top = 4.dp, bottom = 4.dp)
                                    .height(14.dp)
                            )
                            Box(Modifier.fillMaxWidth()) {
                                val context = LocalContext.current
                                val inflater = LayoutInflater.from(context)
                                val adView = inflater.inflate(
                                    R.layout.native_ad_layout_small,
                                    null
                                ) as NativeAdView
                                SmallNativeAd(adView, nativeAd!!)
                            }
                        }

                    } else {
                        DashedVerticalLine(
                            modifier = Modifier
                                .padding(
                                    top = if (!state.showNextReminder && index == 0) 0.dp else 4.dp,
                                    bottom = 4.dp,
                                    start = 36.dp
                                )
                                .height(14.dp),
                        )

                        HistoryReminderRow(
                            iconId = R.drawable.ic_drop,
                            text = formatTo12HourTime(state.userTimeFormat, record.dateTime),
                            time = historyText,
                        ) {
                            onDotsClicked(record)
                        }
                    }
                } else if (index <= 3) {
                    DashedVerticalLine()
                    HistoryReminderRow(
                        iconId = R.drawable.ic_drop,
                        text = formatTo12HourTime(state.userTimeFormat, record.dateTime),
                        time = historyText,
                    ) {
                        onDotsClicked(record)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }


    }
}

@Composable
fun TurnOnNotificationsMessage(paddingStart: Dp = 36.dp, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        DashedVerticalLine(
            modifier = Modifier
                .padding(top = 4.dp, start = paddingStart)
                .height(43.dp)
        )
        Box(
            modifier = Modifier
                .padding(start = 17.dp, end = 29.dp, top = 8.dp)
                .fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_turn_notifications_pointer),
                tint = colorResource(R.color.HomeHydrationGoalContainer),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = (-3.99957).dp, y = (-6.99878).dp)
                    .padding(vertical = 4.dp, horizontal = 6.dp)
                    .width(16.41725.dp)
                    .height(20.32249.dp)
            )
            Row(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(30.dp)
                    )
                    .background(colorResource(R.color.HomeHydrationGoalContainer))
                    .clickable { onClick() }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_notifications),
                    tint = colorResource(R.color.white),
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
                        color = colorResource(R.color.white),
                    )
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_next_gray),
                    tint = colorResource(R.color.white),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

fun formatTo12HourTime(timeFormatName: String, inputDateTime: String): String {
    return try {
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        val outputFormatter =
            if (timeFormatName == TimeFormat.TWELVE.name) DateTimeFormatter.ofPattern("hh:mm a") else DateTimeFormatter.ofPattern(
                "HH:mm"
            )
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
            modifier = Modifier.size(40.dp),
            tint = Color.Unspecified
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
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            painter = painterResource(R.drawable.ic_three_dots_vertical),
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
        .padding(vertical = 4.dp, horizontal = 36.dp)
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


