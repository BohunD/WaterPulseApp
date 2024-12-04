package com.waterpulse.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.waterpulse.app.presentation.login.loginScreen
import com.waterpulse.app.presentation.login.navigateToLogin
import com.waterpulse.app.presentation.onboarding.onboardingScreen

@Composable
fun MainNavigation(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(navController = navController, startDestination = startDestination ){
        onboardingScreen(onGetPro = {}, onSkip = {navController.navigateToLogin()})
        loginScreen(
            onContinueWithGoogle={},
            onContinueWithFacebook={},
            onExploreAsGuest={},
            onTermsAndConditions={},
            onPrivacyPolicy={}
        )
    }
}