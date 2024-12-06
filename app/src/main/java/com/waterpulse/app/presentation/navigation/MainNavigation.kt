package com.waterpulse.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.waterpulse.app.presentation.login.loginScreen
import com.waterpulse.app.presentation.login.navigateToLogin
import com.waterpulse.app.presentation.onboarding.onboardingScreen
import com.waterpulse.app.presentation.registration.calculatingGoal.calculatingGoalScreenScreen
import com.waterpulse.app.presentation.registration.calculatingGoal.navigateToCalculatingGoal
import com.waterpulse.app.presentation.registration.enterAge.enterAgeScreenScreen
import com.waterpulse.app.presentation.registration.enterAge.navigateToEnterAge
import com.waterpulse.app.presentation.registration.enterName.enterNameScreenScreen
import com.waterpulse.app.presentation.registration.enterName.navigateToEnterName
import com.waterpulse.app.presentation.registration.enterWeight.enterWeightScreenScreen
import com.waterpulse.app.presentation.registration.enterWeight.navigateToEnterWeight
import com.waterpulse.app.presentation.registration.setupDailyGoal.navigateToSetupDailyGoal
import com.waterpulse.app.presentation.registration.setupDailyGoal.setupDailyGoalScreenScreen

@Composable
fun MainNavigation(
    navController: NavHostController,
    startDestination: String,
) {
    NavHost(navController = navController, startDestination = startDestination) {
        onboardingScreen(onGetPro = {}, onSkip = { navController.navigateToLogin() })
        loginScreen(
            onContinueWithGoogle = {},
            onContinueWithFacebook = {},
            onExploreAsGuest = { navController.navigateToEnterName() },
            onTermsAndConditions = {},
            onPrivacyPolicy = {}
        )
        enterNameScreenScreen { navController.navigateToEnterAge() }
        enterAgeScreenScreen { navController.navigateToEnterWeight() }
        enterWeightScreenScreen(
            onWatchAd = {navController.navigateToCalculatingGoal()},
            onGetPro = {},
            onEnterManually = { navController.navigateToSetupDailyGoal(false) })
        setupDailyGoalScreenScreen { }
        calculatingGoalScreenScreen(
            onCancel = { navController.popBackStack() },
            onNext = { navController.navigateToSetupDailyGoal(true) })
    }
}