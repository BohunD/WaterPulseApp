package com.hydroguru.app.presentation.registration.setupDailyGoal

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.registration.enterAge.PlusMinusButton
import com.hydroguru.app.presentation.registration.enterName.isKeyboardOpen
import com.hydroguru.app.presentation.registration.enterWeight.ZeroPlaceHolder
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.SetupDailyGoalContract
import com.hydroguru.app.presentation.registration.setupDailyGoal.viewmodel.SetupDailyGoalViewModel
import com.hydroguru.app.ui.mvi.use

@Composable
fun SetupDailyGoalScreen(goBack: () -> Unit, isCalculated: Boolean, onNext: () -> Unit) {
    val viewModel: SetupDailyGoalViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val keyboardController = LocalSoftwareKeyboardController.current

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
            ButtonBack {
                keyboardController?.hide()
                goBack()
            }
            Text(
                text = stringResource(R.string.step_3_of_4_goal),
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
            text = stringResource(R.string.water_daily_goal),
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
            text = stringResource(R.string.this_amount_we_will_use_to_motivate_you_and_count_success),
            modifier = Modifier.padding(horizontal = 50.dp),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )

        Spacer(Modifier.weight(1f))

        InputGoalTextField(
            value = state.currentDailyGoal,
            showDialog = state.showDialog,
            waterMeasureName = state.waterMeasureName,
            onValueChanged = {
                event(SetupDailyGoalContract.Event.SetDailyGoal(it))
            },
            onMinusClicked = { event(SetupDailyGoalContract.Event.DecrementDailyGoal) },
            onPlusClicked = { event(SetupDailyGoalContract.Event.IncrementDailyGoal) }
        )


        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Box(Modifier.weight(4f)) {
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
                        keyboardController?.hide()
                        event(SetupDailyGoalContract.Event.SaveDailyGoal())
                        onNext()
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .clickable {
                    event(SetupDailyGoalContract.Event.SwitchWaterMeasure)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Spacer(Modifier.size(24.dp))

            Text(
                text = if (state.waterMeasureName == WaterMeasure.LITERS.name) {
                    stringResource(R.string.switch_to_ounces_oz)
                } else stringResource(R.string.switch_to_liters_ml),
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
    }

    LaunchedEffect(isCalculated) {
        if (isCalculated) {
            event(SetupDailyGoalContract.Event.ChangeGoalDialogVisibility(true))
        } else {
            event(SetupDailyGoalContract.Event.ChangeGoalDialogVisibility(false))
        }
    }
    val recommendedGoal = state.recommendedDailyGoal
    if (state.showDialog) {
        RecommendedAmountOfWaterDialog(
            state.waterMeasureName,
            recommendedGoal = recommendedGoal,
            onContinue = {
                keyboardController?.hide()
                onNext()
                event(SetupDailyGoalContract.Event.SaveDailyGoal(recommendedGoal))
            },
            onSetupOwn = {
                event(SetupDailyGoalContract.Event.ChangeGoalDialogVisibility(false))
            })
    }
}


@Composable
private fun InputGoalTextField(
    value: String,
    showDialog: Boolean,
    waterMeasureName: String,
    onValueChanged: (String) -> Unit,
    onMinusClicked: () -> Unit,
    onPlusClicked: () -> Unit,
) {

    val focusRequester = FocusRequester()
    val keyboardController = LocalSoftwareKeyboardController.current
    val textFieldValue = TextFieldValue(text = value, selection = TextRange(value.length))

    LaunchedEffect(Unit) {

        focusRequester.requestFocus()
        if (!showDialog) {
            keyboardController?.show()
        }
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
                .width(130.dp)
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
            placeholder = { ZeroPlaceHolder() },
            textStyle = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center
            ),
            keyboardActions = KeyboardActions(
                onDone = { keyboardController?.hide() }
            ),
            keyboardOptions = KeyboardOptions(
                autoCorrect = false,
                keyboardType = KeyboardType.Number)
        )
        Text(
            text = if (waterMeasureName == WaterMeasure.LITERS.name) stringResource(R.string.ml) else stringResource(
                R.string.oz
            ),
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


