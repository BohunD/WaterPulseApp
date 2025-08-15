package com.hydroguru.app.presentation.registration.enterAge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.HorizontalDivider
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
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.registration.enterAge.viewmodel.EnterAgeContract
import com.hydroguru.app.presentation.registration.enterAge.viewmodel.EnterAgeViewModel
import com.hydroguru.app.presentation.registration.enterName.isKeyboardOpen
import com.hydroguru.app.presentation.registration.enterName.viewmodel.EnterNameContract
import com.hydroguru.app.presentation.registration.enterWeight.ZeroPlaceHolder
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import com.hydroguru.app.ui.mvi.use

@Composable
fun EnterAgeScreen(goBack: () -> Unit, onNext: () -> Unit) {
    val viewModel: EnterAgeViewModel = hiltViewModel()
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
                text = stringResource(R.string.step_2_of_4_age),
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
                    .fillMaxWidth(2f / 4f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(43.dp))
                    .background(colorResource(R.color.PrimaryColorPrimary))
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            text = stringResource(R.string.enter_your_age),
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
            modifier = Modifier.padding(horizontal = 46.dp),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )


        Spacer(Modifier.weight(0.7f))
        InputAgeTextField(
            value = state.currentAge, onValueChanged = {
                event(EnterAgeContract.Event.SetAge(it))
            },
            onMinusClicked = { event(EnterAgeContract.Event.DecrementAge) },
            onPlusClicked = { event(EnterAgeContract.Event.IncrementAge) })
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
                        onNext()
                        event(EnterAgeContract.Event.SaveAge)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

        }
        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider(
            thickness = 1.dp,
            color = colorResource(R.color.ThemeRelatedLines),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .clickable {
                    event(EnterAgeContract.Event.OnDontWantToAnswerClick)
                    onNext()
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Spacer(Modifier.size(24.dp))

            Text(
                text = stringResource(R.string.i_don_t_want_to_answer),
                fontSize = 14.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Icon(
                painter = painterResource(R.drawable.ic_double_arrow_right),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colorResource(R.color.ThemeRelatedSecondary)
            )
        }
        if (!isKeyboardOpen()) {
            Spacer(modifier = Modifier.height(bottomBarHeight))
        }
    }

}

@Composable
private fun InputAgeTextField(
    value: String,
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
            paddingValues = PaddingValues(end = 10.dp)
        ) {
            onMinusClicked()
        }
        TextField(
            modifier = Modifier
                .width(80.dp)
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
                fontFamily = FontFamily(Font(R.font.raleway_bold)),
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
            text = stringResource(R.string.years),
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
fun PlusMinusButton(
    sign: String,
    paddingValues: PaddingValues,
    backgroundColor: Color = Color.Transparent,
    onClick: () -> Unit,
) {
    val hapticHelper = rememberHapticFeedbackHelper()
    Box(
        Modifier
            .padding(paddingValues)
            .size(57.dp)
            .clip(CircleShape)
            .border(
                width = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = CircleShape
            )
            .background(backgroundColor)
            .clickable {
                hapticHelper.medium()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {

        if (sign == stringResource(R.string.plus)) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colorResource(R.color.ThemeRelatedContent)
            )
        } else {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colorResource(R.color.ThemeRelatedContent))
            )
        }

    }
}