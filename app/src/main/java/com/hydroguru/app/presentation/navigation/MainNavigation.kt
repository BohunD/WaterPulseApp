package com.hydroguru.app.presentation.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.presentation.aboutApp.aboutAppScreen
import com.hydroguru.app.presentation.aboutApp.navigateToAboutAppScreen
import com.hydroguru.app.presentation.dataprivacy.dataPrivacyScreen
import com.hydroguru.app.presentation.dataprivacy.navigateToDataPrivacyScreen
import com.hydroguru.app.presentation.historyReminders.historyRemindersScreen
import com.hydroguru.app.presentation.historyReminders.navigateToHistoryReminders
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.challengeHistoryScreen
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.navigateToChallengeHistory
import com.hydroguru.app.presentation.hydrationChallenge.hydrationTrack.hydrationTrackScreen
import com.hydroguru.app.presentation.hydrationChallenge.hydrationTrack.navigateToHydrationTrackScreen
import com.hydroguru.app.presentation.joinPro.joinProScreen
import com.hydroguru.app.presentation.joinPro.navigateToJoinProScreen
import com.hydroguru.app.presentation.joinPro2.joinPro2Screen
import com.hydroguru.app.presentation.joinPro2.navigateToJoinPro2Screen
import com.hydroguru.app.presentation.joinPro3.joinPro3Screen
import com.hydroguru.app.presentation.joinPro3.navigateToJoinPro3Screen
import com.hydroguru.app.presentation.login.loginScreen
import com.hydroguru.app.presentation.login.navigateToLogin
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.navigationBar.NAVIGATION_BAR_ROUTE
import com.hydroguru.app.presentation.navigationBar.navigateToNavigationBar
import com.hydroguru.app.presentation.navigationBar.navigationBarScreen
import com.hydroguru.app.presentation.notificationsCenter.NOTIFICATIONS_ROUTE
import com.hydroguru.app.presentation.notificationsCenter.navigateToNotifications
import com.hydroguru.app.presentation.notificationsCenter.notificationsScreen
import com.hydroguru.app.presentation.onboarding_2.navigateToOnboarding
import com.hydroguru.app.presentation.onboarding_2.onboardingScreen
import com.hydroguru.app.presentation.onboarding_2.welcomePage.navigateToWelcomePage
import com.hydroguru.app.presentation.onboarding_2.welcomePage.welcomePage
import com.hydroguru.app.presentation.profileScreen.PROFILE_SCREEN_ROUTE
import com.hydroguru.app.presentation.profileSettings.navigateToProfileSettingsScreen
import com.hydroguru.app.presentation.profileSettings.profileSettingsScreen
import com.hydroguru.app.presentation.registration.calculatingGoal.CALCULATING_GOAL_ROUTE
import com.hydroguru.app.presentation.registration.calculatingGoal.calculatingGoalScreen
import com.hydroguru.app.presentation.registration.calculatingGoal.navigateToCalculatingGoal
import com.hydroguru.app.presentation.registration.enterAge.enterAgeScreen
import com.hydroguru.app.presentation.registration.enterAge.navigateToEnterAge
import com.hydroguru.app.presentation.registration.enterName.enterNameScreen
import com.hydroguru.app.presentation.registration.enterName.navigateToEnterName
import com.hydroguru.app.presentation.registration.enterWeight.enterWeightScreen
import com.hydroguru.app.presentation.registration.enterWeight.navigateToEnterWeight
import com.hydroguru.app.presentation.registration.setupDailyGoal.navigateToSetupDailyGoal
import com.hydroguru.app.presentation.registration.setupDailyGoal.setupDailyGoalScreen
import com.hydroguru.app.presentation.reminderScreen.soundsScreen.navigateToSoundsScreen
import com.hydroguru.app.presentation.reminderScreen.soundsScreen.soundsScreen
import com.hydroguru.app.presentation.selectMetrics.navigateToSelectMetricsScreen
import com.hydroguru.app.presentation.selectMetrics.selectMetricsScreen
import com.hydroguru.app.presentation.splashScreen.splashScreen
import com.hydroguru.app.presentation.tips.navigateToTipsScreen
import com.hydroguru.app.presentation.tips.tipsScreen
import com.hydroguru.app.presentation.widgetSettings.navigateToWidgetSettingsScreen
import com.hydroguru.app.presentation.widgetSettings.widgetSettingsScreen

