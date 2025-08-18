package com.hydroguru.app.presentation.profileSettings.views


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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.RoundedButton

@Composable
internal fun StartFromBeginningDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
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
                    .padding(bottom = 40.dp)
                    .fillMaxWidth(0.9f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .clip(RoundedCornerShape(21.dp))
            ) {
                Box(
                    modifier = Modifier

                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x331675FF))
                        .padding(3.dp)
                        .clip(RoundedCornerShape(21.dp))
                ) {
                    DialogContent(onDismiss, onConfirm)
                }
            }
        }
    )


}

@Composable
private fun DialogContent(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {

    Column(
        modifier = Modifier
            .background(colorResource(R.color.ThemeRelatedMain))
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            val preloaderLottieComposition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(
                    R.raw.sad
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
                    .scale(1.8f)
                    .size(58.dp)
            )

        }
        Spacer(modifier = Modifier.height(21.dp))

        Text(
            text = stringResource(R.string.profile_settings_start_from_beginning_title),
            modifier = Modifier.fillMaxWidth(),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Start,
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.delete_data_dialog_body),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
        )

        Spacer(modifier = Modifier.height(16.dp))
        RowWithDot(stringResource(R.string.delete_data_dialog_body_point1))
        RowWithDot(stringResource(R.string.delete_data_dialog_body_point2))
        RowWithDot(stringResource(R.string.delete_data_dialog_body_point3))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.delete_data_dialog_confirm_text),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(21.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.weight(1f)) {
                RoundedButton(
                    text = stringResource(R.string.btn_cancel),
                    containerColorId = R.color.ThemeRelatedGrayOnWhite,
                    textColorId = R.color.ThemeRelatedContent,
                    paddingValues = PaddingValues(end = 4.dp),
                    textStyle = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                ) { onDismiss() }
            }
            Box(Modifier.weight(1f)) {
                RoundedButton(
                    text = stringResource(R.string.btn_confirm),
                    containerColorId = R.color.SuccessFail100,
                    textColorId = R.color.white,
                    paddingValues = PaddingValues(start = 4.dp),
                    textStyle = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                    )
                ) {
                    onConfirm()
                    onDismiss()
                }
            }
        }
    }
}

@Composable
private fun RowWithDot(text: String){
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = " • ",
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
    }
}