package com.waterpulse.app.presentation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import com.waterpulse.app.presentation.navigation.MainNavigation
import com.waterpulse.app.presentation.onboarding.ONBOARDING_ROUTE
import com.waterpulse.app.presentation.onboarding.OnboardingScreen
import com.waterpulse.app.ui.theme.WaterPulseTheme

class MainActivity : ComponentActivity() {
    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            (context as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            WaterPulseTheme {
                val navController = rememberNavController()
                MainNavigation(navController = navController, startDestination = ONBOARDING_ROUTE)
            }
        }
    }
}
