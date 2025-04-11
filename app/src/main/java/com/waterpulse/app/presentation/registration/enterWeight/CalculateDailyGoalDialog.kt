package com.waterpulse.app.presentation.registration.enterWeight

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
import com.waterpulse.app.R
import com.waterpulse.app.presentation.util.gradientBackground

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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(topEnd = 24.dp, topStart = 24.dp, bottomEnd = 32.dp, bottomStart = 32.dp))
                            .gradientBackground(
                                colors = listOf(
                                    colorResource(R.color.CalculateDailyGoalBGBottom),
                                    colorResource(R.color.CalculateDailyGoalBGBottom)
                                ), angle = 270f
                            )
                            .padding(4.dp)
                            .clip(RoundedCornerShape(topEnd = 20.dp, topStart = 20.dp, bottomEnd = 28.dp, bottomStart = 28.dp))

                            .align(Alignment.BottomCenter)
                    ) {
                        DialogContent(onWatchAd, onGetPro, onEnterManually)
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
    onEnterManually: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    Column(
        modifier = Modifier
            .background(colorResource(R.color.ThemeRelatedMain))
            .fillMaxWidth()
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
            text = stringResource(R.string.calculate_your_water_daily_goal),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(horizontal = 22.dp)

        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.we_will_calculate_your_daily_water_goal_on_our_servers_with_ai_assistant),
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
        Spacer(modifier = Modifier.height(39.dp))
        DialogButton(
            iconId = R.drawable.ic_play_rounded_outlined,
            text = stringResource(R.string.watch_add_calculate_free),
            showLimitedOffer = false,
            showDivider = true
        ) { onWatchAdd() }

        DialogButton(
            iconId = R.drawable.ic_crown_default,
            text = stringResource(R.string.get_pro),
            showLimitedOffer = true,
            showDivider = true
        ) { onGetPro() }

        DialogButton(
            iconId = R.drawable.ic_edit_pen,
            text = stringResource(R.string.enter_manually),
            showLimitedOffer = false,
            iconTint = colorResource(R.color.ThemeRelatedContent),
            showDivider = false
        ) { onEnterManually() }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun DialogButton(
    iconId: Int,
    iconTint: Color = Color.Unspecified,
    text: String,
    showLimitedOffer: Boolean = false,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }) {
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
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.weight(1f))
            if (showLimitedOffer) {
                Text(
                    text = stringResource(R.string.limited_offer),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.sf_pro)),
                        fontWeight = FontWeight(800),
                        color = Color(0xFFFFFFFF),
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            color = Color(0xFFFF455E),
                            shape = RoundedCornerShape(size = 6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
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
                    .padding(start = 48.dp)
                    .fillMaxWidth(),
                thickness = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines)
            )
        }
    }
}