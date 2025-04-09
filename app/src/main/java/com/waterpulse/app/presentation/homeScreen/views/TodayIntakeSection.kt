package com.waterpulse.app.presentation.homeScreen.views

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.waterpulse.app.presentation.common.WavesBoxHomeScreen
import com.waterpulse.app.presentation.util.UnitConverter
import com.waterpulse.app.presentation.util.gradientBackground

@Composable
internal fun TodayIntakeSection(
    currentIntake: String, dailyGoal: String, percentage: Float, waterMeasureName: String,
    onEdit: () -> Unit,
) {
    val gradientColors =
        listOf(Color(0xFF78CAF6), Color(0xFF50BAF3), Color(0xFF2AAAF0), Color(0xFF4DB9F3))
    Row(
        modifier = Modifier
            .height(298.dp)
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
    ) {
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
                        .background(color = colorResource(R.color.ThemeRelatedMain))
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.hydration_goal),
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(500),
                                color = colorResource(R.color.ThemeRelatedContent),
                            )
                        )
                        Text(
                            text = stringResource(R.string.edit),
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
                            text = stringResource(if (waterMeasureName == WaterMeasure.OUNCES.name) R.string.oz else R.string.ml),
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
                    .padding(2.dp)

            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(color = colorResource(R.color.HomeHydrationGoalContainer))
                        .padding(20.dp)
                ) {
                    Text(
                        text = stringResource(R.string.water_intake_today),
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
                        if (goalAchieved) {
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
                        if (currentIntake.isNotEmpty()) {
                            Text(
                                text = if (waterMeasureName == WaterMeasure.OUNCES.name) UnitConverter.millilitersToOunces(
                                    currentIntake.toInt()
                                ).toString() else currentIntake,

                                style = TextStyle(
                                    fontSize = 48.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(600),
                                    color = colorResource(R.color.white),
                                ),
                                textAlign = TextAlign.Justify,
                            )
                        }
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = stringResource(if (waterMeasureName == WaterMeasure.OUNCES.name) R.string.oz else R.string.ml),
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
                            .toString() + stringResource(R.string.from_goal),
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
                .gradientBackground(colors = gradientColors, angle = 0f),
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
            val goal = if (waterMeasureName == WaterMeasure.OUNCES.name) UnitConverter.millilitersToOunces(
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

