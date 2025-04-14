package com.waterpulse.app.presentation.historyReminders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.common.ButtonBack
import com.waterpulse.app.presentation.common.ConfirmDeleteModalBottomSheet
import com.waterpulse.app.presentation.historyReminders.viewmodel.HistoryRemindersContract
import com.waterpulse.app.presentation.historyReminders.viewmodel.HistoryRemindersViewModel
import com.waterpulse.app.presentation.homeScreen.views.DashedVerticalLine
import com.waterpulse.app.presentation.homeScreen.views.HistoryReminderRow
import com.waterpulse.app.presentation.homeScreen.views.TurnOnNotificationsMessage
import com.waterpulse.app.presentation.homeScreen.views.formatTo12HourTime
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.util.UnitConverter
import com.waterpulse.app.ui.mvi.use

@Composable
fun HistoryRemindersScreen(
    mainViewModel: MainActivityViewModel,
    date: String,
    onBackPressed: () -> Unit,
    onTurnOnNotificationsClicked: () -> Unit
) {
    val viewModel: HistoryRemindersViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val isBannerAdLoaded by mainViewModel.isBannerAdLoaded.collectAsState()
    val bannerAd by mainViewModel.bannerAd.collectAsState()
    LaunchedEffect(Unit) {
        event(HistoryRemindersContract.Event.SetDate(date))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedMain))
            .padding(horizontal = 16.dp)
    ) {
        ButtonBack {
            onBackPressed()
            mainViewModel.loadBannerAd()
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.history_n_reminders),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(18.dp))

        HistoryReminderRow(
            modifier = Modifier,
            iconId = R.drawable.ic_next_reminder,
            text = stringResource(R.string.next_reminder),
            time = state.nextReminderTime,
        ) {
            event(HistoryRemindersContract.Event.ShowRemoveReminderBottomSheet(true))
        }
        if (!state.showNextReminder) {
            TurnOnNotificationsMessage(20.dp, onTurnOnNotificationsClicked)
        }
        state.todayIntakesList.forEachIndexed { index, record ->
            DashedVerticalLine(
                modifier = Modifier
                    .padding(start = 20.dp, top = if(state.showNextReminder) 4.dp else 0.dp, bottom = 4.dp)
                    .height(14.dp)
            )
            val historyText = if (state.waterMeasureName == WaterMeasure.LITERS.name)
                "+" + record.volume.toString() + " " + stringResource(R.string.ml)
            else "+" + UnitConverter.millilitersToOunces(record.volume).toString() + " " + stringResource(R.string.oz)

            HistoryReminderRow(
                modifier = Modifier,
                iconId = R.drawable.ic_drop,
                text = formatTo12HourTime(state.timeFormatName, record.dateTime),
                time =  historyText
            ) {
                event(HistoryRemindersContract.Event.ShowRecordOptions(record))
            }
            if (index == 3 && bannerAd != null && isBannerAdLoaded && state.showAd) {
                DashedVerticalLine(
                    modifier = Modifier
                        .padding(start = 20.dp, top = 4.dp, bottom = 4.dp)
                        .height(14.dp)
                )
                AndroidView(factory = { context ->
                    bannerAd!!
                }, modifier = Modifier.fillMaxWidth())
            }

        }
        Spacer(Modifier.height(32.dp))
    }
    if (state.showRemoveRecordBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.record_options),
            buttonText = stringResource(R.string.remove),
            onRemove = { event(HistoryRemindersContract.Event.DeleteRecord) },
            onDismiss = { event(HistoryRemindersContract.Event.HideRecordOptions) })
    }
    if (state.showRemoveReminderBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.reminder_options),
            buttonText = stringResource(R.string.remove),
            onRemove = { event(HistoryRemindersContract.Event.CancelNextReminder) },
            onDismiss = { event(HistoryRemindersContract.Event.ShowRemoveReminderBottomSheet(false)) })
    }
}