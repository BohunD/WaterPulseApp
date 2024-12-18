package com.waterpulse.app.presentation.homeScreen

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalConfiguration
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenViewModel
import com.waterpulse.app.presentation.homeScreen.views.IntakeCarousel
import com.waterpulse.app.presentation.homeScreen.views.TodayIntakeCircle
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.use
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val viewModel: HomeScreenViewModel = hiltViewModel()
    val (state, event) = use(viewModel)

    val gradientBgColors =
        listOf(colorResource(R.color.GradientFullBlue1), colorResource(R.color.GradientFullBlue2))

    LaunchedEffect(Unit) {
        event(Event.GetInfoFromDB)
    }

    val screenHeight = LocalConfiguration.current.screenHeightDp
    val peekHeight = (screenHeight * 0.35).dp
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = peekHeight,
        sheetContent = {
            BottomSheetContent(state) {
                event(Event.ShowRecordOptions(it))
            }
        },
        sheetContainerColor = colorResource(R.color.MainBG),
        sheetDragHandle = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .padding(top = 11.dp)
                        .height(7.dp)
                        .width(70.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(
                            colorResource(R.color.ThemeRelatedTertiary)
                        )
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .gradientBackground(gradientBgColors, angle = 270f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TodayIntakeCircle(state.currentIntake, state.goalIntake, state.animationPercentage)
            Spacer(modifier = Modifier.height(20.dp))
            var selectedIntake by remember { mutableIntStateOf(0) }
            IntakeCarousel(state.defaultIntakeVolume) {
                selectedIntake = it
            }
            Spacer(modifier = Modifier.size(20.dp))
            ButtonsRow(
                showBackBtn = !state.backButtonLocked,
                isDefaultVolumeSelected = state.defaultIntakeVolume == selectedIntake,
                onBackBtnClicked = { event(Event.ClickBack) },
                onPlusBtnClicked = { event(Event.AddWaterIntake(selectedIntake)) },
                onLockButtonClicked = { event(Event.LockDefaultWaterIntake(selectedIntake)) })
        }

    }
    if (state.showRemoveRecordBottomSheet) {
        RemoveRecordModalBottomSheet(onRemove = {event(Event.DeleteRecord)},
            onDismiss = { event(Event.HideRecordOptions) })
    }
}

@Composable
fun ButtonsRow(
    showBackBtn: Boolean,
    isDefaultVolumeSelected: Boolean,
    onBackBtnClicked: () -> Unit,
    onPlusBtnClicked: () -> Unit,
    onLockButtonClicked: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBackBtn) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.IconLightBlue))
                    .clickable { onBackBtnClicked() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            }
        } else {
            Spacer(modifier = Modifier.size(64.dp))
        }
        Spacer(modifier = Modifier.width(1.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onPlusBtnClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
        Spacer(modifier = Modifier.width(1.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.IconLightBlue))
                .clickable { onLockButtonClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lock_rounded),
                contentDescription = null,
                tint = if (isDefaultVolumeSelected) colorResource(R.color.RedGoogleBtn) else colorResource(
                    R.color.IconLightBlue
                )
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoveRecordModalBottomSheet(
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        containerColor = colorResource(R.color.MainBG),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        ) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .padding(top = 1.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.record_options),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedLines))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_dismiss),
                        contentDescription = "close",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorResource(R.color.SuccessFail20))
                    .clickable {
                        onRemove()
                        onDismiss()
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete_red),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .padding(start = 32.dp, end = 8.dp)
                        .padding(1.dp)
                        .size(24.dp)
                )
                Text(
                    text = "Remove",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.SuccessFail100),
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

}


@SuppressLint("NewApi")
@Composable
private fun BottomSheetContent(state: HomeScreenContract.State, onDotsClicked: (Record) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.93f)
            .verticalScroll(rememberScrollState()),
    ) {
        StatisticsFrameRounded(stringResource(R.string.history_reminders)) {
            if (state.todayIntakesList.isEmpty()) {
                FrameContentWithoutData(
                    R.drawable.no_history_of_water_intake,
                    stringResource(R.string.you_have_no_history_of_water_intake_today)
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(18.dp))

                    val reminderExists = true
                    if (reminderExists)
                        HistoryReminderRow(
                            R.drawable.ic_alarm_black,
                            text = stringResource(R.string.next_reminder),
                            time = "06:00 PM"
                        ) {}//TODO change for real reminder
                    state.todayIntakesList.forEachIndexed { index, record ->
                        if (index <= 3) {
                            if (index != 0 || reminderExists)
                                DashedVerticalLine()
                            HistoryReminderRow(
                                iconId = R.drawable.ic_drop,
                                text = "${record.volume} ml",
                                time = formatTo12HourTime(record.dateTime)
                            ) {
                                onDotsClicked(record)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.size(8.dp))
        StatisticsFrameRounded(headerText = stringResource(R.string.statistics)) {
            FrameContentWithoutData(
                R.drawable.no_statistics_of_water_intake,
                stringResource(R.string.you_have_no_statistics_of_water_intake_yet)
            )
        }

        Spacer(modifier = Modifier.size(8.dp))
        StatisticsFrameRounded(headerText = stringResource(R.string.total_drank)) {
            FrameContentWithoutData(
                R.drawable.no_statistics_of_total_drank,
                stringResource(R.string.you_have_no_statistics_of_water_intake_yet)
            )
        }
        Spacer(modifier = Modifier.height(76.dp))

    }
}

@Composable
private fun FrameContentWithoutData(imageId: Int, text: String) {
    Spacer(modifier = Modifier.size(29.dp))
    Image(
        painter = painterResource(imageId),
        contentDescription = null,
        modifier = Modifier.size(134.dp)
    )
    Spacer(modifier = Modifier.size(8.dp))
    Text(
        text = text,
        style = TextStyle(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(400),
            color = colorResource(R.color.ThemeRelatedContent),
            textAlign = TextAlign.Center,
        )
    )
    Spacer(modifier = Modifier.size(29.dp))
}

@Composable
fun HistoryReminderRow(iconId: Int, text: String, time: String, onDotsClicked: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconId), contentDescription = null,
            modifier = Modifier.size(24.dp),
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
fun StatisticsFrameRounded(headerText: String, content: @Composable() (ColumnScope.() -> Unit)) {
    Column(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(size = 17.dp),
                spotColor = Color.Black,
            )
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.ThemeRelatedWhiteOnWhite))
            .border(
                1.5.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = RoundedCornerShape(16.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Text(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .fillMaxWidth(),
            text = headerText,
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.5.dp,
            color = colorResource(R.color.ThemeRelatedLines)
        )

        content()

    }
}

@RequiresApi(Build.VERSION_CODES.O)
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
private fun DashedVerticalLine() {
    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
    val lineColor = colorResource(R.color.ThemeRelatedLines)
    Canvas(
        Modifier
            .padding(vertical = 4.dp, horizontal = 28.dp)
            .height(14.dp)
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
