package com.hydroguru.app.presentation.homeScreen.views

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.WavesBoxHomeScreen
import com.hydroguru.app.presentation.homeScreen.overlay.OverlayPositionInfo
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.gradientBackground
import kotlinx.coroutines.delay

@Composable
internal fun TodayIntakeSection(
    currentIntake: String,
    dailyGoal: String,
    percentage: Float,
    waterMeasureName: String,
    onOverlayInfoReceived: (info1: OverlayPositionInfo, info2: OverlayPositionInfo, ) -> Unit,
    onSizeReceived: (index: Int, DpSize) -> Unit,
    onEdit: () -> Unit,
) {

    var overlayInfo1 by remember { mutableStateOf<OverlayPositionInfo?>(null) }
    var overlayInfo2 by remember { mutableStateOf<OverlayPositionInfo?>(null) }
    val gradientColors =
        listOf(Color(0xFF6BC4F5), Color(0xFFABDFFA))
    var mlLeftStr = ""
    if (dailyGoal.isNotEmpty() && currentIntake.isNotEmpty()) {
        val mlLeft = if (waterMeasureName == WaterMeasure.LITERS.name) dailyGoal.toInt()
            .minus(currentIntake.toInt()) else UnitConverter.millilitersToOunces(
            dailyGoal.toInt().minus(currentIntake.toInt())
        )
        mlLeftStr = if (mlLeft > 0) mlLeft.toString() else "0"
    }
    LaunchedEffect(overlayInfo1, overlayInfo2) {
        if(overlayInfo1!=null && overlayInfo2 != null) {
            onOverlayInfoReceived(overlayInfo1!!, overlayInfo2!!)
        }
    }
    Row(
        modifier = Modifier
            .height(298.dp)
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
    ) {
        val density = LocalDensity.current

        Column(
            Modifier
                .weight(2.5f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .onGloballyPositioned { coords ->
                            overlayInfo1 = OverlayPositionInfo(
                                    position = coords.positionInWindow(),
                                    size = coords.size
                                )

                            val sizeDp = with(density) {
                                coords.size.toSize().toDpSize()
                            }
                            onSizeReceived(1, sizeDp)

                    }

                    .background(color = colorResource(R.color.ThemeRelatedMain))
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.home_hydration_goal_title),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedContent),
                        )
                    )
                    Text(
                        text = stringResource(R.string.home_hydration_goal_edit_btn),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedMain),
                        ),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(color = colorResource(R.color.ThemeRelatedContent))
                            .clickable { onEdit() }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.Bottom) {
                    if (dailyGoal.isNotEmpty()) {
                        Text(
                            text = if (waterMeasureName == WaterMeasure.OUNCES.name) UnitConverter.millilitersToOunces(
                                dailyGoal.toInt()
                            ).toString() else dailyGoal,
                            style = TextStyle(
                                fontSize = 48.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(600),
                                color = colorResource(R.color.ThemeRelatedContent),
                            )
                        )
                    }
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = stringResource(if (waterMeasureName == WaterMeasure.OUNCES.name) R.string.setup_goal_oz_placeholder else R.string.setup_goal_ml_placeholder),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        ),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .gradientBackground(
                        colors = listOf(
                            colorResource(R.color.HomeHydrationGoalContainer),
                            colorResource(R.color.HomeHydrationGoalContainer).copy(alpha = 0.5f)
                        ),
                        angle = 270f
                    )
                    .onGloballyPositioned { coords ->
                              overlayInfo2 = OverlayPositionInfo(
                                    position = coords.positionInWindow(),
                                    size = coords.size
                                )

                            val sizeDp = with(density) {
                                coords.size.toSize().toDpSize()
                            }
                            Log.d("ON_SIZE_CHANGED", "2, sizeDp: $sizeDp")
                            onSizeReceived(2, sizeDp)

                    }
                    .padding(2.dp)

            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(color = colorResource(R.color.HomeHydrationGoalContainer))
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_water_intake_today),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(400),
                            color = colorResource(R.color.white),
                        )
                    )
                    Spacer(Modifier.weight(1f))
                    val goalAchieved = percentage >= 1f
                    Row(verticalAlignment = Alignment.Bottom) {
                        AnimatedVisibility(
                            modifier = Modifier.align(Alignment.CenterVertically),
                            visible = goalAchieved,
                            enter = fadeIn(animationSpec = tween(300)) + slideInHorizontally(
                                animationSpec = tween(300)
                            ) { -it },
                            exit = fadeOut(animationSpec = tween(300)) + slideOutHorizontally(
                                animationSpec = tween(300)
                            ) { -it }
                        ) {
                            Row(modifier = Modifier.align(Alignment.CenterVertically)) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_checkmark),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .align(Alignment.CenterVertically),
                                    tint = colorResource(R.color.white)
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                        }
                        if (currentIntake.isNotEmpty()) {
                            AnimatedIntake(
                                modifier = Modifier,
                                style = TextStyle(
                                    fontSize = 48.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(600),
                                    color = colorResource(R.color.white),
                                ),
                                intake = if (waterMeasureName == WaterMeasure.OUNCES.name) UnitConverter.millilitersToOunces(
                                    currentIntake.toInt()
                                ) else currentIntake.toInt()
                            )

                        }
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = stringResource(if (waterMeasureName == WaterMeasure.OUNCES.name) R.string.setup_goal_oz_placeholder else R.string.setup_goal_ml_placeholder),
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(600),
                                color = colorResource(R.color.white),
                                textAlign = TextAlign.Center,
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    Text(
                        text = (percentage * 100).toInt()
                            .toString() + stringResource(R.string.home_percent_from_goal) + " • " + mlLeftStr + " " + stringResource(
                            if (waterMeasureName == WaterMeasure.OUNCES.name) R.string.setup_goal_oz_placeholder else R.string.setup_goal_ml_placeholder
                        ) + stringResource(R.string.home_left),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.NeurtalsAlphaL50),
                        )
                    )
                }
            }
        }
        Spacer(Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 2.dp,
                    color = Color(0x33FFFFFF),
                    shape = RoundedCornerShape(size = 24.dp)
                )
                .gradientBackground(colors = gradientColors, angle = 210f),
            contentAlignment = Alignment.Center
        ) {
            TodayIntakeCircleContent(currentIntake, dailyGoal, percentage, waterMeasureName)

        }
    }
}

