/*
package com.waterpulse.app.presentation.homeScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.common.WavesBox
import com.waterpulse.app.presentation.util.UnitConverter
import com.waterpulse.app.presentation.util.gradientBackground

@Composable
internal fun TodayIntakeCircle(
    currentIntake: String, dailyGoal: String, percentage: Float, waterMeasureName: String,
) {

    Box(
        modifier = Modifier
            .size(275.dp)
            .clip(CircleShape)
            .background(colorResource(R.color.ThemeRelatedBG))
            .border(2.dp, colorResource(R.color.ThemeRelatedLines), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val circleGradientColors = listOf(
            colorResource(R.color.CircleGradientColor1),
            colorResource(R.color.CircleGradientColor2),
            colorResource(R.color.CircleGradientColor2),
            colorResource(R.color.CircleGradientColor3)
        )
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.ThemeRelatedLines).copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(236.dp)
                    .clip(CircleShape)
                    .gradientBackground(colors = circleGradientColors, angle = -25f),
                contentAlignment = Alignment.Center
            ) {

                Box(
                    modifier = Modifier
                        .size(232.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedBG)),
                    contentAlignment = Alignment.Center
                ) {
                    TodayIntakeCircleContent(currentIntake, dailyGoal, percentage, waterMeasureName)
                    if (percentage >= 1) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tick_rounded),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(top = 20.dp)
                                .size(54.dp)
                                .align(Alignment.TopCenter),
                            tint = colorResource(R.color.ThemeRelatedContent)
                        )
                    }
                }
            }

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
            .fillMaxSize()
            .clip(CircleShape), contentAlignment = Alignment.Center
    ) {
        WavesBox(
            circleSize = 232.dp,
            heightPercentage = percentage,
            firstWaveColor = colorResource(R.color.WaterIntakeTodayFirstWave1),
            secondWaveColor = colorResource(R.color.WaterIntakeTodaySecondWave1),
            backgroundColor = colorResource(R.color.ThemeRelatedBG),
            firstWaveColor2 = colorResource(R.color.WaterIntakeTodayFirstWave2),
            secondWaveColor2 = colorResource(R.color.WaterIntakeTodaySecondWave2),
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val paddingTop = if (percentage >= 1) 70.dp else 0.dp
            Text(
                text = stringResource(R.string.water_intake_today),
                modifier = Modifier.padding(top = paddingTop),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            val currentVolumeText =
                if (waterMeasureName == WaterMeasure.LITERS.name) "$currentIntake " + stringResource(
                    R.string.ml
                ) else{
                    val intakeInt = try{currentIntake.replace(" ","").toInt()} catch (e:Exception){0}
                    UnitConverter.millilitersToOunces(intakeInt)
                        .toString() + " " + stringResource(R.string.oz)
                }
            Text(
                text = currentVolumeText,
                style = TextStyle(
                    fontSize = 40.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            val targetVolumeText =
                if (waterMeasureName == WaterMeasure.LITERS.name) "$dayGoalIntake " + stringResource(
                    R.string.ml
                ) else{
                    val intakeInt = try{dayGoalIntake.replace(" ","").toInt()} catch (e:Exception){0}
                    UnitConverter.millilitersToOunces(intakeInt)
                        .toString() + " " + stringResource(R.string.oz)
                }
            Text(
                text = stringResource(R.string.slash) + targetVolumeText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.NeurtalsAlphaD50),
                )
            )
        }
    }
}
*/
