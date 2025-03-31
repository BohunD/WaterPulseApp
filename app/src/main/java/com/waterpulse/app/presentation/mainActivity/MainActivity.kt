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
import com.waterpulse.app.data.analytics.AnalyticsManager
import com.waterpulse.app.domain.models.PushAction
import com.waterpulse.app.domain.models.PushType
import com.waterpulse.app.presentation.ads.ConsentManager
import com.waterpulse.app.presentation.navigation.MainNavigation
import com.waterpulse.app.presentation.splashScreen.SPLASH_SCREEN_ROUTE
import com.waterpulse.app.ui.theme.WaterPulseTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var consentManager: ConsentManager
    lateinit var analyticsManager: AnalyticsManager

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        analyticsManager = AnalyticsManager(this)
        consentManager = ConsentManager(this)
        lifecycleScope.launch {
            try {
                consentManager.setupConsent()
            } catch (e: Exception) {
                Log.e("MainActivity", "Consent form error: ${e.message}")
            }
            setActivityContent()
        }
        super.onCreate(savedInstanceState)

    }

    private fun setActivityContent() {

        if (intent.getBooleanExtra("notification_click", false)) {
            val pushTypeName = intent.getStringExtra("push_type") ?: PushType.SMALL.name
            val pushType = PushType.valueOf(pushTypeName)

            analyticsManager.logPushAction(PushAction.CLICK, pushType)
            Log.d("ANALYTICS", "App opened from notification: $pushType")
        }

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
                        startDestination = SPLASH_SCREEN_ROUTE
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        /*try {
            MediaPlayerSingleton.mediaPlayer?.apply {
                stop()
                release()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
        MediaPlayerSingleton.mediaPlayer = null*/

    }

    private fun isDarkMode(): Boolean {
        val currentUiMode = resources.configuration.uiMode
        val nightModeFlag = android.content.res.Configuration.UI_MODE_NIGHT_MASK
        return (currentUiMode and nightModeFlag) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

}

