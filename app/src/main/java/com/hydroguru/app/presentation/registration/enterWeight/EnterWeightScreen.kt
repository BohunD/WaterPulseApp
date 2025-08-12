package com.hydroguru.app.presentation.registration.enterWeight

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.domain.models.WeightMeasure
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.registration.enterAge.PlusMinusButton
import com.hydroguru.app.presentation.registration.enterName.isKeyboardOpen
import com.hydroguru.app.presentation.registration.enterName.viewmodel.EnterNameContract
import com.hydroguru.app.presentation.registration.enterWeight.viewmodel.EnterWeightContract
import com.hydroguru.app.presentation.registration.enterWeight.viewmodel.EnterWeightViewModel
import com.hydroguru.app.ui.mvi.use

@Composable
fun EnterWeightScreen(
    mainActivityViewModel: MainActivityViewModel,
    goBack: () -> Unit,
    onCalculatingScreen: (String) -> Unit,
    onGetPro: () -> Unit,
) {
    val viewModel: EnterWeightViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBg2)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
        ) {
            ButtonBack { goBack() }
            Text(
                text = stringResource(R.string.step_3_of_4_weight),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(43.dp))
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(3f / 4f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(43.dp))
                    .background(colorResource(R.color.PrimaryColorPrimary))
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            text = stringResource(R.string.enter_your_weight),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(1000),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.this_will_help_calculate_you_and_measure_your_goal),
            modifier = Modifier.padding(horizontal = 100.dp),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
            Spacer(Modifier.weight(1f))

            InputWeightRow(value = state.currentWeight,
                weightUnit = state.weightUnit,
                onValueChanged = {
                    event(EnterWeightContract.Event.SetWeight(it))
                },
                onMinusClicked = { event(EnterWeightContract.Event.DecrementWeight) },
                onPlusClicked = { event(EnterWeightContract.Event.IncrementWeight) })

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Box(Modifier.weight(4f)) {
                    if (!state.showDialog) {
                        RoundedButton(
                            paddingValues = PaddingValues(
                                start = 24.dp,
                                top = 8.dp,
                                end = 24.dp,
                            ),
                            containerColorId = if (state.buttonEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedTertiary,
                            textColorId = if (state.buttonEnabled) R.color.white else R.color.ThemeRelatedSecondary,
                            text = stringResource(R.string.next),
                        ) {
                            if (state.buttonEnabled) {
                                event(EnterWeightContract.Event.ChangeDialogVisibility(true))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

            }

            Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .clickable {
                    event(EnterWeightContract.Event.SwitchWeightMeasure)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Spacer(Modifier.size(24.dp))

            Text(
                text = if(state.weightMeasureName == WeightMeasure.KILOGRAMS.name) {
                    stringResource(R.string.switch_to_pounds_lb)
                } else stringResource(R.string.switch_to_kilograms_kg),
                fontSize = 14.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_down_up),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colorResource(R.color.ThemeRelatedSecondary)
            )
        }
            if (!isKeyboardOpen()) {
                Spacer(modifier = Modifier.height(bottomBarHeight))
            }


        val context = LocalContext.current
        val activity = context as Activity

        if (state.showDialog) {
            CalculateDailyGoalDialog(
                onDismiss = {
                    event(EnterWeightContract.Event.ChangeDialogVisibility(false))
                    event(EnterWeightContract.Event.SaveWeight)
                },
                onWatchAd = {
                    if (state.showAd && mainActivityViewModel.isRewardedAdLoaded.value) {
                        mainActivityViewModel.trackAdShown(
                            AnalyticsEvent.AdPlace.GOAL_CALCULATION,
                            AnalyticsEvent.AdType.REWARDED
                        )
                        mainActivityViewModel.showRewardedAd(activity) {
                            if (it) {
                                event(EnterWeightContract.Event.ChangeDialogVisibility(false))
                                event(EnterWeightContract.Event.SaveWeight)
                                onCalculatingScreen(context.getString(R.string.calculating_your_daily_goal))
                            }
                        }
                    } else {
                        event(EnterWeightContract.Event.ChangeDialogVisibility(false))
                        event(EnterWeightContract.Event.SaveWeight)
                        onCalculatingScreen(context.getString(R.string.calculating_your_daily_goal))
                    }
                },
                onGetPro = {
                    event(EnterWeightContract.Event.ChangeDialogVisibility(false))
                    event(EnterWeightContract.Event.SaveWeight)
                    if (mainActivityViewModel.isProUser.value)
                        onCalculatingScreen(context.getString(R.string.calculating_your_daily_goal))
                    else
                        onGetPro()
                },
                onEnterManually = {
                    event(EnterWeightContract.Event.ChangeDialogVisibility(false))
                    event(EnterWeightContract.Event.SaveWeight)
                    onCalculatingScreen(context.getString(R.string.configuring_manual_goal_mode))
                }
            )
        }
    }
}

@Composable
private fun InputWeightRow(
    value: String,
    weightUnit: String,
    onValueChanged: (String) -> Unit,
    onMinusClicked: () -> Unit,
    onPlusClicked: () -> Unit,
) {
    val focusRequester = FocusRequester()
    val keyboardController = LocalSoftwareKeyboardController.current
    val textFieldValue = TextFieldValue(text = value, selection = TextRange(value.length))

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        PlusMinusButton(
            stringResource(R.string.minus),
            paddingValues = PaddingValues(end = 0.dp)
        ) {
            onMinusClicked()
        }
        TextField(
            modifier = Modifier
                .width(90.dp)
                .focusRequester(focusRequester),
            maxLines = 1,
            value = textFieldValue,
            onValueChange = { newValue ->
                onValueChanged(newValue.text)
            },
            colors = TextFieldDefaults.colors().copy(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = if (value.isEmpty()) Color.Transparent else colorResource(
                    R.color.ThemeRelatedContent
                )
            ),
            placeholder = {
                ZeroPlaceHolder()
            },

            textStyle = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.raleway_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            keyboardActions = KeyboardActions(
                onDone = { keyboardController?.hide() }
            ),
        )
        Text(
            text = weightUnit,
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,

                )
        )
        PlusMinusButton(
            stringResource(R.string.plus),
            paddingValues = PaddingValues(start = 24.dp)
        ) {
            onPlusClicked()
        }

    }
}

@Composable
fun ZeroPlaceHolder() {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string._0),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center
            ),
        )
    }
}


