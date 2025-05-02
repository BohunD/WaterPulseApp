package com.hydroguru.app.presentation.widgetSettings

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable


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