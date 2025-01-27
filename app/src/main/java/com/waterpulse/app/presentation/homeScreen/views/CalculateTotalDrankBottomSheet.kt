package com.waterpulse.app.presentation.homeScreen.views

import android.view.Gravity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.CloseButtonRounded
import com.waterpulse.app.presentation.common.RoundedButtonCenterContent
import com.waterpulse.app.presentation.login.lightGradientBackground

@Composable
fun CalculateTotalDrankBottomSheet(onDismiss: ()->Unit, onSeeSuccess: ()->Unit) {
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
            val dialogWindowProvider = LocalView.current.parent as DialogWindowProvider
            dialogWindowProvider.window.setGravity(Gravity.BOTTOM)
            (LocalView.current.parent as DialogWindowProvider).window.setDimAmount(0.8f)

            Box(
                modifier = Modifier
                    .padding(  16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                DialogContent(
                    onSeeSuccess, onDismiss
                )
            }
        }
    )

}

@Composable
private fun DialogContent(
    onSeeSuccess: () -> Unit,
    onDismiss: () -> Unit
){
    Column(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 4)
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .padding(top = 16.dp), verticalAlignment = Alignment.Top
        ) {

                val preloaderLottieComposition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(
                        R.raw.glass_of_water
                    )
                )

                val preloaderProgress by animateLottieCompositionAsState(
                    preloaderLottieComposition,
                    iterations = LottieConstants.IterateForever,
                    isPlaying = true
                )

                Box(modifier = Modifier
                    .padding(start = 24.dp)
                    .weight(1f)) {
                    LottieAnimation(
                        composition = preloaderLottieComposition,
                        progress = preloaderProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(2.5f),
                        contentScale = ContentScale.Crop
                    )
                }
            CloseButtonRounded(paddingValues = PaddingValues()) {
                onDismiss()
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = stringResource(R.string.calculate_total_drunk),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.watch_a_quick_video_to_unlock_your_journey_and_see_how_far_you_ve_come),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(32.dp))
        RoundedButtonCenterContent(
            modifier = Modifier
                .clip(RoundedCornerShape(46.dp))
                .background(colorResource(R.color.PrimaryColorPrimary))
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            text = stringResource(R.string.see_success),
            textColorId = R.color.white,
            paddingValues = PaddingValues(),
            iconId = R.drawable.ic_play,
            iconHeight = 24.dp,
            iconWidth = 24.dp
        ) {
            onSeeSuccess()
        }
        Spacer(Modifier.height(40.dp))
    }
}