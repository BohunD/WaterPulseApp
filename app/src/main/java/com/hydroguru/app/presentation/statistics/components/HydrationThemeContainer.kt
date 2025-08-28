package com.hydroguru.app.presentation.statistics.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.presentation.statistics.LocalStateComposition

@Composable
internal fun HydrationThemeContainer() {
    val state = LocalStateComposition.current

    Text(
        modifier = Modifier
            .padding(start = 16.dp, end = 32.dp)
            .fillMaxWidth(),
        text = stringResource(R.string.statistics_hydration_theme_title),
        fontSize = 24.sp,
        color = colorResource(R.color.ThemeRelatedContent),
        fontFamily = FontFamily(Font(R.font.nunito_bold)),
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(16.dp))

    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(color = colorResource(R.color.ThemeRelatedMain))
            .padding(16.dp)
    ) {
        WaterIntakeChart(intakeByHourMap = state.intakeByHourMap, intakeGoal = state.intakeGoal)

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(
                    color = colorResource(R.color.ThemeRelatedLines),
                    width = 1.dp,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_info_filled),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color.Unspecified
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = stringResource(R.string.statistics_lower_levels_text, "13:00", "17:00"),
                color = colorResource(R.color.ThemeRelatedContent),
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.Bold,
                lineHeight = 14.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        val percentageColor = when{
            state.notificationsReactedPercent > 60 -> colorResource(R.color.GreenSuccess)
            state.notificationsReactedPercent > 30 -> colorResource(R.color.AccentsC100)
            state.notificationsReactedPercent > 10 -> colorResource(R.color.AccentsO100)
            else -> colorResource(R.color.SuccessFail100)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(
                    color = colorResource(R.color.ThemeRelatedLines),
                    width = 1.dp,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_notifications),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedContent),
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.statistics_notification_reaction),
                    color = colorResource(R.color.ThemeRelatedContent),
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold))
                )

                Spacer(Modifier.weight(1f))

                Text(
                    text = "${state.notificationsReactedPercent}%", fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    color = percentageColor,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(color = percentageColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Text(
                text = stringResource(R.string.statistics_notification_reaction_description),
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                color = colorResource(R.color.ThemeRelatedSecondary),
                lineHeight = 14.sp,
                modifier = Modifier.padding(start = 26.dp)
            )

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .fillMaxWidth()
                    .height(18.dp)
                    .background(color = colorResource(R.color.ThemeRelatedGrayOnWhite))
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .fillMaxWidth(state.notificationsReactedPercent / 100f)
                        .height(18.dp)
                        .background(color = percentageColor)
                )
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = state.notificationsReactedTimes.toString(),
                        color = colorResource(R.color.ThemeRelatedContent),
                        fontSize = 14.sp,
                        lineHeight = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.statistics_reacted),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = state.notificationsIgnoredTimes.toString(),
                        color = colorResource(R.color.ThemeRelatedContent),
                        fontSize = 14.sp,
                        lineHeight = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.statistics_ignored),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WaterIntakeChart(
    intakeByHourMap: Map<Int, Int>,
    intakeGoal: Int,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 160.dp,
) {
    val hours = intakeByHourMap.keys.sorted()
    val values = intakeByHourMap.values.toList()

    val maxValue = (values.maxOrNull() ?: 1).toFloat()
    val minValue = (values.minOrNull() ?: 0).toFloat()

    val colors = values.map { v ->
        if (v == minValue.toInt() && v < intakeGoal / 2) {
            Color(0xFFF03C3C)
        } else {
            Color(0xFF058CFA)
        }
    }

    val points = remember(intakeByHourMap) {
        hours.mapIndexed { index, hour ->
            val x = index.toFloat()
            val y = values[index].toFloat()
            x to y
        }
    }

    Column {
        Box {
            Column(
                modifier = Modifier
                    .matchParentSize()

            ) {
                repeat(5) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = 1.dp,
                        color = colorResource(R.color.ThemeRelatedLines)
                    )
                    Spacer(Modifier.weight(1f))
                }
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines)
                )
            }

            Canvas(
                modifier = modifier
                    .fillMaxWidth()
                    .height(chartHeight)
            ) {
                val width = size.width
                val height = size.height
                val stepX = width / (points.size - 1).coerceAtLeast(1)

                val normalizedPoints = points.mapIndexed { index, (_, y) ->
                    val nx = index * stepX
                    val ny =
                        height - ((y - minValue) / (maxValue - minValue).coerceAtLeast(1f)) * height
                    Offset(nx, ny)
                }

                val path = Path().apply {
                    moveTo(normalizedPoints.first().x, normalizedPoints.first().y)
                    for (i in 1 until normalizedPoints.size) {
                        val prev = normalizedPoints[i - 1]
                        val curr = normalizedPoints[i]
                        val midX = (prev.x + curr.x) / 2
                        cubicTo(
                            midX, prev.y,
                            midX, curr.y,
                            curr.x, curr.y
                        )
                    }
                    lineTo(normalizedPoints.last().x, height)
                    lineTo(normalizedPoints.first().x, height)
                    close()
                }

                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF3F8CFF).copy(alpha = 0.4f), Color.Transparent),
                        endY = height
                    )
                )

                drawPath(
                    path = Path().apply {
                        moveTo(normalizedPoints.first().x, normalizedPoints.first().y)
                        for (i in 1 until normalizedPoints.size) {
                            val prev = normalizedPoints[i - 1]
                            val curr = normalizedPoints[i]
                            val midX = (prev.x + curr.x) / 2
                            cubicTo(
                                midX, prev.y,
                                midX, curr.y,
                                curr.x, curr.y
                            )
                        }
                    },
                    brush = Brush.horizontalGradient(colors),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "08:00",
                fontSize = 12.sp,
                color = colorResource(R.color.ThemeRelatedSecondary),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Text(
                text = "12:00",
                fontSize = 12.sp,
                color = colorResource(R.color.ThemeRelatedSecondary),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Text(
                text = "16:00",
                fontSize = 12.sp,
                color = colorResource(R.color.ThemeRelatedSecondary),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Text(
                text = "20:00",
                fontSize = 12.sp,
                color = colorResource(R.color.ThemeRelatedSecondary),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Text(
                text = "00:00",
                fontSize = 12.sp,
                color = colorResource(R.color.ThemeRelatedSecondary),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

        }
    }
}