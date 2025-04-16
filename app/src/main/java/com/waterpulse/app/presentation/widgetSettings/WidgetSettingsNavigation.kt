package com.waterpulse.app.presentation.widgetSettings

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.splashScreen.SplashScreen


const val WIDGET_SETTINGS_ROUTE = "widget_settings"

fun NavController.navigateToWidgetSettingsScreen() = navigate(WIDGET_SETTINGS_ROUTE)

fun NavGraphBuilder.widgetSettingsScreen(
    onBackClicked: ()->Unit,
    onGetPro: ()->Unit
) {
    composable(
        route = WIDGET_SETTINGS_ROUTE,
    ) {
        WidgetSettingsScreen(onBackClicked, onGetPro)
    }

}