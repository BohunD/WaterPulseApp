package com.hydroguru.app.presentation.registration.calculatingGoal

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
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
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.common.WavesBox
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.registration.calculatingGoal.viewmodel.CalculatingGoalViewModel
import com.hydroguru.app.presentation.util.gradientBackground


@Composable
fun CalculatingGoalScreen(mainActivityViewModel: MainActivityViewModel, text: String, onNext: (Boolean) -> Unit, onCancel: () -> Unit) {
    val viewModel: CalculatingGoalViewModel = hiltViewModel()
    var targetPercentage by remember { mutableFloatStateOf(0f) }
    val animatedPercentage by androidx.compose.animation.core.animateFloatAsState(
        targetValue = targetPercentage,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 500),
        label = "animatedPercentage"
    )
    val context = LocalContext.current
    val activity = context as Activity
    val interstitialAdLoaded by mainActivityViewModel.isInterstitialLoaded.collectAsState()
    val showAd by viewModel.showAd.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.getInfo()
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    val isProUser by viewModel.isProUser.collectAsState()
    LaunchedEffect(Unit) {
        val durationMillis = 5000
        val stepMillis = 100
        val steps = durationMillis / stepMillis
        repeat(steps) {
            targetPercentage = ((it + 1) * 100f / steps)
            kotlinx.coroutines.delay(stepMillis.toLong())
        }
        targetPercentage = 100f
        if(text == context.getString(R.string.configuring_manual_goal_mode) || text==context.getString(R.string.calculating_statistics)){
            if(interstitialAdLoaded && !isProUser && showAd){
                mainActivityViewModel.trackAdShown(
                    AnalyticsEvent.AdPlace.GOAL_CALCULATION,
                    AnalyticsEvent.AdType.INTERSTITIAL
                )
                mainActivityViewModel.showInterstitialAd(activity){
                    if(text == context.getString(R.string.configuring_manual_goal_mode)) {
                        onNext(false)
                    }else{
                        onCancel()
                    }
                }
            }
            else{
                if(text == context.getString(R.string.configuring_manual_goal_mode)) {
                    onNext(false)
                }else{
                    onCancel()
                }
        }
        }else{
            onNext(true)
        }
    }
Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF22A7EF),
                        Color(0xFFAEE0FA),
                    ),
                    center = Offset(x = 700f, y = 350f),
                    radius = 1000f
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(statusBarHeight))
        Spacer(Modifier.weight(206f))
        Column(
            modifier = Modifier
                .weight(600f)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(colorResource(R.color.ThemeRelatedBg2))
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(205f))

            Text(
                text = "${animatedPercentage.toInt()} %",
                style = TextStyle(
                    fontSize = 70.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = Color(0xFF058CFA),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 20.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(400),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.weight(177f))
            if (text != stringResource(R.string.calculating_statistics)) {
                RoundedButton(
                    text = stringResource(R.string.cancel),
                    containerColorId = R.color.ThemeRelatedBG,
                    textColorId = R.color.ThemeRelatedContent,
                    fontWeight = FontWeight(800),
                    paddingValues = PaddingValues(horizontal = 24.dp),
                ) {
                    onCancel()
                }
            }
            val bottomBarHeight = with(LocalDensity.current) {
                WindowInsetsCompat.toWindowInsetsCompat(
                    androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                ).systemWindowInsetBottom.toDp()
            }
            Spacer(modifier = Modifier.height(32.dp))
            Spacer(Modifier.height(bottomBarHeight))

        }
    }
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(64f))
        Box(
            modifier = Modifier
                .size(256.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.ThemeRelatedBG)),
            contentAlignment = Alignment.Center
        ) {

            Box(
                modifier = Modifier
                    .size(275.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.ThemeRelatedBG))
                    .border(2.dp, colorResource(R.color.ThemeRelatedLines), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val circleGradientColors = listOf(
                    colorResource(R.color.CircleGradientColor1),
                    colorResource(R.color.CircleGradientColor2),
                    colorResource(R.color.CircleGradientColor2),
                    colorResource(R.color.CircleGradientColor3)
                )
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedLines).copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(236.dp)
                            .clip(CircleShape)
                            .gradientBackground(colors = circleGradientColors, angle = -25f),
                        contentAlignment = Alignment.Center
                    ) {

                        Box(
                            modifier = Modifier
                                .size(232.dp)
                                .clip(CircleShape)
                                .background(colorResource(R.color.ThemeRelatedBG)),
                            contentAlignment = Alignment.Center
                        ) {
                            WavesBox(
                                circleSize = 232.dp,
                                heightPercentage = animatedPercentage / 100f,
                                firstWaveColor = colorResource(R.color.WaterIntakeTodayFirstWave1),
                                secondWaveColor = colorResource(R.color.WaterIntakeTodaySecondWave1),
                                backgroundColor = colorResource(R.color.ThemeRelatedBG),
                                firstWaveColor2 = colorResource(R.color.WaterIntakeTodayFirstWave2),
                                secondWaveColor2 = colorResource(R.color.WaterIntakeTodaySecondWave2),
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(270f))

    }
}
}


