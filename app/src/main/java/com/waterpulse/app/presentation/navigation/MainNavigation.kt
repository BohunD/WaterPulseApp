package com.waterpulse.app.presentation.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.GetProPlace
import com.waterpulse.app.presentation.aboutApp.aboutAppScreen
import com.waterpulse.app.presentation.aboutApp.navigateToAboutAppScreen
import com.waterpulse.app.presentation.historyReminders.HISTORY_REMINDERS_SCREEN_ROUTE
import com.waterpulse.app.presentation.historyReminders.historyRemindersScreen
import com.waterpulse.app.presentation.historyReminders.navigateToHistoryReminders
import com.waterpulse.app.presentation.hydrationChallenge.challengeHistory.challengeHistoryScreen
import com.waterpulse.app.presentation.hydrationChallenge.challengeHistory.navigateToChallengeHistory
import com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.hydrationTrackScreen
import com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.navigateToHydrationTrackScreen
import com.waterpulse.app.presentation.joinPro.joinProScreen
import com.waterpulse.app.presentation.joinPro.navigateToJoinProScreen
import com.waterpulse.app.presentation.joinPro2.joinPro2Screen
import com.waterpulse.app.presentation.joinPro2.navigateToJoinPro2Screen
import com.waterpulse.app.presentation.login.loginScreen
import com.waterpulse.app.presentation.login.navigateToLogin
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.navigationBar.NAVIGATION_BAR_ROUTE
import com.waterpulse.app.presentation.navigationBar.navigateToNavigationBar
import com.waterpulse.app.presentation.navigationBar.navigationBarScreen
import com.waterpulse.app.presentation.notificationsCenter.NOTIFICATIONS_ROUTE
import com.waterpulse.app.presentation.notificationsCenter.navigateToNotifications
import com.waterpulse.app.presentation.notificationsCenter.notificationsScreen
import com.waterpulse.app.presentation.onboarding_2.navigateToOnboarding
import com.waterpulse.app.presentation.onboarding_2.onboardingScreen
import com.waterpulse.app.presentation.onboarding_2.welcomePage.navigateToWelcomePage
import com.waterpulse.app.presentation.onboarding_2.welcomePage.welcomePage
import com.waterpulse.app.presentation.profileScreen.PROFILE_SCREEN_ROUTE
import com.waterpulse.app.presentation.profileSettings.navigateToProfileSettingsScreen
import com.waterpulse.app.presentation.profileSettings.profileSettingsScreen
import com.waterpulse.app.presentation.registration.calculatingGoal.CALCULATING_GOAL_ROUTE
import com.waterpulse.app.presentation.registration.calculatingGoal.calculatingGoalScreen
import com.waterpulse.app.presentation.registration.calculatingGoal.navigateToCalculatingGoal
import com.waterpulse.app.presentation.registration.enterAge.enterAgeScreen
import com.waterpulse.app.presentation.registration.enterAge.navigateToEnterAge
import com.waterpulse.app.presentation.registration.enterName.enterNameScreen
import com.waterpulse.app.presentation.registration.enterName.navigateToEnterName
import com.waterpulse.app.presentation.registration.enterWeight.enterWeightScreen
import com.waterpulse.app.presentation.registration.enterWeight.navigateToEnterWeight
import com.waterpulse.app.presentation.registration.setupDailyGoal.navigateToSetupDailyGoal
import com.waterpulse.app.presentation.registration.setupDailyGoal.setupDailyGoalScreen
import com.waterpulse.app.presentation.reminderScreen.soundsScreen.navigateToSoundsScreen
import com.waterpulse.app.presentation.reminderScreen.soundsScreen.soundsScreen
import com.waterpulse.app.presentation.selectMetrics.navigateToSelectMetricsScreen
import com.waterpulse.app.presentation.selectMetrics.selectMetricsScreen
import com.waterpulse.app.presentation.splashScreen.splashScreen
import com.waterpulse.app.presentation.tips.navigateToTipsScreen
import com.waterpulse.app.presentation.tips.tipsScreen
import com.waterpulse.app.presentation.widgetSettings.navigateToWidgetSettingsScreen
import com.waterpulse.app.presentation.widgetSettings.widgetSettingsScreen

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

            })
        calculatingGoalScreen(
            mainActivityViewModel = mainActivityViewModel,
            onCancel = { navController.popBackStack() },
            onNext = { showRecommended ->
                navController.popBackStack(CALCULATING_GOAL_ROUTE, true)
                navController.navigateToSetupDailyGoal(
                    isCalculated = showRecommended,
                    fromProfile = false
                )

            })
        navigationBarScreen(
            mainActivityViewModel = mainActivityViewModel,
            onSetupDailyGoal = {
                navController.navigateToSetupDailyGoal(
                    isCalculated = false,
                    fromProfile = true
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
            onGetPro = { navController.navigateToJoinProScreen(it) },
            onAboutApp = { navController.navigateToAboutAppScreen() },
            onHistoryReminders = { navController.navigateToHistoryReminders(it) },
            onTips = { navController.navigateToTipsScreen(it) },
            onHydrationTrack = { navController.navigateToHydrationTrackScreen() },
            onUnits = {navController.navigateToSelectMetricsScreen()},
            onWidgetSettings = {navController.navigateToWidgetSettingsScreen()},
            onNotifications = {navController.navigateToNotifications()}
        )
        aboutAppScreen { navController.popBackStack() }
        profileSettingsScreen(onBackButton = {
            navController.popBackStack(NAVIGATION_BAR_ROUTE, true)
            navController.navigateToNavigationBar(startRoute = PROFILE_SCREEN_ROUTE)
        },
            onLogin = { navController.navigateToLogin() })
        soundsScreen(onBackPressed = { navController.popBackStack() })
        joinProScreen(
            onClose = { navController.popBackStack() },
            onStart = { navController.popBackStack() },
            onSetupDailyGoal = { navController.navigateToCalculatingGoal(text = context.getString(R.string.calculating_your_daily_goal)) },
            onLogin = { navController.navigateToLogin() },
            onOnboarding = {
                navController.navigateToOnboarding(4)
            }
        )
        historyRemindersScreen(
            mainActivityViewModel = mainActivityViewModel,
            onBack = { navController.popBackStack() },
            onReminderScreen = {
                navController.navigateToNavigationBar(previousDestination = NOTIFICATIONS_ROUTE)
            })
        splashScreen(
            mainActivityViewModel = mainActivityViewModel,
            onOnboarding = { navController.navigateToOnboarding(0) },
            onWelcomePageScreen = { navController.navigateToWelcomePage() },
            onNavigationBarScreen = { navController.navigateToNavigationBar() },
            onEnterWeightScreen = { navController.navigateToEnterWeight() },
            onEnterAgeScreen = { navController.navigateToEnterAge() },
            onEnterNameScreen = { navController.navigateToEnterName() },
            onSelectMetricsScreen = {navController.navigateToSelectMetricsScreen()},
            onSetupDailyGoalScreen = {
                navController.navigateToSetupDailyGoal(
                    isCalculated = false,
                    fromProfile = false
                )
            })
        tipsScreen(mainActivityViewModel, onHide = { navController.popBackStack() })
        welcomePage {
            navController.navigateToOnboarding(0)
        }
        hydrationTrackScreen(
            onHistory = { navController.navigateToChallengeHistory() },
            onBack = { navController.popBackStack() })
        challengeHistoryScreen { navController.popBackStack() }
        onboardingScreen(
            mainActivityViewModel = mainActivityViewModel,
            onBack = { navController.popBackStack() },
            onGetStarted = { navController.navigateToLogin() }
        )
        selectMetricsScreen {
            val previousDestination = navController.previousBackStackEntry?.destination?.route
            Log.e("PREVIOUS_BACK_STACK",navController.currentDestination.toString())
            Log.e("PREVIOUS_BACK_STACK2",NAVIGATION_BAR_ROUTE)
            if(previousDestination == NAVIGATION_BAR_ROUTE)
                navController.popBackStack()
            else
                navController.navigateToEnterName()

        }
        joinPro2Screen(onClose = {navController.popBackStack()},
            onStart = {navController.navigateToNavigationBar()},
            onOnboarding = {navController.navigateToOnboarding()},
            onLogin = {navController.navigateToLogin()},
            onSetupDailyGoal = {navController.navigateToSetupDailyGoal(false,false)}
            )
        widgetSettingsScreen (onBackClicked = { navController.popBackStack() }, onGetPro = {navController.navigateToJoinPro2Screen(GetProPlace.WIDGET_SETTINGS.name)})
        notificationsScreen(mainActivityViewModel, onBackClicked = {navController.navigateToNavigationBar()},
            onChallengeNotification = {
                navController.navigateToHydrationTrackScreen()
            }, onReminder = {
                navController.navigateToNavigationBar(previousDestination = NOTIFICATIONS_ROUTE)
            }, onTips = {}, onStatistics = {navController.navigateToNavigationBar()})
    }
}