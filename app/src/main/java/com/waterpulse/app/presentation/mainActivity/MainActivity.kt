package com.waterpulse.app.presentation.mainActivity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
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
                //val route = ONBOARDING_ROUTE
                val route = if(viewModel.checkIfUserIsLoggedIn())
                    NAVIGATION_BAR_ROUTE
                else ONBOARDING_ROUTE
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

    private fun isDarkMode(): Boolean {
        val currentUiMode = resources.configuration.uiMode
        val nightModeFlag = android.content.res.Configuration.UI_MODE_NIGHT_MASK
        return (currentUiMode and nightModeFlag) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

}
