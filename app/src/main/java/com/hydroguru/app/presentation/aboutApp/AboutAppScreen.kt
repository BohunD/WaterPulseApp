package com.hydroguru.app.presentation.aboutApp


import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.presentation.aboutApp.viewmodel.AboutAppContract
import com.hydroguru.app.presentation.aboutApp.viewmodel.AboutAppViewModel
import com.hydroguru.app.presentation.dataprivacy.viewmodel.DataPrivacyContract
import com.hydroguru.app.presentation.dataprivacy.viewmodel.DataPrivacyViewModel
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.ui.mvi.use

@Composable
fun AboutAppScreen(
    onDataPrivacyScreen: () -> Unit,
    onBackPressed: () -> Unit,
) {
    val viewModel: AboutAppViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val context = LocalContext.current
    val appVersion = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                event(AboutAppContract.Event.SetEmailSenderVisibility(false))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBG))
            .padding(horizontal = 16.dp)
    ) {
        ButtonBack { onBackPressed() }
        Spacer(Modifier.weight(20f))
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
                .scale(1.8f)
                .size(58.dp)
        )
        Spacer(Modifier.weight(15f))
        Text(
            text = stringResource(R.string.about_app),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(Modifier.height(11.dp))
        Text(
            text = stringResource(R.string.hydroguru_helps_you_stay_hydrated_and_healthy_by_tracking_your_daily_water_intake_with_personalized_reminders_and_easy_to_use_features_it_s_your_perfect_companion_for_maintaining_optimal_hydration_every_day),
            modifier = Modifier.padding(start = 3.dp),
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(Modifier.weight(27f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    colorResource(R.color.ThemeRelatedMain)
                )
                .clickable {
                    event(AboutAppContract.Event.SetEmailSenderVisibility(true))
                }
                .padding(16.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_contact_email),
                modifier = Modifier.size(24.dp),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedTertiary)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.any_questions_contact_us_via_email),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.waterpulse_gmail_com),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.PrimaryColorPrimary),
                    )
                )
            }
        }
        if (false) {
            Spacer(Modifier.weight(12f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.ThemeRelatedMain)
                    )
                    .clickable {
                        onDataPrivacyScreen()
                    }
                    .padding(16.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_data_and_privacy),
                    modifier = Modifier.size(24.dp),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedTertiary)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.data_privacy_settings),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )

                Spacer(Modifier.weight(1f))

                Icon(
                    painter = painterResource(R.drawable.ic_arrow_next_gray),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedTertiary),
                    modifier = Modifier.size(20.dp)
                )

            }
        }

        Spacer(Modifier.weight(12f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    colorResource(R.color.ThemeRelatedMain)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.ThemeRelatedMain)
                    )
                    .clickable {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(context.getString(R.string.terms_of_use_url))
                        )
                        context.startActivity(intent)
                    }
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.terms_of_use),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )

                Spacer(Modifier.weight(1f))

                Icon(
                    painter = painterResource(R.drawable.ic_open_link),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedTertiary),
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.ThemeRelatedMain)
                    )
                    .clickable {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(context.getString(R.string.privacy_policy_url))
                        )
                        context.startActivity(intent)
                    }
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.privacy_policy),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )

                Spacer(Modifier.weight(1f))

                Icon(
                    painter = painterResource(R.drawable.ic_open_link),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedTertiary),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.this_app_is_not_a_medical_tool_all_information_including_tips_suggestions_and_reminders_is_for_general_informational_purposes_only_and_should_not_be_considered_medical_advice_please_consult_a_healthcare_professional_if_you_have_any_health_concerns),
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(400),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.weight(70f))
        Text(
            text = stringResource(R.string.app_version, appVersion?:"1.0"),
            modifier = Modifier.fillMaxWidth(),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,
            )
        )
        val bottomBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetBottom.toDp()
        }
        Spacer(Modifier.height(bottomBarHeight + 26.dp))
    }
    if (state.showEmailSender) {
        OpenEmailSender(ctx = context)
    }
}

@Composable
fun OpenEmailSender(ctx: Context) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(stringResource(R.string.waterpulse_gmail_com)))
        }

        ctx.startActivity(Intent.createChooser(emailIntent, "Choose an email client"))
    }
}
