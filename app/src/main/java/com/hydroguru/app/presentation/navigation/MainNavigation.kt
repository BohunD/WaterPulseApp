package com.hydroguru.app.presentation.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.hydroguru.app.presentation.aboutApp.aboutAppScreen
import com.hydroguru.app.presentation.aboutApp.navigateToAboutAppScreen
import com.hydroguru.app.presentation.historyReminders.HISTORY_REMINDERS_SCREEN_ROUTE_WITHOUT_PARAM
import com.hydroguru.app.presentation.historyReminders.historyRemindersScreen
import com.hydroguru.app.presentation.historyReminders.navigateToHistoryReminders
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.navigationBar.NAVIGATION_BAR_ROUTE
import com.hydroguru.app.presentation.navigationBar.navigateToNavigationBar
import com.hydroguru.app.presentation.navigationBar.navigationBarScreen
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

@Composable
fun MainNavigation(
    mainActivityViewModel: MainActivityViewModel,
    navController: NavHostController,
    startDestination: String,
) {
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
        enterNameScreen { navController.navigateToEnterAge() }
        enterAgeScreen { navController.navigateToEnterWeight() }
        enterWeightScreen(
            onWatchAd = { navController.navigateToCalculatingGoal(it) },
            /*onEnterManually = {
                navController.navigateToSetupDailyGoal(
                    false,
                    fromProfile = false
                )
            }*/
        )
        setupDailyGoalScreen(
            onNext = {
                navController.navigateToNavigationBar()
            },
            onProfile = {
                navController.popBackStack()

            })
        calculatingGoalScreen(
            onCancel = { navController.popBackStack() },
            onNext = { showRecommended ->
                navController.popBackStack(CALCULATING_GOAL_ROUTE, true)
                navController.navigateToSetupDailyGoal(
                    isCalculated = showRecommended,
                    fromProfile = false
                )

            })
        navigationBarScreen(
            mainActivityViewModel,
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

            },
            onRegistration = {
                navController.navigateToSelectMetricsScreen()
            },
            onSounds = {
                navController.navigateToSoundsScreen()
            },
            onAboutApp = { navController.navigateToAboutAppScreen() },
            onHistoryReminders = { navController.navigateToHistoryReminders(it) },
            onUnits = {navController.navigateToSelectMetricsScreen()},
        )
        aboutAppScreen { navController.popBackStack() }
        profileSettingsScreen(onBackButton = {
            navController.popBackStack(NAVIGATION_BAR_ROUTE, true)
            navController.navigateToNavigationBar(startRoute = PROFILE_SCREEN_ROUTE)
        },
            onLogin = {})
        soundsScreen(onBackPressed = { navController.popBackStack() })

        historyRemindersScreen(
            onBack = { navController.popBackStack() },
            onReminderScreen = {
                navController.navigateToNavigationBar(previousDestination = HISTORY_REMINDERS_SCREEN_ROUTE_WITHOUT_PARAM)
            })
        splashScreen(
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
        welcomePage {
            navController.navigateToOnboarding(0)
        }
        onboardingScreen(
            onBack = { navController.popBackStack() },
            onGetStarted = { navController.navigateToSelectMetricsScreen() }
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

    }
}