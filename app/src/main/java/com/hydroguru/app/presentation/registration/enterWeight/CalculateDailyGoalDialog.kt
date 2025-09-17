package com.hydroguru.app.presentation.registration.enterWeight

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.zIndex
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.presentation.util.gradientBackground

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
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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
                            DialogContent(onWatchAd, onGetPro, onEnterManually)
                        }
                        Spacer(Modifier.height(11.dp))

                    }

                }
            )
        }
    )

}

@Composable
private fun DialogContent(
    onWatchAd: () -> Unit,
    onGetPro: () -> Unit,
    onEnterManually: () -> Unit,
) {
    val density = LocalDensity.current

    val screenHeightPx = with(density) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }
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
            text = stringResource(R.string.calculate_goal_dialog_title),
            style = TextStyle(
                fontSize = scaledSp(32f).sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(horizontal = 22.dp)

        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.calculate_goal_dialog_details),
            style = TextStyle(
                fontSize = scaledSp(16f).sp,
                lineHeight = scaledSp(24f).sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(horizontal = 22.dp)

        )

        Spacer(modifier = Modifier.height(28.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .zIndex(1f)
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF87F1FF))
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.paywall_free_trial),
                    style = TextStyle(
                        fontSize = scaledSp(10f).sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = Color(0xFF025560),
                    )
                )
            }

            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorResource(R.color.ThemeRelatedContent))
                    .clickable(onClick = onGetPro)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_crown_default),
                    modifier = Modifier.size(24.dp),
                    contentDescription = null,
                    tint = Color.Unspecified
                )

                Spacer(Modifier.width(8.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.calculate_goal_dialog_btn_unlock_full_title),
                        color = colorResource(R.color.ThemeRelatedMain),
                        fontSize = scaledSp(14f).sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.calculate_goal_dialog_btn_unlock_full_body),
                        color = colorResource(R.color.ThemeRelatedTertiary),
                        fontSize = scaledSp(12f).sp,
                        lineHeight = scaledSp(14f).sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600)
                    )
                }

                Spacer(Modifier.width(8.dp))

                Icon(
                    painter = painterResource(R.drawable.ic_widget_arrow_blue),
                    contentDescription = null,
                    tint = colorResource(R.color.white),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .gradientBackground(
                    colors = listOf(Color(0xFFF92E71), Color(0xFF06466E)),
                    angle = 0f
                )
                .clickable(onClick = onWatchAd)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play_rounded_outlined),
                modifier = Modifier.size(24.dp),
                contentDescription = null,
                tint = Color.White
            )

            Spacer(Modifier.width(8.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.calculate_goal_dialog_btn_watch_add_title),
                    color = colorResource(R.color.ThemeRelatedMain),
                    fontSize = scaledSp(14f).sp,
                    lineHeight = scaledSp(16f).sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700)
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.calculate_goal_dialog_btn_watch_add_body),
                    color = colorResource(R.color.white),
                    fontSize = scaledSp(12f).sp,
                    lineHeight = scaledSp(14f).sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600)
                )
            }

            Spacer(Modifier.width(8.dp))


            Icon(
                painter = painterResource(R.drawable.ic_widget_arrow_blue),
                contentDescription = null,
                tint = colorResource(R.color.white),
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = colorResource(R.color.ThemeRelatedLines)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = colorResource(R.color.ThemeRelatedGrayOnWhite))
                .clickable(onClick = onEnterManually)
                .padding(vertical = 16.dp, horizontal = 28.dp),
            verticalAlignment = Alignment . CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_edit_pen),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier.size(20.dp)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = stringResource(R.string.calculate_goal_dialog_btn_enter_manually),
                style = TextStyle(
                    fontSize = scaledSp(14f).sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Start,
                ),
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.ic_widget_arrow_blue),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier.size(16.dp)
            )
        }
    }


}


@Preview
@Composable
private fun CalculateDailyGoalDialogPreview() {
    CalculateDailyGoalDialog(onDismiss = {}, onGetPro = {}, onWatchAd = {}) { }
}

@Composable
fun scaledSp(baseSp: Float): Float {
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val scaleFactor = screenHeightDp / 800f
    return baseSp * scaleFactor
}
