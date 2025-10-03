package com.hydroguru.app.presentation.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.domain.models.PaywallStage
import com.hydroguru.app.presentation.aboutApp.aboutAppScreen
import com.hydroguru.app.presentation.aboutApp.navigateToAboutAppScreen
import com.hydroguru.app.presentation.dailygoalsettings.dailyGoalSettingsScreen
import com.hydroguru.app.presentation.dailygoalsettings.navigateToDailyGoalSettingsRoute
import com.hydroguru.app.presentation.dataprivacy.dataPrivacyScreen
import com.hydroguru.app.presentation.dataprivacy.navigateToDataPrivacyScreen
import com.hydroguru.app.presentation.historyReminders.historyRemindersScreen
import com.hydroguru.app.presentation.historyReminders.navigateToHistoryReminders
import com.hydroguru.app.presentation.homeScreen.navigateToHomeScreen
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.challengeHistoryScreen
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.navigateToChallengeHistory
import com.hydroguru.app.presentation.hydrationChallenge.hydrationTrack.hydrationTrackScreen
import com.hydroguru.app.presentation.hydrationChallenge.hydrationTrack.navigateToHydrationTrackScreen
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
import com.hydroguru.app.presentation.onboarding_2.navigateToSelectOnboardingType
import com.hydroguru.app.presentation.onboarding_2.onboardingScreen
import com.hydroguru.app.presentation.profileScreen.PROFILE_SCREEN_ROUTE
import com.hydroguru.app.presentation.profileScreen.navigateToProfileScreen
import com.hydroguru.app.presentation.profileScreen.profileScreen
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
import com.hydroguru.app.presentation.welcomePage.navigateToWelcomePage
import com.hydroguru.app.presentation.welcomePage.welcomePage
import com.hydroguru.app.presentation.widgetSettings.navigateToWidgetSettingsScreen
import com.hydroguru.app.presentation.widgetSettings.widgetSettingsScreen

