package com.hydroguru.app.presentation.homeScreen.views

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.with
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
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
    waterMeasure: WaterMeasure,
    defaultVolume: Int,
    onOverlayInfoReceived: (info1: OverlayPositionInfo, info2: OverlayPositionInfo) -> Unit,
    onSizeReceived: (index: Int, DpSize) -> Unit,
    onEdit: () -> Unit,
) {

    var overlayInfo1 by remember { mutableStateOf<OverlayPositionInfo?>(null) }
    var overlayInfo2 by remember { mutableStateOf<OverlayPositionInfo?>(null) }
    val gradientColors =
        listOf(Color(0xFF6BC4F5), Color(0xFFABDFFA))
    var mlLeftStr = ""
    var glassesLeftStr = ""
    if (dailyGoal.isNotEmpty() && currentIntake.isNotEmpty()) {
        val mlLeft = if (waterMeasure == WaterMeasure.LITERS) dailyGoal.toInt()
            .minus(currentIntake.toInt()) else UnitConverter.millilitersToOunces(
            dailyGoal.toInt().minus(currentIntake.toInt())
        )
        mlLeftStr = if (mlLeft > 0) mlLeft.toString() else "0"
        glassesLeftStr =
            if (mlLeft > 0) (mlLeft / defaultVolume).toString() else "0"
    }

    LaunchedEffect(overlayInfo1, overlayInfo2) {
        if (overlayInfo1 != null && overlayInfo2 != null) {
            onOverlayInfoReceived(overlayInfo1!!, overlayInfo2!!)
        }
    }
    Row(
        modifier = Modifier
            .padding(start = 24.dp, end = 14.dp, top = 31.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val density = LocalDensity.current

        Column(
            modifier = Modifier
        ) {
            Text(
                text = stringResource(R.string.home_water_intake_today),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(400),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            val goalAchieved = percentage >= 1f
            Row(verticalAlignment = Alignment.Bottom) {
                /*AnimatedVisibility(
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
                }*/
                if (currentIntake.isNotEmpty()) {
                    AnimatedIntake(
                        modifier = Modifier,
                        style = TextStyle(
                            fontSize = 64.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedContent),
                        ),
                        intake = if (waterMeasure == WaterMeasure.OUNCES) UnitConverter.millilitersToOunces(
                            currentIntake.toInt()
                        ) else currentIntake.toInt()
                    )

                }
                Spacer(Modifier.width(3.dp))
                Text(
                    text = stringResource(waterMeasure.suffixLowercaseId),
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Text(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                    .padding(vertical = 4.dp, horizontal = 8.dp),
                text = mlLeftStr + " " + stringResource(
                    waterMeasure.suffixLowercaseId
                ) + stringResource(R.string.home_left) + " • ~ " + glassesLeftStr + " "
                        + stringResource(R.string.notification_glass_of_water),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                )
            )
        }

        Spacer(Modifier.weight(1f))

        Spacer(Modifier.width(12.dp))

        Box {
            Icon(
                painter = painterResource(R.drawable.ic_edit),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .shadow(shape = CircleShape, spotColor = colorResource(R.color.ThemeRelatedContent), ambientColor = colorResource(R.color.ThemeRelatedContent), elevation = 8.dp)
                    .align(Alignment.TopEnd)
                    .zIndex(1f)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color = colorResource(R.color.ThemeRelatedWhiteOnWhite))
                    .clickable(onClick = onEdit)
                    .padding(6.dp)
            )
            Column(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 100.dp,
                            topEnd = 100.dp,
                            bottomStart = 36.dp,
                            bottomEnd = 36.dp
                        )
                    )
                    .background(Color(0xFF058CFA).copy(alpha = 0.1f))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GoalFlagIcon(modifier = Modifier.padding(horizontal = 6.dp), progress = percentage)

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.home_intake_goal),
                    color = colorResource(R.color.ThemeRelatedContent),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = waterMeasure.getDisplayValue(dailyGoal.toIntOrNull() ?: 1000)
                        .toString() + " " + stringResource(waterMeasure.suffixLowercaseId),
                    color = Color(0xFF058CFA),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    fontSize = 14.sp
                )
            }
        }
        /*Column(
            Modifier
                .weight(2.5f)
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
                Row(verticalAlignment = Alignment.Bottom) {
                    if (dailyGoal.isNotEmpty()) {
                        Text(
                            text = if (waterMeasure == WaterMeasure.OUNCES) UnitConverter.millilitersToOunces(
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
                        text = stringResource(if (waterMeasure == WaterMeasure.OUNCES) R.string.setup_goal_oz_placeholder else R.string.setup_goal_ml_placeholder),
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

            }
        }*/
        Spacer(Modifier.width(16.dp))
    }
}

@Composable
private fun GoalFlagIcon(modifier: Modifier = Modifier, progress: Float) {
    Box(
        modifier =
            modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    color = Color.Transparent
                )
                .border(
                    width = 2.dp,
                    color = Color(0xFF058CFA).copy(alpha = 0.2f),
                    shape = CircleShape
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF058CFA).copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_flag_blue),
                contentDescription = null,
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .size(22.dp),
                tint = Color.Unspecified,
            )
        }

        if (progress != 0f) {
            CircularProgressIndicator(
                progress = {
                    progress
                },
                trackColor = Color.Transparent,
                color = Color(0xFF058CFA),
                strokeWidth = 2.dp,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                modifier =
                    Modifier
                        .fillMaxSize(),
            )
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
    val widthPerDigit = if(digitCount >3){ if(intakeString[0] == '1') 38.dp else 42.dp} else 42.dp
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
            var animationKey by remember { mutableIntStateOf(0) }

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

@Composable
@Preview
private fun TodayIntakeSectionPreview() {
    val currentIntake = 1800
    val dailyGoal = 1500
    Box(
        Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedMain)),
        contentAlignment = Alignment.Center
    ) {
        TodayIntakeSection(
            currentIntake = currentIntake.toString(),
            dailyGoal = dailyGoal.toString(),
            percentage = currentIntake / dailyGoal.toFloat(),
            waterMeasure = WaterMeasure.LITERS,
            defaultVolume = 150,
            onOverlayInfoReceived = { _, _ -> },
            onSizeReceived = { _, _ -> },
            onEdit = {}
        )
    }
}