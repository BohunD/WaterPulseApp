package com.hydroguru.app.presentation.util

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R

private const val LIFETIME_PLAN = "Lifetime"

private const val SIX_MONTHS_PLAN = "6"

private const val TWELVE_MONTHS_PLAN = "12"

private const val ONE_MONTH_PLAN = "1"

@Composable
fun Modifier.shimmerEffect(): Modifier {
    val infiniteTransition = rememberInfiniteTransition(label = "Shimmer Effect")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -200f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                -200f at 0
                800f at 1000
                1200f at 2000
                -200f at 3000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "Shimmer Offset"
    )
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                0f at 0
                0.2f at 200
                0.2f at 1000
                0.1f at 1300
                0f at 1700
                0f at 2000
                0f at 3000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "Shimmer Alpha"
    )
    return this.drawBehind {
        val brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color.Transparent,
                Color.White.copy(alpha = shimmerAlpha),
                Color.White.copy(alpha = shimmerAlpha),
                Color.Transparent,
            ),
            start = Offset(shimmerOffset, 0f),
            end = Offset(shimmerOffset + 150f, size.height)
        )
        drawRect(brush = brush, size = size)
    }
}

@Composable
fun StartButton(selectedPlan: String?, trialSelected: Boolean, paddingValues: PaddingValues = PaddingValues(horizontal = 24.dp), onClick: () -> Unit) {

    val annotatedString = if (selectedPlan == LIFETIME_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.paywall_1_continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string.paywall_1_lifetime_plan_lowercase))
            }

        }
    } else if (selectedPlan == ONE_MONTH_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.paywall_1_continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string.paywall_1_1_month))
            }

        }
    } else if (selectedPlan == SIX_MONTHS_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.paywall_1_continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string.paywall_2_6_months))
            }

        }
    } else if (selectedPlan == TWELVE_MONTHS_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.paywall_1_continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string.paywall_2_12_months))
            }

        }
    } else {
        buildAnnotatedString {
            append(stringResource(R.string.paywall_start_3_days))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string.paywall_free))
            }
            append(stringResource(R.string.paywall_trial))

        }
    }

    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(
                colorResource(R.color.PrimaryColorPrimary)
            )
            .clickable {
                onClick()
            }
            .shimmerEffect()
            .padding (16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = annotatedString,
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(300),
                color = Color.White,
                textAlign = TextAlign.Center
            )
        )

    }
}
