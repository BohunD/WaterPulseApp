package com.hydroguru.app.presentation.homeScreen.views

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.homeScreen.formatToShortNumber
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import kotlinx.coroutines.launch


@Composable
fun StatisticsChart(
    mainViewModel: MainActivityViewModel,
    waterMeasureName: String,
    isRewardedAdLoaded: Boolean,
    isProUser: Boolean?,
    headerText: String,
    averageVolume: Float,
    statistics: List<Pair<String, Float>>,
    dailyGoal: String,
    nextButtonEnabled: Boolean,
    showDataStoredDeeply: Boolean,
    showAd: Boolean,
    onBackBtnClicked: () -> Unit,
    onNextBtnClicked: () -> Unit,
    onContinueFromDataStoredDeeply: () -> Unit,
    addAvailableWeek: (String) -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val activity = context as? Activity
    val hapticHelper = rememberHapticFeedbackHelper()
    Column(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(size = 17.dp),
                spotColor = Color.Black,
            )
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.ThemeRelatedWhiteOnWhite)),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Spacer(Modifier.height(13.dp))
        Row(
            modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(painter = painterResource(R.drawable.ic_arrow_back_black),
                contentDescription = null,
                tint = if (showDataStoredDeeply) colorResource(R.color.ThemeRelatedTertiary) else colorResource(
                    R.color.ThemeRelatedContent
                ),
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(color = colorResource(R.color.ThemeRelatedLines), width = 1.dp, shape = CircleShape)
                    .padding(2.dp)
                    .then(
                        if (showDataStoredDeeply) {
                            Modifier
                        } else {
                            Modifier.clickable {
                                hapticHelper.low()
                                onBackBtnClicked()
                            }
                        }
                    )
                    .padding(6.dp)

            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = headerText,
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        if (waterMeasureName == WaterMeasure.LITERS.name) R.string.home_on_average_liters else R.string.home_on_average_oz,
                        averageVolume
                    ),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    )
                )

            }

            Icon(painter = painterResource(R.drawable.ic_arrow_next_gray),
                contentDescription = null,
                tint = if (nextButtonEnabled || showDataStoredDeeply) colorResource(R.color.ThemeRelatedContent) else colorResource(
                    R.color.ThemeRelatedTertiary
                ),
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(color = colorResource(R.color.ThemeRelatedLines), width = 1.dp, shape = CircleShape)
                    .padding(2.dp)
                    .then(
                        if (nextButtonEnabled) {
                            Modifier.clickable {
                                hapticHelper.low()
                                onNextBtnClicked()
                            }
                        } else if (showDataStoredDeeply) {
                            Modifier.clickable {
                                hapticHelper.low()
                                onNextBtnClicked()
                            }
                        } else Modifier
                    )
                    .padding(6.dp)

            )
        }

        Spacer(Modifier.height(8.dp))




        if (showDataStoredDeeply) {
            DataStoredDeeply(isRewardedAdLoaded) {
                if (isProUser == false && showAd) {
                    coroutineScope.launch {
                        activity?.let {
                            mainViewModel.trackAdShown(
                                AnalyticsEvent.AdPlace.STATS_CALCULATION,
                                AnalyticsEvent.AdType.REWARDED
                            )
                            mainViewModel.showRewardedAd(it) { success ->
                                if (success) {
                                    onContinueFromDataStoredDeeply()
                                }
                            }
                        }
                    }
                } else {
                    onContinueFromDataStoredDeeply()
                }
            }
        } else {
            LaunchedEffect(Unit) {
                addAvailableWeek(headerText)
            }
            Spacer(Modifier.height(10.dp))
            val dailyGoalInt = try {
                dailyGoal.replace(" ", "").toInt()
            } catch (e: Exception) {
                1000
            }
            WeeklyBarChart(waterMeasureName = waterMeasureName, statistics = statistics, dailyGoal = dailyGoalInt)
        }
    }
}

@Composable
fun WeeklyBarChart(waterMeasureName: String, statistics: List<Pair<String, Float>>, dailyGoal: Int) {
    val maxValue = statistics.maxOfOrNull { it.second } ?: 1f
    val goal = if(waterMeasureName == WaterMeasure.LITERS.name) formatToShortNumber(dailyGoal, 1) else dailyGoal.toFloat()
    Row(
        modifier = Modifier
            .padding(vertical = 16.dp, horizontal = 11.dp)
            .fillMaxWidth()
            .height(202.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {

        val textMeasurer = rememberTextMeasurer()
        val textStyle = TextStyle(
            fontSize = 12.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(600)
        )

        val textHeight = with(LocalDensity.current) {
            textMeasurer.measure(
                text = AnnotatedString("1l"),
                style = textStyle
            ).size.height.toDp()
        }.value * 1.5
        statistics.forEachIndexed { index, value ->
            val goalAchieved = value.second >= goal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 7.dp)
                    .weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((value.second / maxValue * (164 - textHeight) + textHeight).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (goalAchieved) {
                                val gradientBgColors =
                                    listOf(
                                        colorResource(R.color.GradientChartBlue1),
                                        colorResource(R.color.GradientChartBlue2)
                                    )
                                Modifier.gradientBackground(gradientBgColors, angle = 270f)
                            } else
                                Modifier.background(colorResource(R.color.PrimaryColorPrimaryBG))
                        )
                ) {
                    Text(
                        text = if(waterMeasureName == WaterMeasure.LITERS.name) "${value.second}l" else "${UnitConverter.millilitersToOunces(value.second.toInt())} Oz" ,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 4.dp),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            textAlign = TextAlign.Center,
                            brush = Brush.linearGradient(
                                colors = if (goalAchieved) listOf(
                                    colorResource(R.color.ThemeRelatedMain),
                                    colorResource(R.color.ThemeRelatedMain)
                                ) else listOf(
                                    colorResource(R.color.GradientChartBlue1),
                                    colorResource(R.color.GradientChartBlue2),
                                ),
                                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                end = androidx.compose.ui.geometry.Offset(0f, 100f),
                                tileMode = TileMode.Clamp
                            )

                        )
                    )
                    if (goalAchieved) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tick),
                            contentDescription = null,
                            tint = colorResource(R.color.ThemeRelatedMain),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 12.dp)
                                .fillMaxWidth()
                                .height(30.dp)

                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = statistics[index].first,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    )
                )
            }
        }
    }
}

@Composable
private fun DataStoredDeeply(btnEnabled: Boolean, onContinueClicked: () -> Unit) {
    Log.e("ADVERT", "enabled: $btnEnabled")
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(R.drawable.ic_warning), contentDescription = null,
            modifier = Modifier
                .padding(top = 16.dp)
                .size(40.dp),
            tint = Color.Unspecified
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_statistics_data_is_stored_on_our_servers),
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_statistics_need_time_to_calculate),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.height(24.dp))
        RoundedButton(
            text = stringResource(R.string.btn_continue),
            containerColorId = R.color.PrimaryColorPrimary,
            textColorId = if (btnEnabled) R.color.white else R.color.ThemeRelatedSecondary,
            paddingValues = PaddingValues(horizontal = 32.dp),
        ) {
            onContinueClicked()
        }
        Spacer(Modifier.height(16.dp))
    }
}
