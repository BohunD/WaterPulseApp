package com.waterpulse.app.presentation.profileScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.CloseButtonRounded

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginBottomSheet(
    onDismiss: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    onContinueWithFacebook: () -> Unit,
) {
    val bottomSheetState =
        rememberModalBottomSheetState(skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden })
    ModalBottomSheet(
        sheetState = bottomSheetState,
        onDismissRequest = { onDismiss() },
        containerColor = colorResource(R.color.MainBG),
        scrimColor = Color.Black.copy(alpha = 0.9f),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .padding(start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(25.dp))
            Box(Modifier.fillMaxWidth()) {
                val preloaderLottieComposition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(
                        R.raw.side_looking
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
                        .align(Alignment.TopCenter)
                        .scale(1.8f)
                        .size(69.dp)
                )

                CloseButtonRounded(
                    modifier = Modifier.align(Alignment.TopEnd),
                    paddingValues = PaddingValues(end = 8.dp)
                ) { onDismiss() }
            }
            Spacer(modifier = Modifier.height(38.dp))

            Text(
                text = stringResource(R.string.let_s_get_started),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(900),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.height(13.dp))
            Text(
                text = stringResource(R.string.login_to_your_account_to_continue),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(Modifier.height(33.dp))

            Box(
                modifier = Modifier
                    .padding(horizontal = 15.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(46.dp))
                    .border(color = colorResource(R.color.ThemeRelatedLines), width = 1.dp, shape = RoundedCornerShape(46.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .clickable {
                        onContinueWithGoogle()
                        onDismiss()
                    }
                    ,
                contentAlignment = Alignment.Center
            ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_google),
                        tint = colorResource(R.color.RedGoogleBtn),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 26.dp)
                            .align(Alignment.CenterStart)
                            .height(20.5.dp)
                            .width(26.dp)
                    )

                Text(
                    text = stringResource(R.string.continue_with_google),
                    style =  TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .padding(horizontal = 15.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(46.dp))
                    .border(color = colorResource(R.color.ThemeRelatedLines), width = 1.dp, shape = RoundedCornerShape(46.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .clickable {
                        onContinueWithFacebook()
                        onDismiss()
                    }
                ,
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_facebook),
                    tint = colorResource(R.color.BlueFacebookBtn),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 26.dp)
                        .align(Alignment.CenterStart)
                        .height(25.dp)
                        .width(12.dp)
                )

                Text(
                    text = stringResource(R.string.continue_with_facebook),
                    style =  TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                )
            }
            Spacer(Modifier.height(92.dp))


        }
    }
}
