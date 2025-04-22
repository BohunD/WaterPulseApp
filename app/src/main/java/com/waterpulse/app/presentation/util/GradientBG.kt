package com.waterpulse.app.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.waterpulse.app.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
@Composable
fun Modifier.lightGradientBackground(blueParts: Int = 1, whiteParts: Int = 6): Modifier {
    val colorsList = mutableListOf<Color>()
    for (i in 0..<blueParts) {
        colorsList.add(colorResource(R.color.GradientBlue))
    }
    for (i in 0..<whiteParts) {
        colorsList.add(colorResource(R.color.MainBG))
    }
    return Modifier.gradientBackground(
        colors = colorsList,
        angle = 270f
    )
}

fun Modifier.gradientBackground(colors: List<Color>, angle: Float) = this.then(
    Modifier.drawBehind {
        val angleRad = angle / 180f * PI
        val x = cos(angleRad).toFloat()
        val y = sin(angleRad).toFloat()

        val radius = sqrt(size.width.pow(2) + size.height.pow(2)) / 2f
        val offset = center + Offset(x * radius, y * radius)

        val exactOffset = Offset(
            x = min(offset.x.coerceAtLeast(0f), size.width),
            y = size.height - min(offset.y.coerceAtLeast(0f), size.height),
        )

        drawRect(
            brush = Brush.linearGradient(
                colors = colors,
                start = Offset(size.width, size.height) - exactOffset,
                end = exactOffset,
            ),
            size = size,
        )
    },
)