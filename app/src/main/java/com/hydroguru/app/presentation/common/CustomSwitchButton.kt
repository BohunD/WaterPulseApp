package com.hydroguru.app.presentation.common

import android.annotation.SuppressLint
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun CustomSwitchButton(
    modifier: Modifier,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    thumbColor: Color = Color.White,
    backgroundColor: Color? = null,
    uncheckedBackgroundColor: Color? = null,
    offText: String = stringResource(R.string.btn_off),
    onText: String = stringResource(R.string.btn_on),
) {
    val thumbSize = 24.dp
    val width = 57.dp
    val height = 28.dp
    val checkedColor = colorResource(R.color.GradientChartBlue2)
    val uncheckedColor = colorResource(R.color.ThemeRelatedLines)
    val thumbOffset by animateDpAsState(
        targetValue = if (isChecked) width - thumbSize - 2.dp else 2.dp,
        animationSpec = TweenSpec(durationMillis = 200),
        label = "",
    )
    val hapticHelper = rememberHapticFeedbackHelper()
    Box(
        modifier =
            modifier
                .width(width)
                .height(height)
                .clip(RoundedCornerShape(24.dp))
                .then(
                    if (!isChecked) {
                        if(uncheckedBackgroundColor == null)
                        Modifier.background(uncheckedColor)
                        else Modifier.background(uncheckedBackgroundColor)
                    } else {
                        if (backgroundColor == null) {
                            Modifier.gradientBackground(
                                colors =
                                    listOf(
                                        Color(0xFF058CFA),
                                        Color(0xFF058CFA),
                                    ),
                                angle = 270f,
                            )
                        } else {
                            Modifier.background(backgroundColor)
                        }
                    },
                ).clickable {
                    hapticHelper.medium()
                    onCheckedChange(!isChecked)
                },
    ) {
        if (isChecked) {
            Text(
                text = onText,
                modifier =
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp),
                style =
                    TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                        textAlign = TextAlign.Center,
                    ),
            )
        }
        if (!isChecked) {
            Text(
                text = offText,
                modifier =
                    Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp),
                style =
                    TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    ),
            )
        }
        Box(
            modifier =
                Modifier
                    .size(thumbSize)
                    .offset(x = thumbOffset)
                    .shadow(elevation = 10.dp, shape = CircleShape, spotColor = Color.Black)
                    .clip(CircleShape)
                    .background(thumbColor)
                    .align(Alignment.CenterStart),
        )
    }
}
