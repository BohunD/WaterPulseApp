package com.waterpulse.app.presentation.login

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val LOGIN_ROUTE = "login"

fun NavController.navigateToLogin() = navigate(LOGIN_ROUTE)

fun NavGraphBuilder.loginScreen(
    onContinueWithGoogle: ()->Unit,
    onHomeScreen: ()->Unit,
    onExploreAsGuest: ()->Unit,
    onTermsAndConditions: ()->Unit,
    onPrivacyPolicy: ()->Unit
) {
    composable(
        route = LOGIN_ROUTE,
    ) {
        LoginScreen(
            onContinueWithGoogle,
            onHomeScreen,
            onExploreAsGuest,
            onTermsAndConditions,
            onPrivacyPolicy
        )
    }
}