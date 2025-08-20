package com.hydroguru.app.presentation.welcomePage

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import androidx.compose.ui.zIndex
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCancellationBehavior
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.auth.GoogleAuthHelper
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.presentation.login.DashedLine
import com.hydroguru.app.presentation.profileScreen.restartApp
import com.hydroguru.app.presentation.welcomePage.viewmodel.WelcomePageContract
import com.hydroguru.app.presentation.welcomePage.viewmodel.WelcomePageViewModel
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import com.hydroguru.app.ui.mvi.collectInLaunchedEffect
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.delay

@Composable
fun WelcomePageScreen(
    onStart: () -> Unit,
    onHomeScreen: () -> Unit,
) {

    val hapticHelper = rememberHapticFeedbackHelper()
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

    val keyboardController = LocalSoftwareKeyboardController.current

    SideEffect {
        keyboardController?.hide()
    }

    val imageTranslationY = remember { Animatable(1500f) }
    val imageScale = remember { Animatable(1f) }

    val viewModel: WelcomePageViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)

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
    val activity = context as? ComponentActivity

    effect.collectInLaunchedEffect {
        when (it) {
            is WelcomePageContract.Effect.ShowToast -> Toast.makeText(
                context,
                it.message,
                Toast.LENGTH_LONG
            ).show()

            WelcomePageContract.Effect.OpenHomeScreen -> onHomeScreen()

            WelcomePageContract.Effect.OpenSelectOnboardingTypeScreen -> onStart()
        }
    }
    Box(Modifier.fillMaxSize().imePadding()) {

        Row(
            modifier = Modifier
                .zIndex(1f)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 18.dp)
                .clip(
                    CircleShape
                )
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .clickable(onClick = {event(WelcomePageContract.Event.ChangeLanguageBottomSheetVisibility(true))})
                .padding(vertical = 8.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = state.selectedLanguage.displayName,
                color = colorResource(R.color.ThemeRelatedContent),
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )

            Spacer(Modifier.width(8.dp))

            Icon(
                painter = painterResource(R.drawable.ic_chevron_down), contentDescription = null,
                modifier = Modifier.size(16.dp), tint = colorResource(R.color.ThemeRelatedContent)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.ThemeRelatedMain))
        ) {
            val screenHeight = with(LocalDensity.current) {
                LocalConfiguration.current.screenHeightDp.toDp().toPx()
            }
            Spacer(Modifier.weight(statusBarHeight.value.toFloat()))


            val preloaderLottieFireworkComposition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.firework)
            )

            var isFireworkPlaying by remember { mutableStateOf(true) }
            val preloaderFireworkProgress by animateLottieCompositionAsState(
                composition = preloaderLottieFireworkComposition,
                iterations = 1,
                isPlaying = isFireworkPlaying,
                speed = 1f,
                cancellationBehavior = LottieCancellationBehavior.OnIterationFinish
            )

            LaunchedEffect(preloaderFireworkProgress) {
                if (preloaderFireworkProgress >= 0.55f) {
                    isFireworkPlaying = false
                }
            }

            val preloaderLottieComposition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(
                    R.raw.smiling
                )
            )

            var isSmilingPlaying by remember { mutableStateOf(true) }

            val preloaderProgress by animateLottieCompositionAsState(
                preloaderLottieComposition,
                iterations = 1,
                isPlaying = isSmilingPlaying
            )

            LaunchedEffect(preloaderProgress) {
                if (preloaderProgress >= 1f) {
                    isSmilingPlaying = false
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colorResource(R.color.ThemeRelatedMain)),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                Spacer(Modifier.weight(50f))

                AnimatedVisibility(true) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 50.dp)
                            .height((screenHeight * 0.3).dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LottieAnimation(
                            composition = preloaderLottieFireworkComposition,
                            progress = preloaderFireworkProgress,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .fillMaxWidth()
                        )

                        Box(
                            Modifier
                                .padding(40.dp)
                                .clip(CircleShape)
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF22A7EF).copy(alpha = 0.2f),
                                            Color(0xFFAEE0FA).copy(alpha = 0.3f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        LottieAnimation(
                            composition = preloaderLottieComposition,
                            progress = preloaderProgress,
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .scale(1.2f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        isSmilingPlaying = false
                                        isFireworkPlaying = false
                                        isSmilingPlaying = true
                                        isFireworkPlaying = true
                                        hapticHelper.high()
                                    }),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }

                Spacer(Modifier.weight(23f))

                Text(
                    text = stringResource(R.string.welcome_page_title),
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
                    text = stringResource(R.string.welcome_page_description),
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
                        .clickable {
                            onStart()
                        },
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = stringResource(R.string.welcome_page_btn_i_am_new_here),
                        style = TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.white),
                        ),
                    )
                }

                Spacer(Modifier.weight(13f))

                Box(
                    Modifier
                        .padding(horizontal = 18.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    DashedLine()

                    Text(
                        text = stringResource(R.string.welcome_page_or),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(color = colorResource(R.color.ThemeRelatedMain))
                            .padding(horizontal = 12.dp)
                    )
                }

                Spacer(Modifier.weight(13f))

                Box(
                    modifier = Modifier
                        .padding(horizontal = 18.dp)
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(46.dp))
                        .border(
                            color = colorResource(R.color.ThemeRelatedLines),
                            width = 1.dp,
                            shape = RoundedCornerShape(46.dp)
                        )
                        .background(colorResource(R.color.ThemeRelatedMain))
                        .clickable {
                            if (activity != null) {
                                GoogleAuthHelper().signIn(activity) { credential, throwable ->
                                    event(WelcomePageContract.Event.SetLoginSource(LoginSource.GOOGLE))

                                    if (credential != null) {
                                        event.invoke(
                                            WelcomePageContract.Event.LogInWithCredential(
                                                credential
                                            )
                                        )
                                    }
                                    throwable?.printStackTrace()
                                }
                            }
                        },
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
                        text = stringResource(R.string.welcome_page_btn_i_have_account),
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.ThemeRelatedContent),
                        ),
                    )
                }

                Spacer(Modifier.weight(31f))

                BottomText(12.sp)

                Spacer(modifier = Modifier.height(bottomBarHeight + 16.dp))

            }
        }
    }
    if(state.showSelectLanguageBottomSheet){
        SelectLanguageBottomSheet(
            currentLanguagesList = state.currentLanguagesList,
            currentQuery = state.currentSelectLanguageSearchQuery,
            selectedLanguage = state.selectedLanguage,
            onSelectLanguage = {event(WelcomePageContract.Event.SelectLanguage(it))},
            onDismiss = {
                event(WelcomePageContract.Event.ChangeLanguageBottomSheetVisibility(false))
                if (state.selectedLanguage != state.initialLanguage) {
                    val rootActivity = context as? android.app.Activity
                    rootActivity?.let {
                        restartApp(it)
                    }
                }},
            onChangeQuery = {event(WelcomePageContract.Event.ChangeSelectLanguageSearchQuery(it))}
        )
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
                append(context.getString(R.string.welcome_page_by_continuing_you_agree))
            }

            withLink(LinkAnnotation.Url(termsUrl)) {
                withStyle(linkStyle) {
                    append(context.getString(R.string.welcome_page_terms_conditions))
                }
            }

            withStyle(baseStyle) {
                append(", ")
            }

            withLink(LinkAnnotation.Url(privacyUrl)) {
                withStyle(linkStyle) {
                    append(context.getString(R.string.welcome_page_privacy_policy))
                }
            }

            withStyle(baseStyle) {
                append(context.getString(R.string.welcome_page_and_acknowledge_that_this_app))
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
    ) {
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
        ) {
            Text(
                text = annotatedText,
                style = TextStyle(textAlign = TextAlign.Center),
                modifier = Modifier
                    .fillMaxWidth()
            )
        }

        Box(
            Modifier
                .align(Alignment.TopCenter)
                .width(35.dp)
                .height(27.dp)
                .background(color = colorResource(R.color.ThemeRelatedMain))
        ) {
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
    WelcomePageScreen({}) {

    }
}
