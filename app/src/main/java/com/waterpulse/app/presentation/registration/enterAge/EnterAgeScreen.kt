package com.waterpulse.app.presentation.registration.enterAge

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
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.registration.enterAge.viewmodel.EnterAgeContract
import com.waterpulse.app.presentation.registration.enterAge.viewmodel.EnterAgeViewModel
import com.waterpulse.app.presentation.registration.enterName.isKeyboardOpen
import com.waterpulse.app.presentation.registration.enterWeight.ZeroPlaceHolder
import com.waterpulse.app.presentation.util.rememberHapticFeedbackHelper
import com.waterpulse.app.ui.mvi.use

@Composable
fun EnterAgeScreen(onNext: () -> Unit) {
    val viewModel: EnterAgeViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        Spacer(Modifier.height(statusBarHeight + 23.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 50.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                modifier = Modifier
                    .height(40.dp)
                    .alpha(0.15f),
                contentDescription = null,
                painter = painterResource(R.drawable.ic_logo_smile),
                tint = Color.Unspecified
            )
            Icon(
                modifier = Modifier.size(56.dp),
                contentDescription = null,
                painter = painterResource(R.drawable.ic_calendar_outlined),
                tint = Color.Unspecified
            )
            Icon(
                modifier = Modifier
                    .height(40.dp)
                    .alpha(0.2f),
                contentDescription = null,
                painter = painterResource(R.drawable.ic_scales),
                tint = Color.White
            )        }
        Spacer(Modifier.height(19.dp))


        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(colorResource(R.color.ThemeRelatedBg2))
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(25.dp))
            Text(
                text = stringResource(R.string.enter_your_age),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = state.bodyText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(Modifier.weight(0.7f))
            InputAgeTextField(value = state.currentAge, onValueChanged = {
                event(EnterAgeContract.Event.SetAge(it))
            },
                onMinusClicked = { event(EnterAgeContract.Event.DecrementAge) },
                onPlusClicked = { event(EnterAgeContract.Event.IncrementAge) })
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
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
            Spacer(Modifier.height(24.dp))
            if (!isKeyboardOpen()) {
                Spacer(modifier = Modifier.height(bottomBarHeight))
            }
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
    val textFieldValue =  TextFieldValue(text = value, selection = TextRange(value.length))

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
            modifier = Modifier.width(80.dp).focusRequester(focusRequester),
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
            placeholder = {ZeroPlaceHolder()},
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
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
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
fun PlusMinusButton(sign: String, paddingValues: PaddingValues, backgroundColor: Color = Color.Transparent, onClick: () -> Unit) {
    val hapticHelper = rememberHapticFeedbackHelper()
    Box(
        Modifier
            .padding(paddingValues)
            .size(57.dp)
            .clip(CircleShape)
            .border(width = 1.dp, color = colorResource(R.color.ThemeRelatedLines), shape = CircleShape)
            .background(backgroundColor)
            .clickable {
                hapticHelper.medium()
                onClick()
                       },
        contentAlignment = Alignment.Center
    ) {

        if(sign == stringResource(R.string.plus)) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colorResource(R.color.ThemeRelatedContent)
            )
        }
        else{
            Box(modifier = Modifier.width(10.dp).height(2.5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colorResource(R.color.ThemeRelatedContent))
                )
        }

    }
}