@Composable
fun MainNavigation(
    navController: NavHostController,
    startDestination: String,
    mainActivityViewModel: MainActivityViewModel,
) {
    val context = LocalContext.current
    NavHost(navController = navController, startDestination = startDestination) {
        /*onboardingScreen(
            mainActivityViewModel = mainActivityViewModel,
            onGetPro = {
                Log.e("OnGetPro", ONBOARDING_ROUTE)
                navController.navigateToJoinProScreen(ONBOARDING_ROUTE)
            }, onSkip = {
                navController.navigateToLogin()
                navController.popBackStack(ONBOARDING_ROUTE, true)
            })*/
        loginScreen(
            onContinueWithGoogle = {
                navController.navigateToSelectMetricsScreen()
            },
            onHomeScreen = { navController.navigateToNavigationBar() },
            onExploreAsGuest = { navController.navigateToSelectMetricsScreen() },
        )
        enterNameScreen { navController.navigateToEnterAge() }
        enterAgeScreen { navController.navigateToEnterWeight() }
        enterWeightScreen(
            mainActivityViewModel = mainActivityViewModel,
            onWatchAd = { navController.navigateToCalculatingGoal(it) },
            onGetPro = { navController.navigateToJoinProScreen(GetProPlace.CALCULATE_GOAL_DIALOG.name) },
            /*onEnterManually = {
                navController.navigateToSetupDailyGoal(
                    false,
                    fromProfile = false
                )
            }*/
        )
        setupDailyGoalScreen(
            onNext = {
                navController.navigateToJoinPro2Screen(GetProPlace.SETUP_DAILY_GOAL.name)
            },
            onProfile = {
                navController.popBackStack()
            },
        )
        calculatingGoalScreen(
            mainActivityViewModel = mainActivityViewModel,
            onCancel = { navController.popBackStack() },
            onNext = { showRecommended ->
                navController.popBackStack(CALCULATING_GOAL_ROUTE, true)
                navController.navigateToSetupDailyGoal(
                    isCalculated = showRecommended,
                    fromProfile = false,
                )
            },
        )
        navigationBarScreen(
            mainActivityViewModel = mainActivityViewModel,
            onSetupDailyGoal = {
                navController.navigateToSetupDailyGoal(
                    isCalculated = false,
                    fromProfile = true,
                )
            },
            onProfileSettingsScreen = {
                navController.navigateToProfileSettingsScreen()
            },
            onLogOut = {
                navController.navigateToLogin()
            },
            onRegistration = {
                navController.navigateToSelectMetricsScreen()
            },
            onSounds = {
                navController.navigateToSoundsScreen()
            },
            onGetPro = { navController.navigateToJoinPro3Screen(GetProPlace.HOME.name) },
            onAboutApp = { navController.navigateToAboutAppScreen() },
            onHistoryReminders = { navController.navigateToHistoryReminders(it) },
            onTips = { navController.navigateToTipsScreen(it) },
            onHydrationTrack = { navController.navigateToHydrationTrackScreen() },
            onUnits = { navController.navigateToSelectMetricsScreen() },
            onWidgetSettings = { navController.navigateToWidgetSettingsScreen() },
            onNotifications = { navController.navigateToNotifications() },
        )
        aboutAppScreen(onDataPrivacyScreen = { navController.navigateToDataPrivacyScreen() }) { navController.popBackStack() }
        profileSettingsScreen(
            onBackButton = {
                navController.popBackStack(NAVIGATION_BAR_ROUTE, true)
                navController.navigateToNavigationBar(startRoute = PROFILE_SCREEN_ROUTE)
            },
            onLogin = { navController.navigateToLogin() },
        )
        soundsScreen(onBackPressed = { navController.popBackStack() })
        joinProScreen(
            onClose = { navController.popBackStack() },
            onStart = { navController.popBackStack() },
            onSetupDailyGoal = { navController.navigateToCalculatingGoal(text = context.getString(R.string.calculating_your_daily_goal)) },
            onLogin = { navController.navigateToLogin() },
            onOnboarding = {
                navController.navigateToOnboarding(4)
            },
        )
        historyRemindersScreen(
            mainActivityViewModel = mainActivityViewModel,
            onBack = { navController.popBackStack() },
            onReminderScreen = {
                navController.navigateToNavigationBar(previousDestination = NOTIFICATIONS_ROUTE)
            },
        )
        splashScreen(
            mainActivityViewModel = mainActivityViewModel,
            onOnboarding = { navController.navigateToOnboarding(0) },
            onWelcomePageScreen = { navController.navigateToWelcomePage() },
            onNavigationBarScreen = { navController.navigateToNavigationBar() },
            onEnterWeightScreen = { navController.navigateToEnterWeight() },
            onEnterAgeScreen = { navController.navigateToEnterAge() },
            onEnterNameScreen = { navController.navigateToEnterName() },
            onSelectMetricsScreen = { navController.navigateToSelectMetricsScreen() },
            onSetupDailyGoalScreen = {
                navController.navigateToSetupDailyGoal(
                    isCalculated = false,
                    fromProfile = false,
                )
            },
        )
        tipsScreen(mainActivityViewModel, onHide = { navController.popBackStack() })
        welcomePage {
            navController.navigateToOnboarding(0)
        }
        hydrationTrackScreen(
            onHistory = { navController.navigateToChallengeHistory() },
            onBack = { navController.popBackStack() },
        )
        challengeHistoryScreen { navController.popBackStack() }
        onboardingScreen(
            mainActivityViewModel = mainActivityViewModel,
            onBack = { navController.popBackStack() },
            onGetStarted = { navController.navigateToLogin() },
        )
        selectMetricsScreen {
            val previousDestination = navController.previousBackStackEntry?.destination?.route
            Log.e("PREVIOUS_BACK_STACK", navController.currentDestination.toString())
            Log.e("PREVIOUS_BACK_STACK2", NAVIGATION_BAR_ROUTE)
            if (previousDestination == NAVIGATION_BAR_ROUTE) {
                navController.popBackStack()
            } else {
                navController.navigateToEnterName()
            }
        }
        joinPro2Screen(
            onClose = { navController.popBackStack() },
            onStart = { navController.navigateToNavigationBar() },
            onOnboarding = { navController.navigateToOnboarding() },
            onLogin = { navController.navigateToLogin() },
            onSetupDailyGoal = { navController.navigateToSetupDailyGoal(false, false) },
        )
        widgetSettingsScreen(
            onBackClicked = { navController.popBackStack() },
            onGetPro = { navController.navigateToJoinPro3Screen(GetProPlace.WIDGET_SETTINGS.name) },
        )
        notificationsScreen(
            mainActivityViewModel,
            onBackClicked = { navController.navigateToNavigationBar() },
            onChallengeNotification = {
                navController.navigateToHydrationTrackScreen()
            },
            onReminder = {
                navController.navigateToNavigationBar(previousDestination = NOTIFICATIONS_ROUTE)
            },
            onTips = {},
            onStatistics = { navController.navigateToNavigationBar() },
        )

        joinPro3Screen(
            onClose = { navController.popBackStack() },
            onStart = { navController.navigateToNavigationBar() },
            onOnboarding = { navController.navigateToOnboarding() },
            onLogin = { navController.navigateToLogin() },
            onSetupDailyGoal = { navController.navigateToSetupDailyGoal(false, false) },
        )

        dataPrivacyScreen {
            navController.popBackStack()
        }
    }
}
