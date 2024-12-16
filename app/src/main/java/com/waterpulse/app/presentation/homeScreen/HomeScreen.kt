package com.waterpulse.app.presentation.homeScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.WavesBox
import com.waterpulse.app.presentation.util.gradientBackground

@Composable
fun HomeScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TodayIntakeCircle()
    }
}

@Composable
private fun TodayIntakeCircle() {
    val circleGradientColors = listOf(
        colorResource(R.color.CircleGradientColor1),
        colorResource(R.color.CircleGradientColor2),
        colorResource(R.color.CircleGradientColor2),
        colorResource(R.color.CircleGradientColor3)
    )

    Box(
        modifier = Modifier
            .size(275.dp)
            .clip(CircleShape)
            .background(colorResource(R.color.ThemeRelatedLines).copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(271.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.ThemeRelatedBG)),
            contentAlignment = Alignment.Center
        ) {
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
                        TodayIntakeCircleContent()
                    }
                }

            }
        }

    }
}

@Composable
private fun TodayIntakeCircleContent() {
    val gradientColors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.2f))
    Box(modifier = Modifier.fillMaxSize().clip(CircleShape)) {

        WavesBox(
            circleSize = 232.dp,
            heightPercentage = 0.5f,
            firstWaveColor = colorResource(R.color.WaterIntakeTodayFirstWave1),
            secondWaveColor = colorResource(R.color.WaterIntakeTodaySecondWave1),
            firstWaveColor2 = colorResource(R.color.WaterIntakeTodayFirstWave2),
            secondWaveColor2 = colorResource(R.color.WaterIntakeTodaySecondWave2),
            )
        //Box(modifier = Modifier.fillMaxSize().clip(CircleShape).gradientBackground(gradientColors, 0f))
    }
}