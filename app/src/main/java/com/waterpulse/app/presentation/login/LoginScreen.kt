package com.waterpulse.app.presentation.login

import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.waterpulse.app.R
import com.waterpulse.app.auth.FacebookAuthHelper
import com.waterpulse.app.auth.GoogleAuthHelper
import com.waterpulse.app.domain.models.LoginSource
import com.waterpulse.app.presentation.common.LoadingAnimation
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.login.viewmodel.LoginContract
import com.waterpulse.app.presentation.login.viewmodel.LoginViewModel
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use


@Composable
fun LoginScreen(
    onContinueWithGoogle: () -> Unit,
    onHomeScreen: () -> Unit,
    onExploreAsGuest: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: LoginViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    effect.collectInLaunchedEffect {
        when (it) {
            is LoginContract.Effect.ShowToast -> Toast.makeText(
                context,
                it.message,
                Toast.LENGTH_LONG
            ).show()

            LoginContract.Effect.OpenNextScreen -> onContinueWithGoogle()
            LoginContract.Effect.OpenHomeScreen -> onHomeScreen()
        }
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colorResource(R.color.ThemeRelatedBg2))
            .padding(start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Spacer(Modifier.height(statusBarHeight))
        Spacer(Modifier.height(24.dp))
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
                .scale(2f)
                .width(62.53744.dp)
                .height(75.54318.dp)
        )
        /*Image(
            painter = painterResource(R.drawable.ic_logo_smile), contentDescription = null,
            modifier = Modifier
                .width(57.78048.dp)
                .height(69.dp)
        )*/
        Spacer(Modifier.height(32.dp))
        Text(
            text = stringResource(R.string.let_s_get_started),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.height(13.dp))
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

        GoogleSignInButton(event)
        Spacer(Modifier.weight(16f))
        FacebookSignInButton(event)
        Spacer(Modifier.weight(24f))
        DashedLine()
        Spacer(Modifier.weight(24f))
        RoundedButton(
            text = stringResource(R.string.explore_as_guest),
            iconId = R.drawable.ic_guest,
            containerColorId = R.color.ThemeRelatedGrayOnWhite,
            textColorId = R.color.ThemeRelatedContent,
            paddingValues = PaddingValues(),
            iconHeight = 24.dp,
            iconWidth = 24.dp,
            height = 56.dp,
            textSize = 16.sp,
            iconPaddingStart = 24.dp,
            fontWeight = FontWeight(800)
        ) {
            onExploreAsGuest()
            event(LoginContract.Event.CompleteAsGuest)
        }
        Spacer(Modifier.weight(12f))

        Text(
            text = stringResource(R.string.if_you_continue_as_a_guest_you_may_lose_your_progress),
            modifier = Modifier
                .fillMaxWidth(),
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.weight(260f))

    }
    if (state.isLoading) {
        LoadingAnimation()
    }
}


@Composable
private fun FacebookSignInButton(
    event: (LoginContract.Event) -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(46.dp))
            .border(color = colorResource(R.color.ThemeRelatedLines), width = 1.dp, shape = RoundedCornerShape(46.dp))
            .background(colorResource(R.color.ThemeRelatedMain))
            .clickable {
                if (activity != null) {
                    FacebookAuthHelper().signIn(activity) { credential, throwable ->
                        Log.w("TAG", "FacebookSignInButton: ")
                        event(LoginContract.Event.SetLoginSource(LoginSource.FACEBOOK))
                        if (credential != null) {
                            event.invoke(LoginContract.Event.LogInWithCredential(credential))
                        }
                        throwable?.printStackTrace()
                    }
                }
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


}

@Composable
private fun GoogleSignInButton(
    event: (LoginContract.Event) -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(46.dp))
            .border(color = colorResource(R.color.ThemeRelatedLines), width = 1.dp, shape = RoundedCornerShape(46.dp))
            .background(colorResource(R.color.ThemeRelatedMain))
            .clickable {
                if (activity != null) {
                    GoogleAuthHelper().signIn(activity) { credential, throwable ->
                        event(LoginContract.Event.SetLoginSource(LoginSource.GOOGLE))

                        if (credential != null) {
                            event.invoke(LoginContract.Event.LogInWithCredential(credential))
                        }
                        throwable?.printStackTrace()
                    }
                }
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

}


@Composable
private fun DashedLine() {
    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
    val lineColor = colorResource(R.color.ThemeRelatedLines)
    Canvas(
        Modifier
            .fillMaxWidth()
    ) {
        drawLine(
            color = lineColor,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            pathEffect = pathEffect,
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun Modifier.lightGradientBackground(blueParts: Int = 1, whiteParts: Int = 6): Modifier {
    val colorsList = mutableListOf<Color>()
    for (i in 0..<blueParts) {
        colorsList.add(colorResource(R.color.GradientBlue))
    }
    for (i in 0..<whiteParts) {
        colorsList.add(colorResource(R.color.MainBG))
    }
    return Modifier.gradientBackground(
        colors = colorsList,
        angle = 270f
    )
}
