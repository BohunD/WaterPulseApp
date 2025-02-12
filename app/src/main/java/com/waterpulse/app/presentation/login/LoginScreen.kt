package com.waterpulse.app.presentation.login

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.auth.FacebookAuthHelper
import com.waterpulse.app.auth.GoogleAuthHelper
import com.waterpulse.app.presentation.common.LoadingAnimation
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.login.viewmodel.LoginContract
import com.waterpulse.app.presentation.login.viewmodel.LoginViewModel
import com.waterpulse.app.presentation.onboarding.toSp
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use


@Composable
fun LoginScreen(
    onContinueWithGoogle: () -> Unit,
    onHomeScreen: () -> Unit,
    onExploreAsGuest: () -> Unit,
    onTermsAndConditions: () -> Unit,
    onPrivacyPolicy: () -> Unit,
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

    val configuration = LocalContext.current.resources.configuration
    val screenWidthPx = with(LocalDensity.current) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(LocalDensity.current) { configuration.screenHeightDp.dp.toPx() }
    val averageDimensionPx = (screenWidthPx + screenHeightPx) / 2
    val headerFontSize = (averageDimensionPx * 0.081).toSp()
    val bodyFontSize = (averageDimensionPx * 0.023).toSp()
    val buttonFontSize = (averageDimensionPx * 0.026 * 18 / 16).toSp()
    val buttonHeight = with(LocalDensity.current) {
        (screenHeightPx * 0.07).toInt().toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .lightGradientBackground()
            .padding(start = 24.dp, end = 24.dp),

        ) {
        Spacer(Modifier.height(statusBarHeight))
        Spacer(Modifier.weight(37f))
        Image(
            painter = painterResource(R.drawable.ic_logo), contentDescription = null,
            modifier = Modifier
                .width(57.78048.dp)
                .height(69.dp)
        )
        Spacer(Modifier.weight(32f))
        Text(
            text = stringResource(R.string.login_to_continue),
            style = TextStyle(
                fontSize = headerFontSize,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
            ),

            )
        Spacer(Modifier.weight(22f))
        GoogleSignInButton(event, buttonHeight, buttonFontSize)
        Spacer(Modifier.weight(16f))
        FacebookSignInButton(event, buttonHeight, buttonFontSize)
        Spacer(Modifier.weight(24f))
        DashedLine()
        Spacer(Modifier.weight(24f))
        RoundedButton(
            text = stringResource(R.string.explore_as_guest),
            iconId = R.drawable.ic_guest,
            containerColorId = R.color.ThemeRelatedBG,
            textColorId = R.color.ThemeRelatedContent,
            paddingValues = PaddingValues(),
            iconHeight = 24.dp,
            iconWidth = 24.dp,
            height = buttonHeight,
            textSize = buttonFontSize,
            iconPaddingStart = 24.dp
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
                fontSize = bodyFontSize,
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
    buttonHeight: Dp,
    textSize: TextUnit,
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    RoundedButton(
        text = stringResource(R.string.continue_with_facebook),
        iconId = R.drawable.ic_facebook,
        containerColorId = R.color.BlueFacebookBtn,
        textColorId = R.color.white,
        paddingValues = PaddingValues(),
        iconHeight = 22.dp,
        iconWidth = 12.dp,
        textSize = textSize,
        height = buttonHeight,
        iconPaddingStart = 30.dp
    ) {
        if (activity != null) {
            FacebookAuthHelper().signIn(activity) { credential, throwable ->
                Log.w("TAG", "FacebookSignInButton: ")
                if (credential != null) {
                    event.invoke(LoginContract.Event.LogInWithCredential(credential))
                }
                throwable?.printStackTrace()
            }
        }
    }
}

@Composable
private fun GoogleSignInButton(
    event: (LoginContract.Event) -> Unit,
    buttonHeight: Dp,
    textSize: TextUnit,
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    RoundedButton(
        text = stringResource(R.string.continue_with_google),
        iconId = R.drawable.ic_google,
        containerColorId = R.color.RedGoogleBtn,
        textColorId = R.color.white,
        paddingValues = PaddingValues(top = 22.dp),
        iconWidth = 20.dp,
        iconHeight = 20.5.dp,
        height = buttonHeight,
        textSize = textSize,
        iconPaddingStart = 26.dp
    ) {
        if (activity != null) {
            GoogleAuthHelper().signIn(activity) { credential, throwable ->
                if (credential != null) {
                    event.invoke(LoginContract.Event.LogInWithCredential(credential))
                }
                throwable?.printStackTrace()
            }
        }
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
