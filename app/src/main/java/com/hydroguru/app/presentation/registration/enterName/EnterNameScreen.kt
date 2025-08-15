package com.hydroguru.app.presentation.registration.enterName

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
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
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.onboarding_2.viewmodel.OnboardingContract
import com.hydroguru.app.presentation.registration.enterName.viewmodel.EnterNameContract
import com.hydroguru.app.presentation.registration.enterName.viewmodel.EnterNameViewModel
import com.hydroguru.app.ui.mvi.use

@Composable
fun EnterNameScreen(goBack: () -> Unit, onNext: () -> Unit) {
    val viewModel: EnterNameViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBg2)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
        ) {
            ButtonBack { goBack() }
            Text(
                text = stringResource(id = R.string.setup_name_steps),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(43.dp))
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(1f / 4f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(43.dp))
                    .background(colorResource(R.color.PrimaryColorPrimary))
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            text = stringResource(R.string.setup_name_title),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(1000),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.setup_name_details),
            modifier = Modifier.padding(horizontal = 24.dp),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(700),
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
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Box(Modifier.weight(4f)) {
                RoundedButton(
                    paddingValues = PaddingValues(
                        start = 24.dp,
                        top = 8.dp,
                        end = 24.dp,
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

        HorizontalDivider(
            thickness = 1.dp,
            color = colorResource(R.color.ThemeRelatedLines),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .clickable {
                    event(EnterNameContract.Event.OnSetupLaterClick)
                    onNext()
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Spacer(Modifier.size(24.dp))

            Text(
                text = stringResource(R.string.setup_name_skip),
                fontSize = 14.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Icon(
                painter = painterResource(R.drawable.ic_double_arrow_right),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colorResource(R.color.ThemeRelatedSecondary)
            )
        }

        if (!isKeyboardOpen()) {
            Spacer(modifier = Modifier.height(bottomBarHeight))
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
            autoCorrect = false,
            keyboardType = KeyboardType.Ascii,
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