package com.hydroguru.app.presentation.homeScreen.views

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun TotalDrankSection(
    volume: Int,
    selectedItem: String,
    waterMeasureName: String,
    onSelectPeriod: (String) -> Unit,
    onShareWithFriends: () -> Unit,
) {
    val periods = listOf(
        stringResource(R.string.home_statistics_option_daily),
        stringResource(R.string.home_statistics_option_weekly), stringResource(R.string.home_statistics_option_quarterly),
        stringResource(R.string.home_statistics_option_yearly), stringResource(R.string.home_statistics_option_all)
    )
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        LazyRow(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
        ) {
            item {
                Spacer(Modifier.width(11.dp))
            }
            items(periods) {
                PeriodItem(it, it == selectedItem) { onSelectPeriod(it) }
            }
        }

        Row(
            modifier = Modifier
                .padding(top = 26.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_logo_smile),
                contentDescription = null,
                modifier = Modifier.height(47.dp),
                tint = Color.Unspecified
            )
            val totalDrank = if (waterMeasureName == WaterMeasure.LITERS.name)
                volume
            else UnitConverter.millilitersToOunces(volume)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    totalDrank.toString(),
                    modifier = Modifier.padding(start = 12.dp),
                    style = TextStyle(
                        fontSize = 48.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = stringResource(if (waterMeasureName == WaterMeasure.LITERS.name) R.string.setup_goal_ml_placeholder else R.string.setup_goal_oz_placeholder),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(top = 25.dp, bottom = 24.dp)
                .clip(RoundedCornerShape(46.dp))
                .background(colorResource(R.color.ThemeRelatedWhiteOnWhite))
                .border(
                    width = 1.5.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    shape = RoundedCornerShape(46.dp)
                )
                .clickable { onShareWithFriends() },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_share),
                contentDescription = "Share",
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
                    .size(20.dp)
            )
            Text(
                text = stringResource(R.string.home_btn_share_with_friends),
                modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 14.dp, bottom = 12.dp),
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
        }
    }
}

@Composable
fun PeriodItem(text: String, isSelected: Boolean, onSelectItem: () -> Unit) {
    val hapticHelper = rememberHapticFeedbackHelper()
    if (text == "Yearly" || text == "All") {
        val strokeWidth = 2.dp
        val shape = RoundedCornerShape(46.dp)

        val infiniteTransition = rememberInfiniteTransition(label = "gradient rotation")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (1000..2000).random(), easing = LinearEasing)
            ),
            label = "angle"
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 5.dp)
                .drawBehind {
                    val strokePx = strokeWidth.toPx()

                    val angleRad = Math.toRadians(angle.toDouble())
                    val radius = hypot(size.width.toDouble(), size.height.toDouble()) / 2
                    val center = Offset(size.width / 2, size.height / 2)

                    val dx = (cos(angleRad) * radius).toFloat()
                    val dy = (sin(angleRad) * radius).toFloat()

                    val start = Offset(center.x - dx, center.y - dy)
                    val end = Offset(center.x + dx, center.y + dy)

                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors =
                            if(text=="Yearly"){
                            listOf(
                                Color(android.graphics.Color.parseColor("#1A2980")),
                                Color(android.graphics.Color.parseColor("#26D0CE"))
                            )}else{
                                listOf(
                                    Color(android.graphics.Color.parseColor("#3A1C71")),
                                    Color(android.graphics.Color.parseColor("#D76D77")),
                                    Color(android.graphics.Color.parseColor("#FFAF7B"))
                                )
                                 },
                            start = start,
                            end = end
                        ),
                        topLeft = Offset(strokePx / 2, strokePx / 2),
                        size = Size(size.width - strokePx, size.height - strokePx),
                        cornerRadius = CornerRadius(size.height / 2, size.height / 2),
                        style = Stroke(width = strokePx)
                    )
                }
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .padding(strokeWidth)
                    .clip(shape)
                    .background(
                        if (isSelected)
                            colorResource(R.color.ThemeRelatedContent)
                        else
                            colorResource(R.color.ThemeRelatedWhiteOnWhite)
                    )
                    .clickable {
                        hapticHelper.low()
                        onSelectItem()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    modifier = Modifier.padding(10.dp),
                    text = text,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(if (isSelected) R.color.ThemeRelatedMain else R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .padding(horizontal = 5.dp)
                .clip(RoundedCornerShape(46.dp))
                .background(
                    if (isSelected) colorResource(R.color.ThemeRelatedContent) else colorResource(R.color.ThemeRelatedWhiteOnWhite)
                )
                .border(
                    width = 2.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    shape = RoundedCornerShape(46.dp)
                )
                .clickable {
                    hapticHelper.low()
                    onSelectItem()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                modifier = Modifier.padding(12.dp),
                text = text,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(if (isSelected) R.color.ThemeRelatedMain else R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
        }
    }
}