@Composable
private fun TodayIntakeCircleContent(
    currentIntake: String,
    dayGoalIntake: String,
    percentage: Float,
    waterMeasureName: String,
) {
    Box(
        modifier = Modifier
            .fillMaxSize(), contentAlignment = Alignment.Center
    ) {
        WavesBoxHomeScreen(
            circleSize = 232.dp,
            heightPercentage = percentage,
            firstWaveColor = colorResource(R.color.HomeWave1),
            secondWaveColor = colorResource(R.color.HomeWave2),
            backgroundColor = colorResource(R.color.transparent),
            firstWaveColor2 = colorResource(R.color.HomeWave1),
            secondWaveColor2 = colorResource(R.color.HomeWave2),
        )
        if (dayGoalIntake.isNotEmpty()) {
            val goal =
                if (waterMeasureName == WaterMeasure.OUNCES.name) UnitConverter.millilitersToOunces(
                    dayGoalIntake.toInt()
                ).toString() else dayGoalIntake
            val stepsList = getStepsList(goal.toInt()).reversed()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxHeight()
            ) {

                stepsList.forEach {
                    Text(
                        text = "$it",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.NeurtalsAlphaL50),
                        )
                    )
                }
            }
        }
    }
}

fun getStepsList(target: Int, steps: Int = 11): List<Int> {
    return (0 until steps).map { (it * target).toFloat() / (steps - 1) }.map { it.toInt() }
}

@Composable
fun AnimatedIntake(
    modifier: Modifier,
    intake: Int,
    style: TextStyle,
) {
    val intakeString = intake.toString()
    val digitCount = intakeString.length
    val widthPerDigit = 32.dp
    val targetWidth = widthPerDigit * digitCount

    val animatedWidth by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = tween(durationMillis = 500),
        label = "WidthAnimation"
    )

    Row(
        modifier = modifier
            .width(animatedWidth)
    ) {
        intakeString.forEachIndexed { index, char ->
            var currentChar by remember { mutableStateOf(' ') }
            var animationKey by remember { androidx.compose.runtime.mutableIntStateOf(0) }

            LaunchedEffect(intake) {
                delay(100L * index)
                currentChar = char
                animationKey += 1
            }

            AnimatedContent(
                targetState = Pair(currentChar, animationKey),
                transitionSpec = {
                    slideInVertically { -it * 2 } togetherWith slideOutVertically { it * 2 }
                },
                label = "DigitAnimation"
            ) { (ch, _) ->
                Text(
                    text = ch.toString(),
                    style = style,
                    softWrap = false
                )
            }
        }
    }
}