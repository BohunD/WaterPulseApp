package com.waterpulse.app.presentation.homeScreen.views

import android.view.Gravity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.login.lightGradientBackground


@Composable
internal fun NotificationsOffDialog(
    onTurnOn: () -> Unit,
    onDismiss: () -> Unit,
) {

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
                    .padding(bottom = 61.dp)
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.BlueBorderDialogs))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                DialogContent(
                    onOpenSettings = { onTurnOn() },
                    onDismiss = { onDismiss() }
                )
            }
        }
    )


}

@Composable
private fun DialogContent(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {

    val preloaderLottieComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(
            R.raw.bell
        )
    )

    val preloaderProgress by animateLottieCompositionAsState(
        preloaderLottieComposition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )


    Column(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 4)
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {

        LottieAnimation(
            composition = preloaderLottieComposition,
            progress = preloaderProgress,
            modifier = Modifier
                .padding(top = 22.dp)
                .size(86.dp)
        )


        Spacer(modifier = Modifier.height(21.dp))
        Text(
            text = stringResource(R.string.notifications_are_off),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.enable_notifications_to_set_up_your_hydration_schedule_and_receive_timely_reminders_to_stay_on_track),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center
            )
        )


        Spacer(modifier = Modifier.height(21.dp))

        RoundedButton(
            text = stringResource(R.string.turn_on_notifications),
            containerColorId = R.color.PrimaryColorPrimary,
            textColorId = R.color.white,
            paddingValues = PaddingValues(),
            textStyle = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.white)
            )
        ) {
            onOpenSettings()
            onDismiss()
        }
        Spacer(modifier = Modifier.height(8.dp))

        RoundedButton(
            text = stringResource(R.string.later),
            containerColorId = R.color.ThemeRelatedGrayOnWhite,
            textColorId = R.color.ThemeRelatedContent,
            paddingValues = PaddingValues(),
            textStyle = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
            )
        ) {
            onDismiss()
        }

        Spacer(modifier = Modifier.height(24.dp))

    }
}