package com.hydroguru.app.presentation.onboarding.welcomePage

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import com.hydroguru.app.R
import com.hydroguru.app.presentation.onboarding.toSp
import com.hydroguru.app.presentation.util.gradientBackground

@Composable
fun WelcomePageScreen(
    onStart: ()->Unit
) {
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }

    val configuration = LocalContext.current.resources.configuration
    val screenWidthPx = with(LocalDensity.current) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(LocalDensity.current) { configuration.screenHeightDp.dp.toPx() }
    val averageDimensionPx = (screenWidthPx + screenHeightPx) / 2
    val headerFontSize = (averageDimensionPx * 0.052).toSp()
    val bodyFontSize = (averageDimensionPx * 0.026).toSp()
    val buttonFontSize = (averageDimensionPx * 0.026 * 18 / 16).toSp()
    val buttonHeight = with(LocalDensity.current) {
        (screenHeightPx * 0.07).toInt().toDp()
    }
    val context = LocalContext.current
    val gradientBgColors =
        listOf(colorResource(R.color.GradientFullBlue1), colorResource(R.color.GradientFullBlue2))

    Column(modifier = Modifier
        .fillMaxSize()
        .background(colorResource(R.color.ThemeRelatedMain))) {
        Image(painter = painterResource(R.drawable.ic_logo_smile),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth()
                .gradientBackground(gradientBgColors, 270f),
            contentScale = ContentScale.FillWidth)
        Spacer(Modifier.weight(23f))
        Text(
            text = "Welcome aboard!",
            style = TextStyle(
                fontSize = headerFontSize,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.weight(12f))

        Text(
            text = stringResource(R.string.with_hudroguru_tracking_your_water_intake_has_never_been_easier_let_s_hydrate_smart),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.weight(59f))
        Box(
            modifier = Modifier
                .padding(
                    PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                    ),
                )
                .fillMaxWidth()
                .height(buttonHeight)
                .clip(RoundedCornerShape(46.dp))
                .background(colorResource(R.color.PrimaryColorPrimary))
                .clickable {
                    onStart()
                },
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = stringResource(R.string.let_s_start),
                style = TextStyle(
                    fontSize = buttonFontSize,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.white),
                ),
            )
        }
        Spacer(Modifier.weight(12f))
        BottomText(bodyFontSize, onTermsAndConditions={
//            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.terms_of_use_url)))
//            context.startActivity(intent)
        }, onPrivacyPolicy={
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.privacy_policy_url)))
            context.startActivity(intent)
        })
        Spacer(modifier = Modifier.height(bottomBarHeight+22.dp))

    }
}

@Preview
@Composable
fun prev(){
    com.hydroguru.app.presentation.onboarding_2.welcomePage.WelcomePageScreen {

    }
}


@Composable
private fun BottomText(
    textSize: TextUnit,
    onTermsAndConditions: () -> Unit,
    onPrivacyPolicy: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GrayTextBottom(stringResource(R.string.by_continuing_you_agree_with), textSize)
        Row(
            modifier = Modifier
                .padding(top = 4.dp)
                .fillMaxWidth(), horizontalArrangement = Arrangement.Center
        ) {
//            UnderlinedText(
//                stringResource(R.string.terms_conditions),
//                textSize,
//                onTermsAndConditions
//            )
//            GrayTextBottom(stringResource(R.string.and), textSize)
            UnderlinedText(stringResource(R.string.privacy_policy), textSize, onPrivacyPolicy)
        }
    }
}


@Composable
private fun GrayTextBottom(text: String, textSize: TextUnit) {
    Text(
        text = text,
        modifier = Modifier,
        style = TextStyle(
            fontSize = textSize,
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
private fun UnderlinedText(text: String, textSize: TextUnit, onClick: () -> Unit) {
    Text(
        text = text,
        style = TextStyle(
            fontSize = textSize,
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