@Composable
fun MainNavigation(
    navController: NavHostController,
    startDestination: String,
    mainActivityViewModel: MainActivityViewModel,
) {
    val context = LocalContext.current
    val paywallStage = mainActivityViewModel.paywallStage.collectAsState()
    val isProUser = mainActivityViewModel.isProUser.collectAsState()
    Log.d("PAYWALL_STAGE", paywallStage.value?.name.toString())
    NavHost(navController = navController, startDestination = startDestination) {
        loginScreen(
            onContinueWithGoogle = {
                navController.navigateToSelectMetricsScreen()
            },
            onHomeScreen = { navController.navigateToNavigationBar() },
            onExploreAsGuest = { navController.navigateToSelectMetricsScreen() },
        )

        enterNameScreen(
            onBack = { navController.popBackStack() },
            onNext = { navController.navigateToEnterAge() })

        enterAgeScreen(
            onBack = { navController.popBackStack() },
            { navController.navigateToEnterWeight() })

        enterWeightScreen(
            mainActivityViewModel = mainActivityViewModel,
            goBack = { navController.popBackStack() },
            onWatchAd = { navController.navigateToCalculatingGoal(it) },
            onGetPro = {
                when (paywallStage.value) {
                    PaywallStage.LIGHT -> navController.navigateToJoinPro3Screen(GetProPlace.CALCULATE_GOAL_DIALOG.name)
                    PaywallStage.NORMAL_NO_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.CALCULATE_GOAL_DIALOG.name,
                        false
                    )

                    PaywallStage.NORMAL_WITH_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.CALCULATE_GOAL_DIALOG.name
                    )

                    else -> navController.navigateToJoinPro3Screen(GetProPlace.CALCULATE_GOAL_DIALOG.name)
                }
            },
        )
        setupDailyGoalScreen(
            mainActivityViewModel,
            onBack = {navController.popBackStack()},
            onNext = {
                if (isProUser.value) {
                    navController.navigateToNavigationBar()
                    return@setupDailyGoalScreen
                }
                when (paywallStage.value) {
                    PaywallStage.LIGHT -> navController.navigateToJoinPro3Screen(GetProPlace.SETUP_DAILY_GOAL.name)
                    PaywallStage.NORMAL_NO_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.SETUP_DAILY_GOAL.name,
                        false
                    )

                    PaywallStage.NORMAL_WITH_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.SETUP_DAILY_GOAL.name
                    )

                    else -> navController.navigateToJoinPro3Screen(GetProPlace.SETUP_DAILY_GOAL.name)
                }
            },
            onHomeScreen = {
                Log.d("IS_PRO_SETUP_DAILY22", "ON_HOME")
                navController.navigateToNavigationBar()
            },
            onProfile = {
                Log.d("IS_PRO_SETUP_DAILY22", "ON PROFILE")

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
            onProfile = {
                navController.navigateToProfileScreen()
            },
            onEditDailyGoal = {
                navController.navigateToDailyGoalSettingsRoute()
            },

            onSounds = {
                navController.navigateToSoundsScreen()
            },
            onGetPro = {
                when (paywallStage.value) {
                    PaywallStage.LIGHT -> navController.navigateToJoinPro3Screen(GetProPlace.HOME.name)
                    PaywallStage.NORMAL_NO_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.HOME.name,
                        false
                    )

                    PaywallStage.NORMAL_WITH_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.HOME.name
                    )

                    else -> navController.navigateToJoinPro3Screen(GetProPlace.HOME.name)
                }
            },
            onAboutApp = { navController.navigateToAboutAppScreen() },
            onHistoryReminders = { navController.navigateToHistoryReminders(it) },
            onTips = { navController.navigateToTipsScreen(it) },
            onHydrationTrack = { navController.navigateToHydrationTrackScreen() },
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

        historyRemindersScreen(
            mainActivityViewModel = mainActivityViewModel,
            onBack = { navController.popBackStack() },
            onReminderScreen = {
                navController.navigateToNavigationBar(previousDestination = NOTIFICATIONS_ROUTE)
            },
        )
        splashScreen(
            mainActivityViewModel = mainActivityViewModel,
            onOnboarding = { navController.navigateToSelectOnboardingType() },
            onWelcomePageScreen = { navController.navigateToWelcomePage() },
            onNavigationBarScreen = { navController.navigateToNavigationBar() },
        )
        tipsScreen(mainActivityViewModel, onHide = { navController.popBackStack() })
        welcomePage(
            onHomeScreen = { navController.navigateToNavigationBar() },
            onStart = { navController.navigateToSelectOnboardingType() }
        )
        hydrationTrackScreen(
            onHistory = { navController.navigateToChallengeHistory() },
            onBack = { navController.popBackStack() },
        )
        challengeHistoryScreen { navController.popBackStack() }
        onboardingScreen(
            goToEnterWeightScreen = { navController.navigateToEnterWeight() },
            goToEnterNameScreen = { navController.navigateToEnterName() }
        )
        selectMetricsScreen {
            val previousDestination = navController.previousBackStackEntry?.destination?.route
            if (previousDestination == NAVIGATION_BAR_ROUTE) {
                navController.popBackStack()
            } else {
                navController.navigateToEnterName()
            }
        }
        joinPro2Screen(
            mainActivityViewModel = mainActivityViewModel,
            onClose = { navController.popBackStack() },
            onStart = { navController.navigateToNavigationBar() },
        )
        widgetSettingsScreen(
            onBackClicked = { navController.popBackStack() },
            onGetPro = {
                when (paywallStage.value) {
                    PaywallStage.LIGHT -> navController.navigateToJoinPro3Screen(GetProPlace.WIDGET_SETTINGS.name)
                    PaywallStage.NORMAL_NO_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.WIDGET_SETTINGS.name,
                        false
                    )

                    PaywallStage.NORMAL_WITH_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.WIDGET_SETTINGS.name
                    )

                    else -> navController.navigateToJoinPro3Screen(GetProPlace.WIDGET_SETTINGS.name)
                }
            },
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
            onCalculatingScreen = { navController.navigateToCalculatingGoal(it) },
            mainActivityViewModel = mainActivityViewModel
        )

        dataPrivacyScreen {
            navController.popBackStack()
        }

        dailyGoalSettingsScreen {
            navController.popBackStack()
        }

        profileScreen(
            mainActivityViewModel,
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
                navController.navigateToWelcomePage()
            },
            onRegistration = {
                navController.navigateToSelectMetricsScreen()
            },
            onGetPro = {
                when (paywallStage.value) {
                    PaywallStage.LIGHT -> navController.navigateToJoinPro3Screen(GetProPlace.CALCULATE_GOAL_DIALOG.name)
                    PaywallStage.NORMAL_NO_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.CALCULATE_GOAL_DIALOG.name,
                        false
                    )

                    PaywallStage.NORMAL_WITH_LIFETIME -> navController.navigateToJoinPro2Screen(
                        GetProPlace.CALCULATE_GOAL_DIALOG.name
                    )

                    else -> navController.navigateToJoinPro3Screen(GetProPlace.CALCULATE_GOAL_DIALOG.name)
                }
            },
            onAboutApp = { navController.navigateToAboutAppScreen() },
            onHomeScreen = {
                navController.navigateToHomeScreen()
            },
            onUnits = { navController.navigateToSelectMetricsScreen() },
            onWidgetSettings = { navController.navigateToWidgetSettingsScreen() },
            goBack = {navController.popBackStack()}
        )
    }
}
