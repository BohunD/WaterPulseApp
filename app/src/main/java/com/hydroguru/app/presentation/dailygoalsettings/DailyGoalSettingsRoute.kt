package com.hydroguru.app.presentation.dailygoalsettings

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.dailygoalsettings.components.ChangeBaseGoalDialog
import com.hydroguru.app.presentation.dailygoalsettings.components.DynamicGoalContainer
import com.hydroguru.app.presentation.dailygoalsettings.viewmodel.DailyGoalSettingsContract
import com.hydroguru.app.presentation.dailygoalsettings.viewmodel.DailyGoalSettingsViewModel
import com.hydroguru.app.presentation.homeScreen.views.SetupHealthConnectContainer
import com.hydroguru.app.ui.mvi.use
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun DailyGoalSettingsRoute(onBackPressed: () -> Unit) {
    val viewModel: DailyGoalSettingsViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    DailyGoalSettingsScreen(state, event, onBackPressed = onBackPressed)
}

@Composable
fun DailyGoalSettingsScreen(
    state: DailyGoalSettingsContract.State,
    event: (DailyGoalSettingsContract.Event) -> Unit,
    onBackPressed: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, eventLifecycle ->
            if (eventLifecycle == Lifecycle.Event.ON_RESUME) {
                event(DailyGoalSettingsContract.Event.GetInfoFromDb)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(colorResource(R.color.ThemeRelatedBG))
    ) {
        ButtonBack(modifier = Modifier.padding(start = 24.dp)) { onBackPressed() }

        Spacer(Modifier.height(16.dp))

        Text(
            modifier = Modifier.padding(horizontal = 24.dp),
            text = stringResource(R.string.daily_goal_settings_header),
            style =
                TextStyle(
                    fontSize = 40.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
        )

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(color = colorResource(R.color.ThemeRelatedMain))
                .clickable(onClick = {
                    event(
                        DailyGoalSettingsContract.Event.ChangeDialogVisibility(
                            true
                        )
                    )
                })
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = state.currentBaseDailyGoal + " " + stringResource(state.currentWaterMeasure.suffixId),
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontSize = 20.sp,
                    color = colorResource(R.color.ThemeRelatedContent)
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.daily_goal_settings_base_daily_goal),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 16.sp,
                    color = colorResource(R.color.ThemeRelatedSecondary)
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = stringResource(R.string.daily_goal_settings_edit_btn),
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.W700,
                fontSize = 16.sp,
                color = colorResource(R.color.PrimaryColorPrimary)
            )
        }

        Spacer(Modifier.height(16.dp))

        if (state.isHealthConnectEnabled) {
            val lastUpdateVolumeText =
                (if (state.baseDailyGoal.toInt() < state.dynamicDailyGoal.toInt()) "+" else "") + state.currentWaterMeasure.getDisplayValue(
                    state.dynamicDailyGoal.toInt() - state.baseDailyGoal.toInt()
                ).toString() + " " + stringResource(state.currentWaterMeasure.suffixId)
            val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

            val lastReason = state.goalReasons.maxByOrNull {
                LocalDateTime.parse(it.dateTime, formatter)
            }

            val lastUpdateTimeText = lastReason?.let {
                val reasonTime = LocalDateTime.parse(it.dateTime, formatter)
                val diffMillis = Duration.between(reasonTime, LocalDateTime.now()).toMillis()
                val minutes = diffMillis / 1000 / 60
                when {
                    minutes < 1 -> stringResource(R.string.daily_goals_settings_updated_just_now)
                    minutes < 60 -> stringResource(
                        R.string.daily_goals_settings_updated_mins_ago,
                        minutes
                    )
                    else -> {
                        val hours = minutes / 60
                        stringResource(R.string.daily_goals_settings_updated_hours_ago, hours)
                    }
                }
            } ?: ""

            DynamicGoalContainer(
                currentDailyGoalStr = state.currentWaterMeasure.getDisplayValue(state.dynamicDailyGoal.toInt())
                    .toString() + " " + stringResource(state.currentWaterMeasure.suffixId),
                lastUpdateText = lastUpdateVolumeText,
                lastUpdateTimeText = lastUpdateTimeText,
                goalReasons = state.goalReasons,
                waterMeasure = state.currentWaterMeasure,
                isStepsChecked = state.isStepsChecked,
                isSleepChecked = state.isSleepChecked,
                isActiveCaloriesChecked = state.isActiveCaloriesChecked,
                isTemperatureChecked = state.isTemperatureChecked,
                event = event,
            )

            Spacer(Modifier.height(60.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 13.dp)
                        .fillMaxWidth()
                        .border(
                            shape = RoundedCornerShape(16.dp),
                            color = colorResource(R.color.ThemeRelatedLines),
                            width = 1.dp
                        )
                        .background(Color.Transparent)
                        .padding(top = 20.dp, start = 18.dp, end = 18.dp, bottom = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.health_connect_description),
                        style = TextStyle(
                            textAlign = TextAlign.Center,
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito))
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }

                Box(
                    Modifier
                        .align(Alignment.TopCenter)
                        .width(35.dp)
                        .height(27.dp)
                        .background(color = colorResource(R.color.ThemeRelatedBG))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_filelock),
                        contentDescription = null,
                        tint = colorResource(R.color.ThemeRelatedContent),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp)
            )
        } else {
            SetupHealthConnectContainer(modifier = Modifier.padding(horizontal = 16.dp))
        }

    }

    AnimatedVisibility(
        visible = state.showEditGoalDialog,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        ChangeBaseGoalDialog(
            currentGoal = state.currentBaseDailyGoal,
            currentWaterMeasure = state.currentWaterMeasure,
            isBtnEnabled = state.saveButtonEnabled,
            onCurrentGoalChange = { event(DailyGoalSettingsContract.Event.SetCurrentBaseDailyGoal(it)) },
            onPlusClick = { event(DailyGoalSettingsContract.Event.OnPlusBtnClick) },
            onMinusClick = { event(DailyGoalSettingsContract.Event.OnMinusBtnClick) },
            onSaveClick = {
                event(DailyGoalSettingsContract.Event.OnSaveBtnClick)
                event(DailyGoalSettingsContract.Event.ChangeDialogVisibility(false))
            },
            onDismiss = { event(DailyGoalSettingsContract.Event.ChangeDialogVisibility(false)) },
            onSwitchWaterMeasure = { event(DailyGoalSettingsContract.Event.ChangeWaterMeasure) }
        )
    }
}

@Preview
@Composable
private fun DailyGoalSettingsScreenPreview() {
    DailyGoalSettingsScreen(state = DailyGoalSettingsContract.State(), event = {}) {}
}