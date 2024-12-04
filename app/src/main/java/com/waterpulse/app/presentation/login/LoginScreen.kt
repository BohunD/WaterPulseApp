package com.waterpulse.app.presentation.login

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.util.gradientBackground

@Composable
fun LoginScreen(
    onContinueWithGoogle: () -> Unit,
    onContinueWithFacebook: () -> Unit,
    onExploreAsGuest: () -> Unit,
    onTermsAndConditions: () -> Unit,
    onPrivacyPolicy: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.GradientBlue),
                    colorResource(R.color.MainBG),
                    colorResource(R.color.MainBG),
                    colorResource(R.color.MainBG),
                    colorResource(R.color.MainBG),
                    colorResource(R.color.MainBG),
                ),
                angle = 270f
            )
            .padding(horizontal = 24.dp)

    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo), contentDescription = null,
            modifier = Modifier
                .padding(top = 26.dp)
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
        LoginButton(
            text = stringResource(R.string.continue_with_google),
            iconId = R.drawable.ic_google,
            containerColorId = R.color.RedGoogleBtn,
            textColorId = R.color.white,
            paddingValues = PaddingValues(top = 22.dp),
            iconWidth = 20.dp,
            iconHeight = 20.5.dp,
            iconPaddingStart = 26.dp
        ) {
            onContinueWithGoogle()
        }
        LoginButton(
            text = stringResource(R.string.continue_with_facebook),
            iconId = R.drawable.ic_facebook,
            containerColorId = R.color.BlueFacebookBtn,
            textColorId = R.color.white,
            paddingValues = PaddingValues(top = 16.dp),
            iconHeight = 22.dp,
            iconWidth = 12.dp,
            iconPaddingStart = 30.dp
        ) {
            onContinueWithFacebook()
        }
        DashedLine()
        LoginButton(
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
}


@Composable
private fun BottomText(onTermsAndConditions: () -> Unit, onPrivacyPolicy: () -> Unit) {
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


@Composable
fun LoginButton(
    text: String,
    iconId: Int,
    containerColorId: Int,
    textColorId: Int,
    paddingValues: PaddingValues,
    iconHeight: Dp,
    iconWidth: Dp,
    iconPaddingStart: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxWidth()
            .clip(RoundedCornerShape(46.dp))
            .background(colorResource(containerColorId))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconId),
            tint = colorResource(textColorId),
            contentDescription = null,
            modifier = Modifier
                .padding(start = iconPaddingStart)
                .align(Alignment.CenterStart)
                .height(iconHeight)
                .width(iconWidth)
        )
        Text(
            text = text,
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                color = colorResource(textColorId),
            ),
            modifier = Modifier.padding(vertical = 16.dp)
        )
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
        modifier = Modifier
            .fillMaxWidth(),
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