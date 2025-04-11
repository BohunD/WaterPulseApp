package com.waterpulse.app.presentation.registration.setupDailyGoal

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.registration.enterAge.PlusMinusButton
import com.waterpulse.app.presentation.registration.enterName.isKeyboardOpen
import com.waterpulse.app.presentation.registration.enterWeight.ZeroPlaceHolder
import com.waterpulse.app.presentation.registration.setupDailyGoal.viewmodel.SetupDailyGoalContract
import com.waterpulse.app.presentation.registration.setupDailyGoal.viewmodel.SetupDailyGoalViewModel
import com.waterpulse.app.ui.mvi.use

@Composable
fun SetupDailyGoalScreen(isCalculated: Boolean, onNext: () -> Unit) {
    val viewModel: SetupDailyGoalViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val keyboardController = LocalSoftwareKeyboardController.current

    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF22A7EF),
                        Color(0xFFAEE0FA),
                    ),
                    center = Offset(x = 700f, y = 350f),
                    radius = 1000f
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(statusBarHeight + 18.dp))
        val preloaderLottieComposition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(
                R.raw.smiling
            )
        )
        val preloaderProgress by animateLottieCompositionAsState(
            preloaderLottieComposition,
            iterations = LottieConstants.IterateForever,
            isPlaying = true
        )
        LottieAnimation(
            composition = preloaderLottieComposition,
            progress = preloaderProgress,
            modifier = Modifier
                .scale(1.8f)
                .size(65.dp)
        )
        /*Icon(
            modifier = Modifier.size(65.dp),
            contentDescription = null,
            painter = painterResource(R.drawable.ic_logo_smile),
            tint =  Color.Unspecified
        )*/
        Spacer(Modifier.height(16.dp))


        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(colorResource(R.color.ThemeRelatedBg2))
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.setup_water_daily_goal),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = stringResource(R.string.we_ll_use_this_to_help_you_stay_motivated_and_hydrated),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )

            Spacer(Modifier.weight(1f))
            InputGoalTextField(value = state.currentDailyGoal,
                showDialog = state.showDialog,
                waterMeasureName = state.waterMeasureName,
                onValueChanged = {
                    event(SetupDailyGoalContract.Event.SetDailyGoal(it))
                },
                onMinusClicked = { event(SetupDailyGoalContract.Event.DecrementDailyGoal) },
                onPlusClicked = { event(SetupDailyGoalContract.Event.IncrementDailyGoal) }
            )
            Spacer(modifier = Modifier.weight(0.1f))
            Text(
                text = stringResource(R.string.health_experts_used_to_recommend_eight_glasses_which_equals_about_2_000_liters),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                )
            )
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
                            keyboardController?.hide()
                            event(SetupDailyGoalContract.Event.SaveDailyGoal())
                            onNext()
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

            }
            Spacer(modifier = Modifier.height(24.dp))
            if (!isKeyboardOpen()) {
                Spacer(modifier = Modifier.height(bottomBarHeight))
            }
        }
    }
    LaunchedEffect(isCalculated) {
        if (isCalculated) {
            event(SetupDailyGoalContract.Event.ChangeGoalDialogVisibility(true))
        }else{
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
    val textFieldValue =  TextFieldValue(text = value, selection = TextRange(value.length))

    LaunchedEffect(Unit) {

            focusRequester.requestFocus()
        if(!showDialog) {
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


