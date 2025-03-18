package com.waterpulse.app.presentation.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.waterpulse.app.R


@Composable
fun WavesBox(
    circleSize: Dp,
    heightPercentage: Float,
    firstWaveColor: Color,
    secondWaveColor: Color,
    backgroundColor: Color = colorResource(R.color.MainBG),
    firstWaveColor2: Color? = null,
    secondWaveColor2: Color? = null,
) {
    Box(
        Modifier
            .size(circleSize)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.BottomCenter
    ) {
        SlidingWave(
            heightPercentage,
            firstWaveColor,
            secondWaveColor,
            firstWaveColor2,
            secondWaveColor2,
        )
    }
}

@Composable
fun WavesBoxHomeScreen(
    circleSize: Dp,
    heightPercentage: Float,
    firstWaveColor: Color,
    secondWaveColor: Color,
    backgroundColor: Color = colorResource(R.color.MainBG),
    firstWaveColor2: Color? = null,
    secondWaveColor2: Color? = null,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.BottomCenter
    ) {
        SlidingWave(
            heightPercentage,
            firstWaveColor,
            secondWaveColor,
            firstWaveColor2,
            secondWaveColor2,
            15.dp,
            300.dp
        )
    }
}


@Composable
fun SlidingWave(
    heightPercentage: Float,
    firstWaveColor: Color,
    secondWaveColor: Color,
    firstWaveColor2: Color?,
    secondWaveColor2: Color?,
    waveHeight: Dp = 60.dp,
    waveLength: Dp = 400.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveTransition")

    val progress1 = infiniteTransition.animateFloat(
        label = "waveOffset1",
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        )
    )

    val progress2 = infiniteTransition.animateFloat(
        label = "waveOffset2",
        initialValue = 0.9f,
        targetValue = -0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        )
    )


    Canvas(modifier = Modifier.fillMaxSize()) {
        val waveHeightPx = waveHeight.toPx()
        val waveLengthPx = waveLength.toPx()
        val startY = size.height * (1 - heightPercentage)

        val path2 = Path()
        val offset2 = progress2.value * waveLengthPx
        path2.moveTo(-waveLengthPx + offset2, startY)

        for (i in -1..(size.width / waveLengthPx).toInt() + 1) {
            path2.relativeQuadraticTo(
                waveLengthPx / 4, -waveHeightPx,
                waveLengthPx / 2, 0f
            )
            path2.relativeQuadraticTo(
                waveLengthPx / 4, waveHeightPx,
                waveLengthPx / 2, 0f
            )
        }

        path2.lineTo(size.width, size.height)
        path2.lineTo(0f, size.height)
        path2.close()
        val gradient2 = Brush.linearGradient(
            colors = listOf(
                secondWaveColor,
                secondWaveColor2 ?: secondWaveColor
            ),
            start = Offset(0f, startY),
            end = Offset(size.width, size.height)
        )
        drawPath(
            path = path2,
            brush = gradient2
        )

        val path1 = Path()
        val offset1 = progress1.value * waveLengthPx
        path1.moveTo(-waveLengthPx + offset1, startY)

        for (i in -1..(size.width / waveLengthPx).toInt() + 1) {
            path1.relativeQuadraticTo(
                waveLengthPx / 4, -waveHeightPx,
                waveLengthPx / 2, 0f
            )
            path1.relativeQuadraticTo(
                waveLengthPx / 4, waveHeightPx,
                waveLengthPx / 2, 0f
            )
        }

        path1.lineTo(size.width, size.height)
        path1.lineTo(0f, size.height)
        path1.close()


        val gradient1 = Brush.linearGradient(
            colors = listOf(
                firstWaveColor,
                firstWaveColor2 ?: firstWaveColor
            ),
            start = Offset(0f, startY),
            end = Offset(size.width, size.height)
        )

        drawPath(
            path = path1,
            brush = gradient1
        )
    }

}

