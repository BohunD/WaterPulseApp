package com.waterpulse.app.presentation.joinPro

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val JOIN_PRO_SCREEN_ROUTE = "join_pro_screen"

fun NavController.navigateToJoinProScreen() = navigate(JOIN_PRO_SCREEN_ROUTE)

fun NavGraphBuilder.joinProScreen(
    onClose: ()->Unit,
    onStart: ()->Unit
) {
    composable(
        route = JOIN_PRO_SCREEN_ROUTE,
    ) {
        JoinProScreen(onClose = {onClose()}, onStart = {onStart()})
    }
}