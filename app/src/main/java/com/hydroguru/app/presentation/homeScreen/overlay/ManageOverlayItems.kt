package com.hydroguru.app.presentation.homeScreen.overlay

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.homeScreen.ButtonsRow
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.hydroguru.app.presentation.homeScreen.views.IntakeCarousel
import com.hydroguru.app.presentation.navigationBar.BottomNavigationItem
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.gradientBackground

@Composable
internal fun ManageOverlayItems(
    state: HomeScreenContract.State,
    isOverlayVisible: Boolean,
    overlayInfo: OverlayPositionInfo?,
    overlayItemSize: DpSize?,
    currentStepIndex: Int,
    onAddWaterClick: () -> Unit,
    onReminderClick: () -> Unit,
    onNext: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    LaunchedEffect(currentStepIndex) {
        Log.d(
            "currentGuideStepIndex",
            currentStepIndex.toString() + "/ $isOverlayVisible / $overlayItemSize"
        )
    }
    if (isOverlayVisible) {
        overlayInfo?.let { info ->

            if (overlayInfo.position != null)
                when (currentStepIndex) {
                    1 -> {
                        CustomOverlay(
                            positionInfo = info,
                            onDismissRequest = onDismiss,
                            content =
                                {
                                    GuideStepTextBottom(
                                        index = currentStepIndex,
                                        headerText = stringResource(R.string.guide_1_title),
                                        bodyText = stringResource(R.string.guide_1_body),
                                        onNext = onNext
                                    ) {
                                        overlayItemSize?.let { itemSize ->

                                            Column(
                                                modifier = Modifier
                                                    .padding(start = 16.dp)
                                                    .width(itemSize.width)
                                                    .height(itemSize.height)
                                                    .clip(RoundedCornerShape(24.dp))
                                                    .background(color = colorResource(R.color.ThemeRelatedMain))
                                                    .padding(
                                                        start = 20.dp,
                                                        end = 20.dp,
                                                        top = 20.dp,
                                                        bottom = 8.dp
                                                    )
                                            ) {
                                                Row(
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

                                                    Spacer(Modifier.weight(1f))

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
                                                            .padding(
                                                                horizontal = 16.dp,
                                                                vertical = 6.dp
                                                            )
                                                    )
                                                }

                                                Spacer(Modifier.weight(1f))

                                                Row(verticalAlignment = Alignment.Bottom) {
                                                    Text(
                                                        text = if (state.waterMeasureName == WaterMeasure.OUNCES.name) state.goalIntake.toIntOrNull()
                                                            ?.let {
                                                                UnitConverter.millilitersToOunces(
                                                                    it
                                                                ).toString()
                                                            } ?: "" else state.goalIntake,
                                                        style = TextStyle(
                                                            fontSize = 48.sp,
                                                            fontFamily = FontFamily(Font(R.font.nunito)),
                                                            fontWeight = FontWeight(600),
                                                            color = colorResource(R.color.ThemeRelatedContent),
                                                        )
                                                    )

                                                    Spacer(Modifier.width(3.dp))
                                                    Text(
                                                        text = stringResource(if (state.waterMeasureName == WaterMeasure.OUNCES.name) R.string.setup_goal_oz_placeholder else R.string.setup_goal_ml_placeholder),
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
                                        }
                                    }
                                })
                    }

                    2 -> {
                        CustomOverlay(
                            positionInfo = info,
                            onDismissRequest = onDismiss,
                            content =
                                {
                                    GuideStepTextBottom(
                                        index = currentStepIndex,
                                        headerText = stringResource(R.string.guide_2_title),
                                        bodyText = stringResource(R.string.guide_2_body),
                                        onNext = onNext
                                    ) {
                                            var mlLeftStr = ""
                                            if (state.goalIntake.isNotEmpty() && state.currentIntake.isNotEmpty()) {
                                                val mlLeft =
                                                    if (state.waterMeasureName == WaterMeasure.LITERS.name) state.goalIntake.toInt()
                                                        .minus(state.currentIntake.toInt()) else UnitConverter.millilitersToOunces(
                                                        state.goalIntake.toInt()
                                                            .minus(state.currentIntake.toInt())
                                                    )
                                                mlLeftStr =
                                                    if (mlLeft > 0) mlLeft.toString() else "0"
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .padding(start = 16.dp)
                                                    .then(
                                                        overlayItemSize?.let {
                                                            Modifier.size(it)
                                                        }?: Modifier
                                                    )
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(24.dp))
                                                    .gradientBackground(
                                                        colors = listOf(
                                                            colorResource(R.color.HomeHydrationGoalContainer),
                                                            colorResource(R.color.HomeHydrationGoalContainer).copy(
                                                                alpha = 0.5f
                                                            )
                                                        ),
                                                        angle = 270f
                                                    )
                                                    .padding(2.dp)

                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(22.dp))
                                                        .background(color = colorResource(R.color.HomeHydrationGoalContainer))
                                                        .padding(
                                                            start = 20.dp,
                                                            end = 20.dp,
                                                            top = 20.dp,
                                                            bottom = 16.dp
                                                        )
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
                                                    val goalAchieved =
                                                        state.animationPercentage >= 1f
                                                    Row(verticalAlignment = Alignment.Bottom) {
                                                        AnimatedVisibility(
                                                            modifier = Modifier.align(
                                                                Alignment.CenterVertically
                                                            ),
                                                            visible = goalAchieved
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.align(
                                                                    Alignment.CenterVertically
                                                                )
                                                            ) {
                                                                Icon(
                                                                    painter = painterResource(
                                                                        R.drawable.ic_checkmark
                                                                    ),
                                                                    contentDescription = null,
                                                                    modifier = Modifier
                                                                        .size(34.dp)
                                                                        .align(Alignment.CenterVertically),
                                                                    tint = colorResource(R.color.white)
                                                                )
                                                                Spacer(Modifier.width(6.dp))
                                                            }
                                                        }
                                                        if (state.currentIntake.isNotEmpty()) {
                                                            Text(
                                                                style = TextStyle(
                                                                    fontSize = 48.sp,
                                                                    fontFamily = FontFamily(
                                                                        Font(R.font.nunito)
                                                                    ),
                                                                    fontWeight = FontWeight(
                                                                        600
                                                                    ),
                                                                    color = colorResource(R.color.white),
                                                                ),
                                                                text = if (state.waterMeasureName == WaterMeasure.OUNCES.name) UnitConverter.millilitersToOunces(
                                                                    state.currentIntake.toInt()
                                                                )
                                                                    .toString() else state.currentIntake.toInt()
                                                                    .toString()
                                                            )

                                                        }
                                                        Spacer(Modifier.width(3.dp))
                                                        Text(
                                                            text = stringResource(if (state.waterMeasureName == WaterMeasure.OUNCES.name) R.string.setup_goal_oz_placeholder else R.string.setup_goal_ml_placeholder),
                                                            style = TextStyle(
                                                                fontSize = 14.sp,
                                                                fontFamily = FontFamily(
                                                                    Font(
                                                                        R.font.nunito
                                                                    )
                                                                ),
                                                                fontWeight = FontWeight(600),
                                                                color = colorResource(R.color.white),
                                                                textAlign = TextAlign.Center,
                                                            ),
                                                            modifier = Modifier.padding(
                                                                bottom = 12.dp
                                                            )
                                                        )
                                                    }
                                                    Text(
                                                        text = (state.animationPercentage * 100).toInt()
                                                            .toString() + stringResource(R.string.home_percent_from_goal) + " • " + mlLeftStr + " " + stringResource(
                                                            if (state.waterMeasureName == WaterMeasure.OUNCES.name) R.string.setup_goal_oz_placeholder else R.string.setup_goal_ml_placeholder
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

                                })
                    }

                    3 -> {
                        CustomOverlay(
                            positionInfo = info,
                            onDismissRequest = onDismiss,
                            topTextContent = {
                                Column(modifier = Modifier.padding(horizontal = 46.dp)) {
                                    Text(
                                        text = stringResource(R.string.guide_3_title),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                        fontSize = 32.sp,
                                        lineHeight = 36.sp,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        text = stringResource(R.string.guide_3_body),
                                        color = Color.White,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontSize = 16.sp,
                                        lineHeight = 18.sp,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(Modifier.height(25.dp))
                                }
                            },
                            content =
                                {
                                    GuideThirdStep(
                                        state, onAddWaterClick, onNext
                                    )
                                })
                    }

                    4 -> {
                        CustomOverlay(
                            positionInfo = info,
                            onDismissRequest = onDismiss,
                            topTextContent = {
                                Column(
                                    modifier = Modifier
                                        .padding(horizontal = 27.dp)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(R.string.guide_4_title),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                        fontSize = 32.sp,
                                        lineHeight = 36.sp,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        text = stringResource(R.string.guide_4_body),
                                        color = Color.White,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontSize = 16.sp,
                                        lineHeight = 18.sp,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(Modifier.height(25.dp))

                                    Text(
                                        text = stringResource(R.string.guide_4_btn),
                                        color = Color.White,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontSize = 16.sp,
                                        lineHeight = 18.sp,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(color = colorResource(R.color.PrimaryColorPrimary))
                                            .clickable { onDismiss() }
                                            .padding(horizontal = 24.dp, vertical = 12.dp),
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(Modifier.height(40.dp))
                                }
                            },
                            content =
                                {
                                    GuideFourthStep(
                                        size = overlayItemSize,
                                        onReminderClick = {
                                            onReminderClick()
                                            onDismiss()
                                        }
                                    )
                                })

                    }
                }


        }
    }
}

@Composable
private fun GuideStepTextBottom(
    index: Int,
    headerText: String,
    bodyText: String,
    onNext: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Column {
        content()

        Spacer(Modifier.height(22.dp))

        Text(
            text = headerText,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            fontSize = 32.sp,
            modifier = Modifier.padding(start = 20.dp)
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = bodyText,
            color = Color.White,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontSize = 16.sp,
            modifier = Modifier.padding(start = 20.dp, end = 64.dp)
        )

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.btn_skip),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontSize = 16.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onNext)

            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colorResource(R.color.PrimaryColorPrimary))
                    .clickable(onClick = onNext)
                    .padding(vertical = 12.dp, horizontal = 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_next),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 16.sp,
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "$index/4",
                    color = Color.White,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 16.sp,
                )

                Icon(
                    painter = painterResource(R.drawable.ic_widget_arrow_blue),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(24.dp)
                )
            }
        }
    }

}

