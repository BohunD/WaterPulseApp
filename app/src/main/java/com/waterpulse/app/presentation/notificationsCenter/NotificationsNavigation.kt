package com.waterpulse.app.presentation.notificationsCenter

import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel

const val NOTIFICATIONS_ROUTE = "notifications_route"

fun NavController.navigateToNotifications() {
    navigate(
        NOTIFICATIONS_ROUTE
    )
}

fun NavGraphBuilder.notificationsScreen(
    mainActivityViewModel: MainActivityViewModel,
    onBackClicked: () -> Unit,
    onTips: () -> Unit,
    onChallengeNotification: () -> Unit,
    onReminder: () -> Unit,
    onStatistics: ()->Unit,
) {
    composable(
        route = NOTIFICATIONS_ROUTE,
    ) {
        BackHandler {
            onBackClicked()
        }
        NotificationsScreen(
            mainActivityViewModel,
            onBackClicked,
            onTips,
            onChallengeNotification,
            onReminder,
            onStatistics
        )
    }
}