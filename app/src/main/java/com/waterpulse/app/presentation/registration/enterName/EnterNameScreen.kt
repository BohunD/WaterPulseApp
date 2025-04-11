package com.waterpulse.app.presentation.registration.enterName

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.registration.enterName.viewmodel.EnterNameContract
import com.waterpulse.app.presentation.registration.enterName.viewmodel.EnterNameViewModel
import com.waterpulse.app.ui.mvi.use

@Composable
fun EnterNameScreen(onNext: () -> Unit) {
    val viewModel: EnterNameViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    Box(modifier = Modifier.fillMaxSize()) {
        val statusBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetTop.toDp()
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {

            Spacer(Modifier.height(statusBarHeight + 23.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 50.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    modifier = Modifier
                        .height(40.dp)
                        .alpha(0.2f),
                    contentDescription = null,
                    painter = painterResource(R.drawable.ic_calculator),
                    tint = Color.White
                )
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
                        .scale(1.6f)
                        .size(56.dp)
                )
                Icon(
                    modifier = Modifier
                        .height(40.dp)
                        .alpha(0.2f),
                    contentDescription = null,
                    painter = painterResource(R.drawable.ic_calendar_outlined),
                    tint = Color.White
                )
            }
            Spacer(Modifier.height(19.dp))


            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(colorResource(R.color.ThemeRelatedBg2))
                    .padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.complete_registration),
                    modifier = Modifier.padding(top = 14.dp),
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(1000),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = stringResource(R.string.enter_your_name),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )

                Spacer(Modifier.weight(1f))
                InputNameTextField(state, event)
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Box(Modifier.weight(4f)) {
                        RoundedButton(
                            paddingValues = PaddingValues(
                                start = 24.dp,
                                top = 8.dp,
                                end = 24.dp,
                                //bottom = 40.dp
                            ),
                            containerColorId = if (state.buttonEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedTertiary,
                            textColorId = if (state.buttonEnabled) R.color.white else R.color.ThemeRelatedSecondary,
                            text = stringResource(R.string.next),
                        ) {
                            if (state.buttonEnabled) {
                                onNext()
                                event(EnterNameContract.Event.SaveName)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                }
                Spacer(modifier = Modifier.height(24.dp))
                if (!isKeyboardOpen()) {
                    Spacer(modifier = Modifier.height(bottomBarHeight))
                }

            }
        }
        Box(modifier = Modifier
            .padding(top = statusBarHeight + 83.dp)
            .align(Alignment.TopCenter)) {

            Text(
                text = stringResource(R.string._welcome),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.padding(top = 3.dp)
                    .shadow( shape = CircleShape, elevation = 4.dp, spotColor = Color.Black, ambientColor = Color.Black)
                    //.shadow(elevation = 4.dp, spotColor = Color(0x0A000000), ambientColor = Color(0x0A000000))
                    .clip(CircleShape)
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .rotate(45f)
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun InputNameTextField(
    state: EnterNameContract.State,
    event: (EnterNameContract.Event) -> Unit,
) {

    val focusRequester = FocusRequester()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }
    TextField(
        value = state.currentName,
        onValueChange = { event(EnterNameContract.Event.SetName(it)) },
        colors = TextFieldDefaults.colors().copy(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = if (state.currentName.isEmpty()) Color.Transparent else colorResource(
                R.color.ThemeRelatedContent
            )
        ),
        maxLines = 1,
        singleLine = true,
        placeholder = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.your_name),
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedTertiary),
                        textAlign = TextAlign.Center
                    )
                )
            }

        },
        textStyle = TextStyle(
            fontSize = 32.sp,
            fontFamily = FontFamily(Font(R.font.raleway_bold)),
            fontWeight = FontWeight(900),
            color = colorResource(R.color.ThemeRelatedContent),
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words
        ),
        keyboardActions = KeyboardActions(
            onDone = { keyboardController?.hide() }
        ),
        modifier = Modifier.focusRequester(focusRequester)

    )
}

@Composable
fun isKeyboardOpen(): Boolean {
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    return imeBottom > 0
}