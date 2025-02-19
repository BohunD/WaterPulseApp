package com.waterpulse.app.presentation.splashScreen

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.splashScreen.viewmodel.SplashScreenContract
import com.waterpulse.app.presentation.splashScreen.viewmodel.SplashScreenViewModel
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun SplashScreen(
    mainActivityViewModel: MainActivityViewModel,
    onOnboardingScreen: () -> Unit,
    onWelcomePageScreen: ()->Unit,
    onNavigationBarScreen: () -> Unit,
    onSelectMetricsScreen:()->Unit,
    onEnterNameScreen: () -> Unit,
    onEnterAgeScreen: () -> Unit,
    onEnterWeightScreen: () -> Unit,
    onSetupDailyGoalScreen: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.splashBG)),
    ) {
        val viewModel: SplashScreenViewModel = hiltViewModel()
        val (state, event, effect) = use(viewModel)
        val context = LocalContext.current
        val activity = context as Activity
        val interstitialLoaded by mainActivityViewModel.isInterstitialLoaded.collectAsState()

        var showImage by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            event(SplashScreenContract.Event.CheckIfUserIsGuestOrLoggedIn)
            showImage = true
        }
        LaunchedEffect(state.isProUser, interstitialLoaded) {
            Log.d("IS_PRO", "${state.isProUser}")
            val isLoaded = withTimeoutOrNull(5000) {
                while (!interstitialLoaded) {
                    delay(100)
                }
                true
            } ?: false

            if (isLoaded && !state.welcomeAdShowed && state.isProUser == false) {
                mainActivityViewModel.showInterstitialAd(activity) {
                    event(SplashScreenContract.Event.SetWelcomeAdShowed(true))
                }
            } else {
                event(SplashScreenContract.Event.SetWelcomeAdShowed(true))
            }
        }
        val requestPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { isGranted ->
                if (isGranted) {
                    event(SplashScreenContract.Event.EnableNotifications(true))
                } else {
                    event(SplashScreenContract.Event.EnableNotifications(false))
                    Toast.makeText(
                        context,
                        "Permission denied for notifications",
                        Toast.LENGTH_SHORT
                    )
                        .show()
                }
                event(SplashScreenContract.Event.CheckIfUserHasAllData)
            }
        )

        effect.collectInLaunchedEffect {
            when (it) {
                SplashScreenContract.Effect.OpenEnterAgeScreen -> onEnterAgeScreen()
                SplashScreenContract.Effect.OpenEnterDailyGoalScreen -> onSetupDailyGoalScreen()
                SplashScreenContract.Effect.OpenEnterNameScreen -> onEnterNameScreen()
                SplashScreenContract.Effect.OpenEnterWeightScreen -> onEnterWeightScreen()
                SplashScreenContract.Effect.OpenHomeScreen -> onNavigationBarScreen()
                SplashScreenContract.Effect.RequestPermission -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val permission = Manifest.permission.POST_NOTIFICATIONS
                        if (ContextCompat.checkSelfPermission(
                                context,
                                permission
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            requestPermissionLauncher.launch(permission)
                        } else {
                            event(SplashScreenContract.Event.CheckIfUserHasAllData)

                        }
                    } else {
                        event(SplashScreenContract.Event.CheckIfUserHasAllData)
                    }
                }

                SplashScreenContract.Effect.OpenOnboardingScreen -> onOnboardingScreen()
                SplashScreenContract.Effect.OpenWelcomePageScreen -> onWelcomePageScreen()
                SplashScreenContract.Effect.OpenSelectMetricsScreen -> onSelectMetricsScreen()
            }
        }


        AnimatedVisibility(
            visible = showImage,
            enter = fadeIn(animationSpec = tween(durationMillis = 500)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colorResource(R.color.splashBG)),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_splash_logo_foreground),
                    contentDescription = null,
                    modifier = Modifier
                        .height(260.dp)
                        .align(Alignment.Center),
                    contentScale = ContentScale.FillHeight
                )
                val infiniteTransition = rememberInfiniteTransition(label = "")
                val rotation by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 700, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ), label = ""
                )
                val bottomBarHeight = with(LocalDensity.current) {
                    WindowInsetsCompat.toWindowInsetsCompat(
                        androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                    ).systemWindowInsetBottom.toDp()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 25.dp, vertical = 40.dp)
                        .padding(bottom = bottomBarHeight)
                        .border(
                            width = 1.dp,
                            color = colorResource(R.color.ThemeRelatedLines),
                            RoundedCornerShape(46.dp)
                        )
                        .background(Color.Transparent)
                        .padding(8.dp), verticalAlignment = Alignment.CenterVertically

                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_loading), contentDescription = null,
                        modifier = Modifier
                            .size(48.dp).rotate(rotation), tint = Color.Unspecified
                    )
                    Spacer(Modifier.width(11.dp))
                    Text(
                        text = stringResource(R.string.updating_the_database),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.roboto)),
                            fontWeight = FontWeight(500),
                            color = Color(0xFFFFFFFF),

                            )
                    )

                }
            }
        }
    }
}