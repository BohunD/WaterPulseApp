package com.hydroguru.app.presentation.onboarding_2.welcomePage

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.common.io.Files.append
import com.hydroguru.app.R
import com.hydroguru.app.presentation.joinPro.shimmerEffect
import com.hydroguru.app.presentation.util.gradientBackground
import kotlinx.coroutines.delay

@Composable
fun WelcomePageScreen(
    onStart: () -> Unit,
) {
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }

    val imageTranslationY = remember { Animatable(1500f) }
    val imageScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        delay(600)
        imageTranslationY.animateTo(
            0f,
            animationSpec = tween(durationMillis = 600, easing = EaseOutCubic)
        )
        imageScale.animateTo(
            1.1f,
            animationSpec = tween(durationMillis = 600, easing = EaseOutCubic)
        )
    }
    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedMain))
            .gradientBackground(
                colors = listOf(
                    Color(0xFF058CFA).copy(alpha = 0.6f),
                    colorResource(R.color.ThemeRelatedMain),
                    colorResource(R.color.ThemeRelatedMain),
                ),
                angle = 270f
            )
    ) {
        val screenHeight = with(LocalDensity.current) {
            LocalConfiguration.current.screenHeightDp.toDp().toPx()
        }
        Spacer(Modifier.weight(statusBarHeight.value.toFloat()))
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
                .fillMaxWidth()
                .height((screenHeight * 0.6).dp)
                .scale(1.2f),
            contentScale = ContentScale.FillWidth
        )
        /*Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = imageTranslationY.value
                    scaleX = imageScale.value
                    scaleY = imageScale.value
                }
        ) {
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
                modifier = Modifier.fillMaxWidth().height((screenHeight*0.7).dp).scale(1.2f),
                contentScale = ContentScale.FillWidth
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .align(Alignment.BottomCenter)
                    .gradientBackground(
                        colors = listOf(Color.Transparent,colorResource(R.color.ThemeRelatedMain).copy(alpha = 0.9f)),
                        angle = 270f
                    )
            )
        }*/
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.ThemeRelatedMain)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Spacer(Modifier.weight(23f))
            Text(
                text = stringResource(R.string.welcome_aboard),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.weight(12f))

            Text(
                text = stringResource(R.string.with_hudroguru_tracking_your_water_intake_has_never_been_easier_let_s_hydrate_smart),
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    textAlign = TextAlign.Center,
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            )
            Spacer(Modifier.weight(46f))

            Box(
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(46.dp))
                    .background(colorResource(R.color.PrimaryColorPrimary))
                    .fillMaxWidth()
                    .shimmerEffect()
                    .clickable {
                        onStart()
                    },
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = stringResource(R.string.let_s_start),
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                    ),
                )
            }
            Spacer(Modifier.weight(31f))
            BottomText(12.sp)
            Spacer(modifier = Modifier.height(bottomBarHeight + 20.dp))

        }
    }
}

@Composable
private fun BottomText(
    textSize: TextUnit,
) {
    val context = LocalContext.current

    val termsUrl = context.getString(R.string.terms_of_use_url)
    val privacyUrl = context.getString(R.string.privacy_policy_url)

    val contentColor = colorResource(R.color.ThemeRelatedContent)
    val secondaryColor = colorResource(R.color.ThemeRelatedSecondary)

    val annotatedText = remember {
        buildAnnotatedString {
            val baseStyle = SpanStyle(
                fontSize = textSize,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.Normal,
                color = secondaryColor,
                letterSpacing = 0.4.sp
            )

            val linkStyle = SpanStyle(
                fontSize = textSize,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.Normal,
                color = contentColor,
                textDecoration = TextDecoration.Underline,
                letterSpacing = 0.4.sp
            )

            withStyle(baseStyle) {
                append(context.getString(R.string.by_continuing_you_agree_to_our))
            }

            withLink(LinkAnnotation.Url(termsUrl)) {
                withStyle(linkStyle) {
                    append(context.getString(R.string.terms_conditions))
                }
            }

            withStyle(baseStyle) {
                append(", ")
            }

            withLink(LinkAnnotation.Url(privacyUrl)) {
                withStyle(linkStyle) {
                    append(context.getString(R.string.privacy_policy))
                }
            }

            withStyle(baseStyle) {
                append(context.getString(R.string.and_acknowledge_that_this_app_does_not_provide_medical_advice))
            }
        }
    }
Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
    Box(
        modifier = Modifier
            .padding(top = 13.dp)
            .fillMaxWidth()
            .border(
                shape = RoundedCornerShape(16.dp),
                color = colorResource(R.color.ThemeRelatedLines),
                width = 1.dp
            )
            .background(Color.Transparent)
            .padding(top = 20.dp, start = 18.dp, end = 18.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = annotatedText,
            style = TextStyle(textAlign = TextAlign.Center),
            modifier = Modifier
                .fillMaxWidth()
        )
    }

    Box(Modifier
        .align(Alignment.TopCenter)
        .width(35.dp)
        .height(27.dp)
        .background(color = colorResource(R.color.ThemeRelatedMain))){
        Icon(
            painter = painterResource(R.drawable.ic_filelock),
            contentDescription = null,
            tint = colorResource(R.color.ThemeRelatedContent),
            modifier = Modifier.size(24.dp)
        )
    }
}

}

@Preview
@Composable
fun previewWelcome() {
    WelcomePageScreen {

    }
}