@Composable
private fun GuideThirdStep(
    state: HomeScreenContract.State,
    onAddWaterClick: () -> Unit,
    onNext: () -> Unit,
) {
    Column {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colorResource(R.color.ThemeRelatedBg2))
        ) {

            Spacer(modifier = Modifier.height(9.dp))
            Text(
                text = stringResource(R.string.home_add_water_intake),
                style =
                    TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.StaticSecondary),
                    ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(20.dp))

            IntakeCarousel(state.waterMeasureName, state.defaultIntakeVolume) {}

            Spacer(modifier = Modifier.size(20.dp))

            ButtonsRow(
                showBackBtn = !state.backButtonLocked,
                challengeIsActive = state.challengeIsActive,
                challengeDuration = state.daysOfChallenge,
                challengeTarget = state.challengeTargetDays,
                showAnimation = false,
                onBackBtnClicked = { },
                onPlusBtnClicked = { onAddWaterClick() },
                onChallengeButtonClicked = {},
            )

            Spacer(Modifier.height(17.dp))
        }

        Spacer(Modifier.height(33.dp))

        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.btn_skip),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontSize = 16.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onNext)

            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colorResource(R.color.PrimaryColorPrimary))
                    .clickable(onClick = onNext)
                    .padding(vertical = 12.dp, horizontal = 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_next),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 16.sp,
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "3/4",
                    color = Color.White,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 16.sp,
                )

                Icon(
                    painter = painterResource(R.drawable.ic_widget_arrow_blue),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun GuideFourthStep(
    size: DpSize?, onReminderClick: () -> Unit,
) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier
                .clip(RoundedCornerShape(100.dp))
                .background(Color(0xFF2a2a2a))
                .clickable {
                    onReminderClick()
                }, horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.3f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(44.dp))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.width(28.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_reminder_inactive), contentDescription = null,
                        tint = colorResource(R.color.StaticSecondary),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(1.dp)
                            .size(24.dp)
                    )
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = stringResource(R.string.reminder_title),
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily(Font(R.font.sf_pro)),
                        fontWeight = FontWeight(500),
                        color = colorResource( R.color.StaticSecondary),
                        letterSpacing = 0.1.sp,
                    )
                )
            }

        }
    }
}