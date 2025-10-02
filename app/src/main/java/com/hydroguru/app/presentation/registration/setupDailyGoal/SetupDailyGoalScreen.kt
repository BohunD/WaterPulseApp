package com.hydroguru.app.presentation.registration.setupDailyGoal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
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

    var showDescription by remember { mutableStateOf(true) }
    var showTitle by remember { mutableStateOf(true) }

    var contentHeight by remember { mutableStateOf(0.dp) }
    var titleHeight by remember { mutableStateOf(0.dp) }
    var descriptionHeight by remember { mutableStateOf(0.dp) }

    val density = LocalDensity.current

    val screenHeightPx = with(density) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }
    val imeHeightPx = WindowInsets.ime.getBottom(density)

    val availableHeight = with(density) { (screenHeightPx - imeHeightPx - 30).toDp() }

    val elementHeights = remember { mutableMapOf<Int, Int>() }

    val updateHeight: (key: Int, height: Int) -> Unit = { key, height ->
        elementHeights[key] = height
        val totalPx = elementHeights.values.sum()
        contentHeight = with(density) { totalPx.toDp() }
    }

    LaunchedEffect(contentHeight, isKeyboardOpen()) {
        val totalWithAll = contentHeight
        val totalWithoutDescription = contentHeight - descriptionHeight
        val totalWithoutTitleAndDescription = contentHeight - (titleHeight + descriptionHeight)

        when {
            totalWithAll <= availableHeight -> {
                showTitle = true
                showDescription = true
            }

            totalWithoutDescription <= availableHeight -> {
                showTitle = true
                showDescription = false
            }

            totalWithoutTitleAndDescription <= availableHeight -> {
                showTitle = false
                showDescription = false
            }

            else -> {
                showTitle = false
                showDescription = false
            }
        }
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
                .onGloballyPositioned { updateHeight(1, it.size.height) }
        ) {
            ButtonBack {
                keyboardController?.hide()
                goBack()
            }
            Text(
                text = stringResource(R.string.setup_goal_steps),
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

        Spacer(Modifier.height(18.dp).onGloballyPositioned { updateHeight(2, it.size.height) })

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(43.dp))
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .onGloballyPositioned { updateHeight(3, it.size.height) }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(4f / 4f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(43.dp))
                    .background(colorResource(R.color.PrimaryColorPrimary))
            )
        }

        Spacer(Modifier.height(25.dp).onGloballyPositioned { updateHeight(4, it.size.height) })

        AnimatedVisibility(showTitle) {
            Text(
                text = stringResource(R.string.setup_goal_title),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(1000),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.onGloballyPositioned { coords ->
                    updateHeight(5, coords.size.height)
                    titleHeight = with(density) { coords.size.height.toDp() }
                }
            )
        }

        Spacer(Modifier.height(10.dp))

        AnimatedVisibility(showDescription) {
            Text(
                text = stringResource(R.string.setup_goal_details),
                modifier = Modifier.padding(horizontal = 50.dp).onGloballyPositioned { coords ->
                    updateHeight(6, coords.size.height)
                    descriptionHeight = with(density) { coords.size.height.toDp() }
                },
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
        }

        Spacer(Modifier.weight(1f))

        InputGoalTextField(
            modifier = Modifier.onGloballyPositioned { updateHeight(7, it.size.height) },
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
            Box(Modifier.weight(4f).onGloballyPositioned { updateHeight(8, it.size.height) }) {
                RoundedButton(
                    paddingValues = PaddingValues(
                        start = 24.dp,
                        top = 8.dp,
                        end = 24.dp,
                    ),
                    containerColorId = if (state.buttonEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedTertiary,
                    textColorId = if (state.buttonEnabled) R.color.white else R.color.ThemeRelatedSecondary,
                    text = stringResource(R.string.btn_next),
                    height = if (contentHeight > (availableHeight)) with(density) { (screenHeightPx * 56 / 820f).toDp() } else 56.dp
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

        Spacer(Modifier.height(24.dp).onGloballyPositioned { updateHeight(9, it.size.height) })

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
                    stringResource(R.string.setup_goal_bottom_option_to_oz)
                } else stringResource(R.string.setup_goal_bottom_option_to_ml),
                fontSize = 14.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_down_up),
                contentDescription = null,
                modifier = Modifier.size(24.dp).onGloballyPositioned {
                    updateHeight(
                        10,
                        (it.size.height + with(density) { 24.dp.toPx() }.toInt())
                    )
                },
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
fun InputGoalTextField(
    modifier: Modifier = Modifier,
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
        modifier = modifier,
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
            text = if (waterMeasureName == WaterMeasure.LITERS.name) stringResource(R.string.setup_goal_ml_placeholder) else stringResource(
                R.string.setup_goal_oz_placeholder
            ),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(400),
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


