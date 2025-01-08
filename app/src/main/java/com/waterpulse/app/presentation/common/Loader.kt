package com.waterpulse.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.waterpulse.app.R

@Composable
fun Loader() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBG)),
        contentAlignment = Alignment.Center
    ) {
        WavesBox(
            circleSize = 252.dp, heightPercentage = 0.5f,
            firstWaveColor = colorResource(R.color.GoalCalculatingWave1),
            secondWaveColor = colorResource(R.color.GoalCalculatingWave2)
        )
    }
}
