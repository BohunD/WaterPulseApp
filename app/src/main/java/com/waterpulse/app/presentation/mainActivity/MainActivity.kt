package com.waterpulse.app.presentation.mainActivity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.waterpulse.app.data.notification.MediaPlayerSingleton
import com.waterpulse.app.presentation.ads.ConsentManager
import com.waterpulse.app.presentation.navigation.MainNavigation
import com.waterpulse.app.presentation.onboarding.ONBOARDING_ROUTE
import com.waterpulse.app.ui.theme.WaterPulseTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var consentManager: ConsentManager


    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        consentManager = ConsentManager(this)
        lifecycleScope.launch {
            try {
                consentManager.setupConsent()
                setActivityContent()
            } catch (e: Exception) {
                Log.e("MainActivity", "Consent form error: ${e.message}")
                setActivityContent()
            }
        }
        super.onCreate(savedInstanceState)

    }

    private fun setActivityContent() {
        setContent {
            val viewModel: MainActivityViewModel = hiltViewModel()
            val context = LocalContext.current
            val activity = context as Activity
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

            WaterPulseTheme {
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as Activity).window
                        WindowCompat.setDecorFitsSystemWindows(window, false)
                        window.statusBarColor = Color.TRANSPARENT
                        WindowInsetsControllerCompat(
                            window,
                            window.decorView
                        ).isAppearanceLightStatusBars = !isDarkMode()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    MainNavigation(
                        mainActivityViewModel = viewModel,
                        navController = navController,
                        startDestination = ONBOARDING_ROUTE
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            MediaPlayerSingleton.mediaPlayer?.apply {
                stop()
                release()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
        MediaPlayerSingleton.mediaPlayer = null

    }

    private fun isDarkMode(): Boolean {
        val currentUiMode = resources.configuration.uiMode
        val nightModeFlag = android.content.res.Configuration.UI_MODE_NIGHT_MASK
        return (currentUiMode and nightModeFlag) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

}

