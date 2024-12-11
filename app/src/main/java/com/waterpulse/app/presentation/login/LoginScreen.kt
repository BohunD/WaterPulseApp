package com.waterpulse.app.presentation.login

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.hilt.navigation.compose.hiltViewModel
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginResult
import com.facebook.login.widget.LoginButton
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.login.viewmodel.LoginContract
import com.waterpulse.app.presentation.login.viewmodel.LoginViewModel
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


@Composable
fun LoginScreen(
    onContinueWithGoogle: () -> Unit,
    onContinueWithFacebook: () -> Unit,
    onExploreAsGuest: () -> Unit,
    onTermsAndConditions: () -> Unit,
    onPrivacyPolicy: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: LoginViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    effect.collectInLaunchedEffect {
        when (it) {
            is LoginContract.Effect.ShowToast -> Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
            LoginContract.Effect.OpenNextScreen -> onContinueWithGoogle()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .lightGradientBackground()
            .padding(start = 24.dp, end = 24.dp, top = 72.dp),

        ) {
        Image(
            painter = painterResource(R.drawable.ic_logo), contentDescription = null,
            modifier = Modifier
                .width(57.78048.dp)
                .height(69.dp)
        )
        Text(
            text = stringResource(R.string.login_to_continue), style = TextStyle(
                fontSize = 50.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier.padding(top = 32.dp)

        )
        GoogleSignInButton (event)
        FacebookSignInButton(onContinueWithFacebook)
        DashedLine()
        RoundedButton(
            text = stringResource(R.string.explore_as_guest),
            iconId = R.drawable.ic_guest,
            containerColorId = R.color.ThemeRelatedBG,
            textColorId = R.color.ThemeRelatedContent,
            paddingValues = PaddingValues(top = 24.dp),
            iconHeight = 24.dp,
            iconWidth = 24.dp,
            iconPaddingStart = 24.dp
        ) {
            onExploreAsGuest()
            event(LoginContract.Event.CompleteAsGuest)
        }
        Text(
            text = stringResource(R.string.if_you_continue_as_a_guest_you_may_lose_your_progress),
            modifier = Modifier
                .padding(top = 12.dp)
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
        Spacer(modifier = Modifier.weight(1f))
        BottomText(onTermsAndConditions, onPrivacyPolicy)
    }
    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.MainBG).copy(alpha = 0.8f))
        ){
            CircularProgressIndicator(color = colorResource(R.color.ThemeRelatedContent))
        }
    }
}

@Composable
private fun FacebookSignInButton(onContinueWithFacebook: () -> Unit) {
    val callbackManager = FacebookUtil.callbackManager
    val context = LocalContext.current
    RoundedButton(
        text = stringResource(R.string.continue_with_facebook),
        iconId = R.drawable.ic_facebook,
        containerColorId = R.color.BlueFacebookBtn,
        textColorId = R.color.white,
        paddingValues = PaddingValues(top = 16.dp),
        iconHeight = 22.dp,
        iconWidth = 12.dp,
        iconPaddingStart = 30.dp
    ) {
        val loginButton = LoginButton(context).apply {
            setPermissions("email")
            isEnabled = true

            registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    onSuccess(result)
                    Log.e("FB_LOG", "Login : ${result.accessToken}")
                    onContinueWithFacebook()
                }

                override fun onCancel() {
                    onCancel()
                    Log.e("FB_LOG", "Login : On Cancel")
                }

                override fun onError(error: FacebookException) {
                    onError(error)
                    Log.e("FB_LOG", "Login : ${error.localizedMessage}")
                }
            })
        }

        loginButton.performClick()

    }
}

@Composable
private fun GoogleSignInButton(
    event: (LoginContract.Event) -> Unit,
) {
    val clientId = stringResource(id = R.string.web_client_id)
    val ctx = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    RoundedButton(
        text = stringResource(R.string.continue_with_google),
        iconId = R.drawable.ic_google,
        containerColorId = R.color.RedGoogleBtn,
        textColorId = R.color.white,
        paddingValues = PaddingValues(top = 22.dp),
        iconWidth = 20.dp,
        iconHeight = 20.5.dp,
        iconPaddingStart = 26.dp
    ) {
        val gso = GetGoogleIdOption.Builder()
            .setAutoSelectEnabled(false)
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(gso)
            .build()
        val credentialManager = CredentialManager.create(ctx)

        coroutineScope.launch(Dispatchers.IO) {
            val result = try {
                credentialManager.getCredential(request = request, context = ctx)
            } catch (e: Exception) {
                e.printStackTrace()
                if (e is CancellationException) throw e
                null
            }
            result?.credential?.let {
                event(LoginContract.Event.LogInWithGoogle(it))
            }
        }
    }
}


@Composable
private fun BottomText(onTermsAndConditions: () -> Unit, onPrivacyPolicy: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GrayTextBottom(stringResource(R.string.by_continuing_you_agree_with))
        Row(
            modifier = Modifier
                .padding(bottom = 40.dp, top = 4.dp)
                .fillMaxWidth(), horizontalArrangement = Arrangement.Center
        ) {
            UnderlinedText(stringResource(R.string.terms_conditions), onTermsAndConditions)
            GrayTextBottom(stringResource(R.string.and))
            UnderlinedText(stringResource(R.string.privacy_policy), onPrivacyPolicy)
        }
    }
}


@Composable
private fun DashedLine() {
    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
    val lineColor = colorResource(R.color.ThemeRelatedLines)
    Canvas(
        Modifier
            .padding(top = 24.dp)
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
private fun GrayTextBottom(text: String) {
    Text(
        text = text,
        modifier = Modifier,
        style = TextStyle(
            fontSize = 14.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(500),
            color = colorResource(R.color.ThemeRelatedSecondary),
            textAlign = TextAlign.Center,
            letterSpacing = 0.4.sp,
        )
    )
}

@Composable
private fun UnderlinedText(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = TextStyle(
            fontSize = 14.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(500),
            color = colorResource(R.color.ThemeRelatedContent),
            textAlign = TextAlign.Center,
            letterSpacing = 0.4.sp,
            textDecoration = TextDecoration.Underline
        ),
        modifier = Modifier.clickable { onClick() }
    )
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

object FacebookUtil {
    val callbackManager by lazy {
        CallbackManager.Factory.create()
    }
}