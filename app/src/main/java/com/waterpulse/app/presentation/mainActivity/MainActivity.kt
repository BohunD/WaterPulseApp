package com.waterpulse.app.presentation.mainActivity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.WavesBox
import com.waterpulse.app.presentation.navigation.MainNavigation
import com.waterpulse.app.presentation.navigationBar.NAVIGATION_BAR_ROUTE
import com.waterpulse.app.presentation.onboarding.ONBOARDING_ROUTE
import com.waterpulse.app.ui.theme.WaterPulseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: MainActivityViewModel = hiltViewModel()
            val context = LocalContext.current
            (context as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            WaterPulseTheme {
                val view = LocalView.current
                if(!view.isInEditMode){
                    SideEffect {
                        val window = (view.context as Activity).window
                        WindowCompat.setDecorFitsSystemWindows(window, false)
                        window.statusBarColor = Color.TRANSPARENT
                        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = !isDarkMode()
                    }
                }
                LaunchedEffect(Unit) {
                    viewModel.checkIfUserIsGuestOrLoggedIn()
                }
                val isLoading by viewModel.isLoading.collectAsState()
                val isGuestOrLoggedIn by viewModel.isGuestOrLoggedIn.collectAsState(initial = false)
                val route = if (isGuestOrLoggedIn) NAVIGATION_BAR_ROUTE else ONBOARDING_ROUTE

                if(isLoading){
                    Loader()
                }else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val navController = rememberNavController()
                        MainNavigation(
                            navController = navController,
                            startDestination = route
                        )
                    }
                }
            }
        }
    }

    private fun isDarkMode(): Boolean {
        val currentUiMode = resources.configuration.uiMode
        val nightModeFlag = android.content.res.Configuration.UI_MODE_NIGHT_MASK
        return (currentUiMode and nightModeFlag) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

}
@Composable
private fun Loader(){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBG)),
        contentAlignment = Alignment.Center
    ) {
        WavesBox(
            circleSize = 252.dp, heightPercentage = 0.5f,
            firstWaveColor = colorResource(R.color.GoalCalculatingWave1),
            secondWaveColor = colorResource(R.color.GoalCalculatingWave2)
        )
    }
}
