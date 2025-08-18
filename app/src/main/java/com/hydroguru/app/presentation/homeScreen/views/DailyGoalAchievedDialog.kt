package com.hydroguru.app.presentation.homeScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.common.RoundedButtonCenterContent
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper

@Composable
fun DailyGoalAchievedDialog(
    isFull: Boolean,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
) {
    val hapticHelper = rememberHapticFeedbackHelper()
    LaunchedEffect(Unit) {
        hapticHelper.medium()
    }
    Dialog(
        onDismissRequest = {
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
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 60.dp)
                        .fillMaxWidth(0.9f)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        Spacer(Modifier.height(79.dp))
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .fillMaxWidth()
                                .border(
                                    width = 3.dp,
                                    color = colorResource(R.color.PrimaryColorPrimaryBG),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .gradientBackground(
                                    listOf(
                                        colorResource(R.color.GradientBlue),
                                        colorResource(R.color.MainBG),
                                        colorResource(R.color.MainBG),
                                        colorResource(R.color.MainBG),
                                    ), angle = 270f
                                )
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val text =
                                if (isFull) stringResource(R.string.home_daily_goal_achieved_title) else stringResource(
                                    R.string.home_half_daily_goal_achieved_title
                                )
                            Text(
                                text = text,
                                modifier = Modifier.padding(top = 130.dp),
                                style = TextStyle(
                                    fontSize = 32.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                    fontWeight = FontWeight(900),
                                    color = colorResource(R.color.ThemeRelatedContent),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            Text(
                                text = stringResource(R.string.home_goal_achieved_share_with_fiends),
                                modifier = Modifier.padding(top = 7.dp),
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(600),
                                    color = colorResource(R.color.ThemeRelatedContent),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(Modifier.height(30.dp))
                            RoundedButton(
                                text = stringResource(R.string.home_goal_achieved_great_btn),
                                paddingValues = PaddingValues(),
                                textColorId = R.color.white,
                                containerColorId = R.color.PrimaryColorPrimary
                            ) { onDismiss() }

                            Spacer(modifier = Modifier.height(12.dp))
                            RoundedButtonCenterContent(
                                modifier = Modifier.background(color = colorResource(R.color.ThemeRelatedLines)),
                                text = stringResource(R.string.home_btn_share_with_friends),
                                paddingValues = PaddingValues(),
                                textColorId = R.color.ThemeRelatedContent,
                                iconId = R.drawable.ic_share,
                                iconWidth = 20.dp,
                                iconHeight = 20.dp
                            ) {
                                onShare()
                                onDismiss()
                            }
                            Spacer(modifier = Modifier.height(24.dp))

                        }
                    }
                    val imageId = if (isFull)
                        R.drawable.cup_golden
                    else R.drawable.cup_silver
                    Image(
                        painter = painterResource(imageId),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(180.dp)
                    )
                }
                if(isFull)
                    AnimatedPreloader(Modifier.fillMaxSize())
            }
        }
    )

}

@Composable
fun AnimatedPreloader(modifier: Modifier = Modifier) {
    val preloaderLottieComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(
            R.raw.confeti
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
        modifier = modifier
    )
}

