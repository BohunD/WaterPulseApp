package com.hydroguru.app.presentation.registration.enterWeight

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowInsetsCompat
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.presentation.joinPro.shimmerEffect
import com.hydroguru.app.presentation.util.gradientBackground
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.ShimmerTheme
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer

@Composable
internal fun CalculateDailyGoalDialog(
    onDismiss: () -> Unit,
    onWatchAd: () -> Unit,
    onGetPro: () -> Unit,
    onEnterManually: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = {
            onDismiss()
        },
        properties = DialogProperties().let {
            DialogProperties(
                dismissOnBackPress = it.dismissOnBackPress,
                dismissOnClickOutside = it.dismissOnClickOutside,
                securePolicy = it.securePolicy,
                usePlatformDefaultWidth = false,
            )
        },
        content = {
            (LocalView.current.parent as DialogWindowProvider).window.setDimAmount(0.8f)
            Box(
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .fillMaxSize()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        onDismiss()
                    },
                content = {
                    Column(Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .clip(
                                    RoundedCornerShape(
                                        topEnd = 24.dp,
                                        topStart = 24.dp,
                                        bottomEnd = 32.dp,
                                        bottomStart = 32.dp
                                    )
                                )
                                .gradientBackground(
                                    colors = listOf(
                                        colorResource(R.color.CalculateDailyGoalBGBottom),
                                        colorResource(R.color.ThemeRelatedMain)
                                    ), angle = 270f
                                )
                                .padding(4.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topEnd = 20.dp,
                                        topStart = 20.dp,
                                        bottomEnd = 28.dp,
                                        bottomStart = 28.dp
                                    )
                                )

                        ) {
                            DialogContent(onWatchAd, onGetPro)
                        }
                        Spacer(Modifier.height(11.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onEnterManually()
                                }
                                .border(color = Color(0x1AE7E7E9), width = 1.dp, shape = RoundedCornerShape(16.dp))
                                .padding(vertical = 12.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(painter = painterResource(R.drawable.ic_edit_pen),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp))

                                Spacer(Modifier.width(6.dp))

                                Text(
                                    text = stringResource(R.string.enter_manually),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(600),
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                    )
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.prefer_to_set_your_goal_yourself_you_can_do_that_too),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(400),
                                    color = colorResource(R.color.NeurtalsAlphaL50),
                                    textAlign = TextAlign.Center,
                                )
                            )
                        }
                    }

                }
            )
        }
    )

}

@Composable
private fun DialogContent(
    onWatchAdd: () -> Unit,
    onGetPro: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .background(colorResource(R.color.ThemeRelatedMain))

            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
            },
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Spacer(modifier = Modifier.height(42.dp))
        val preloaderLottieComposition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(
                R.raw.smiling
            )
        )
        val preloaderProgress by animateLottieCompositionAsState(
            preloaderLottieComposition,
            iterations = LottieConstants.IterateForever,
            isPlaying = true
        )
        LottieAnimation(
            composition = preloaderLottieComposition,
            progress = preloaderProgress,
            modifier = Modifier
                .scale(2f)
                .size(75.dp)
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = stringResource(R.string.your_personalized_daily_water_goal),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(horizontal = 22.dp)

        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.find_out_how_much_water_you_really_need_based_on_your_lifestyle),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(horizontal = 22.dp)

        )

        Spacer(modifier = Modifier.height(18.dp))


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .clip(RoundedCornerShape(16.dp))
                .gradientBackground(
                    colors = listOf(Color(0xFFF92E71), Color(0xFF06466E)),
                    angle = 0f
                )
                .shimmerEffect()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sparkle),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )

            Spacer(Modifier.width(4.dp))

            Text(
                text = stringResource(R.string.smart_algorithm_personalized_just_for_you),
                style = TextStyle(
                    fontSize = 13.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = Color(0xFFFFFFFF),
                    textAlign = TextAlign.Center,
                )
            )
        }

        Spacer(Modifier.height(24.dp))

        IndentedDivider()

        DialogButton(
            iconId = R.drawable.ic_play_rounded_outlined,
            headerComponent = {
                Text(
                    text = stringResource(R.string.watch_add_calculate_free),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
            },
            descriptionText = stringResource(R.string.watch_a_quick_ad_to_unlock_your_personalized_goal_no_cost_no_hassle),
            showDivider = true
        ) { onWatchAdd() }

        DialogButton(
            iconId = R.drawable.ic_crown_default,
            headerComponent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF87F1FF))
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.free_trial),
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                fontWeight = FontWeight(700),
                                color = Color(0xFF025560),
                            )
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    Text(
                        text = stringResource(R.string.unlock_full_access),
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedContent),
                        )
                    )
                }

            },
            descriptionText = stringResource(R.string.instant_results_premium_features_still_unsure_start_your_free_trial_today),
            showDivider = false
        ) { onGetPro() }

        /*DialogButton(
        iconId = R.drawable.ic_edit_pen,
        text = stringResource(R.string.enter_manually),
        showLimitedOffer = false,
        iconTint = colorResource(R.color.ThemeRelatedContent),
        showDivider = false
    ) { onEnterManually() }*/
    }

}

@Composable
private fun DialogButton(
    iconId: Int,
    headerComponent: @Composable () -> Unit,
    descriptionText: String,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable (indication = null, interactionSource = null, onClick = onClick)) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconId),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                headerComponent()

                Spacer(Modifier.height(4.dp))

                Text(
                    text = descriptionText,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    )
                )
            }

            Spacer(Modifier.width(12.dp))

            Icon(
                painter = painterResource(R.drawable.ic_arrow_next_gray),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colorResource(R.color.ThemeRelatedTertiary)
            )
        }
        Spacer(Modifier.height(16.dp))
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines)
            )
        }
    }
}

@Composable
fun IndentedDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    indentWidth: Dp = 22.dp,
    indentDepth: Dp = (-4).dp,
    color: Color = colorResource(R.color.ThemeRelatedLines),
) {
    val indentWidthPx = with(LocalDensity.current) { indentWidth.toPx() }
    val indentDepthPx = with(LocalDensity.current) { indentDepth.toPx() }
    val thicknessPx = with(LocalDensity.current) { thickness.toPx() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(indentDepth + thickness)
    ) {
        val centerX = size.width / 2f
        val topY = indentDepthPx
        val path = Path().apply {
            moveTo(0f, topY)
            lineTo(centerX - indentWidthPx / 2f, topY)
            lineTo(centerX, 0f)
            lineTo(centerX + indentWidthPx / 2f, topY)
            lineTo(size.width, topY)
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = thicknessPx)
        )
    }
}

@Preview
@Composable
private fun CalculateDailyGoalDialogPreview() {
    CalculateDailyGoalDialog(onDismiss = {}, onGetPro = {}, onWatchAd = {}) { }
}