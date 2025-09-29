package com.hydroguru.app.presentation.mainActivity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.ads.MobileAds
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.analytics.AnalyticsManagerImpl
import com.hydroguru.app.domain.models.PushAction
import com.hydroguru.app.domain.models.PushType
import com.hydroguru.app.presentation.ads.ConsentManager
import com.hydroguru.app.presentation.navigation.MainNavigation
import com.hydroguru.app.presentation.splashScreen.SPLASH_SCREEN_ROUTE
import com.hydroguru.app.data.healthconnect.HealthConnectUtils
import com.hydroguru.app.ui.theme.HydroGuruTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    lateinit var analyticsManager: AnalyticsManager


    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        analyticsManager = AnalyticsManagerImpl(this)
        setActivityContent()
        super.onCreate(savedInstanceState)

    }


    private fun setActivityContent() {
        setContent {

            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val interval: Long = 1

            var steps by remember {
                mutableStateOf("0")
            }
            var mins by remember {
                mutableStateOf("0")
            }
            var distance by remember {
                mutableStateOf("0")
            }
            var sleepDuration by remember {
                mutableStateOf("00:00")
            }
            var weight by remember {
                mutableStateOf("0")
            }
            var exercises by remember {
                mutableStateOf("0")
            }

            var calories by remember {
                mutableStateOf("-11111")
            }

            var hydration by remember {
                mutableStateOf("0")
            }

            var showHealthConnectInstallPopup by remember {
                mutableStateOf(false)
            }

            //permission launcher for the health connect
            val requestPermissions =
                rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) { granted ->
                    if (granted.containsAll(HealthConnectUtils.PERMISSIONS)) {
                        // Permissions successfully granted , continuing with reading the data from health connect
                        scope.launch {
                            mins = HealthConnectUtils.readMinsForInterval(interval).last().metricValue
                            steps = HealthConnectUtils.readStepsForInterval(interval).last().metricValue
                            distance =
                                HealthConnectUtils.readDistanceForInterval(interval).last().metricValue
                            sleepDuration =
                                HealthConnectUtils.readSleepSessionsForInterval(interval).last().metricValue
                            weight = HealthConnectUtils.readLastWeight()?.metricValue?:"-11"
                            exercises = HealthConnectUtils.readActiveMinutesToday().metricValue
                            hydration = HealthConnectUtils.readCurrentHydration().metricValue
                            calories = HealthConnectUtils.readActiveCaloriesToday().metricValue
                        }
                    } else {
                        //permissions are rejected , redirect the users to health connect page to give permissions if the permissions page is not appearing
                        Toast.makeText(context, "Permissions are rejected", Toast.LENGTH_SHORT).show()
                    }
                }

            //checking for the Health connect availability in the device
            LaunchedEffect(key1 = true) {
                when (HealthConnectUtils.checkForHealthConnectInstalled(context)) {
                    HealthConnectClient.SDK_UNAVAILABLE -> {
                        Toast.makeText(
                            context,
                            "Health Connect client is not available for this device",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
                        //asking to install health connect if Health connect is supported but not installed
                        showHealthConnectInstallPopup = true
                    }

                    HealthConnectClient.SDK_AVAILABLE -> {
                        //checking for permissions since health connect is available
                        if (HealthConnectUtils.checkPermissions()) {
                            //permissions are available , so continue performing actions on Health Connect
                            Log.d("CONNECT_READ_MINS", HealthConnectUtils.readMinsForInterval(interval).toString())
                            mins = try{HealthConnectUtils.readMinsForInterval(interval)[0].metricValue}catch (e:Exception){
                                e.printStackTrace()
                                "0"
                            }
                            Log.d("CONNECT_READ_STEPS", HealthConnectUtils.readStepsForInterval(interval).toString())
                            steps = HealthConnectUtils.readStepsForInterval(interval)[0].metricValue
                            distance = HealthConnectUtils.readDistanceForInterval(interval)[0].metricValue
                            sleepDuration =
                                HealthConnectUtils.readSleepSessionsForInterval(interval).last().metricValue
                            weight = HealthConnectUtils.readLastWeight()?.metricValue?:"-11"
                            exercises = HealthConnectUtils.readActiveMinutesToday().metricValue
                            hydration = HealthConnectUtils.readCurrentHydration().metricValue
                            calories = HealthConnectUtils.readActiveCaloriesToday().metricValue
                            // intensity = HealthConnectUtils.readActivityIntensityToday().map { it.intensity }.toString()
                        } else {
                            //asking for permissions from Health Connect since permissions are not given already
                            requestPermissions.launch(HealthConnectUtils.PERMISSIONS)
                        }
                    }
                }
            }



            val viewModel: MainActivityViewModel = hiltViewModel()
            if (intent.getBooleanExtra("notification_click", false)) {
                val pushTypeName = intent.getStringExtra("push_type") ?: PushType.DRINK.name
                val pushType = PushType.valueOf(pushTypeName)

                analyticsManager.logPushAction(PushAction.CLICK, pushType)
                viewModel.saveNotificationReacted()
                Log.d("ANALYTICS", "App opened from notification: $pushType")
            }
            val activity = context as Activity
            viewModel.initBilling(activity)
            LaunchedEffect(Unit) {
                val consentManager = ConsentManager(this@MainActivity)
                try {
                    Log.d("MobileAds", "Initializing consent manager...")
                    viewModel.consentManager.value = consentManager

                    Log.d("MobileAds", "Calling setupConsent()...")
                    viewModel.consentManager.value?.setupConsent()

                } catch (e: Exception) {
                    Log.e("MobileAds", "Consent setup failed: ${e.message}", e)
                }

                Log.d("MobileAds", "Initializing MobileAds...")
                MobileAds.initialize(context) {
                    Log.d("MobileAds", "MobileAds initialized successfully. Loading ads...")
                    viewModel.loadAds()
                }

            }

            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

            HydroGuruTheme {
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as? Activity)?.window ?: return@SideEffect

                        WindowCompat.setDecorFitsSystemWindows(window, false)

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            // Android 14+ edge-to-edge improvements
                            window.setDecorFitsSystemWindows(false)
                            window.isStatusBarContrastEnforced = false
                            window.isNavigationBarContrastEnforced = false
                        }

                        window.statusBarColor = Color.TRANSPARENT
                        window.navigationBarColor = Color.TRANSPARENT

                        val controller = WindowInsetsControllerCompat(window, window.decorView)
                        controller.isAppearanceLightStatusBars = !isDarkMode()
                        controller.isAppearanceLightNavigationBars = !isDarkMode()
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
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
            if (showHealthConnectInstallPopup) {
                AlertDialog(
                    onDismissRequest = { showHealthConnectInstallPopup = false },
                    confirmButton = {
                        ClickableText(text = AnnotatedString("Install"),
                            onClick = {
                                showHealthConnectInstallPopup = false
                                val uriString =
                                    "market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW).apply {
                                        setPackage("com.android.vending")
                                        data = Uri.parse(uriString)
                                        putExtra("overlay", true)
                                        putExtra("callerId", this.`package`)
                                    }
                                )
                            }
                        )
                    },
                    title = {
                        Text(text = "Alert")
                    },
                    text = {
                        Text(text = "Health Connect is not installed")
                    })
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

