package com.waterpulse.app.presentation.registration.calculatingGoal

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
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
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.common.WavesBox
import com.waterpulse.app.presentation.login.lightGradientBackground
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.registration.calculatingGoal.viewmodel.CalculatingGoalViewModel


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
    LaunchedEffect(Unit) {
        viewModel.getInfo()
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
            /*if(interstitialAdLoaded && !isProUser){
                mainActivityViewModel.showInterstitialAd(activity){
                    if(text == context.getString(R.string.configuring_manual_goal_mode)) {
                        onNext(false)
                    }else{
                        onCancel()
                    }
                }
            }
            else{*/
                if(text == context.getString(R.string.configuring_manual_goal_mode)) {
                    onNext(false)
                }else{
                    onCancel()
                }
        //} //TODO TEST VERSION
        }else{
            onNext(true)
        }
    }

    Column(
        modifier = Modifier
            .lightGradientBackground()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(110f))
        Box(
            modifier = Modifier
                .size(256.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.ThemeRelatedBG)),
            contentAlignment = Alignment.Center
        ) {
            WavesBox(
                circleSize = 252.dp, heightPercentage = animatedPercentage/100f,
                firstWaveColor = colorResource(R.color.GoalCalculatingWave1),
                secondWaveColor = colorResource(R.color.GoalCalculatingWave2)
            )
        }
        Image(
            painter = painterResource(R.drawable.ic_ellipse_blurred),
            contentDescription = null,
            modifier = Modifier.width(200.dp),
            contentScale = ContentScale.FillBounds
        )

        Text(
            text = "${animatedPercentage.toInt()} %",
            style = TextStyle(
                fontSize = 70.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = Color(0xFF0a4df4),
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
        Spacer(modifier = Modifier.weight(198f))
        if(text!= stringResource(R.string.calculating_statistics)) {
            RoundedButton(
                text = stringResource(R.string.cancel),
                containerColorId = R.color.ThemeRelatedBG,
                textColorId = R.color.ThemeRelatedContent,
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


