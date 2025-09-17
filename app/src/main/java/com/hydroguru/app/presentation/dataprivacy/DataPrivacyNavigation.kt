package com.hydroguru.app.presentation.dataprivacy

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable


const val ABOUT_APP_ROUTE = "data_privacy_screen"

fun NavController.navigateToDataPrivacyScreen() = navigate(ABOUT_APP_ROUTE)

fun NavGraphBuilder.dataPrivacyScreen(
    onBackPressed: ()->Unit
) {
    composable(
        route = ABOUT_APP_ROUTE,
    ) {
        DataPrivacyScreen { onBackPressed() }
    }
}