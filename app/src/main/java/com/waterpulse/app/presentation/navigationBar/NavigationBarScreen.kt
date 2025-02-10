package com.waterpulse.app.presentation.navigationBar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.presentation.homeScreen.HOME_SCREEN_ROUTE
import com.waterpulse.app.presentation.homeScreen.homeScreen
import com.waterpulse.app.presentation.homeScreen.navigateToHomeScreen
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.profileScreen.PROFILE_SCREEN_ROUTE
import com.waterpulse.app.presentation.profileScreen.navigateToProfileScreen
import com.waterpulse.app.presentation.profileScreen.profileScreen
import com.waterpulse.app.presentation.reminderScreen.REMINDER_SCREEN_ROUTE
import com.waterpulse.app.presentation.reminderScreen.navigateToReminderScreen
import com.waterpulse.app.presentation.reminderScreen.reminderScreen
import com.waterpulse.app.presentation.util.rememberHapticFeedbackHelper

sealed class BottomNavItem(
    val activeImageId: Int,
    val inactiveImageId: Int,
) {
    data object HomeScreen : BottomNavItem(
        activeImageId = R.drawable.ic_nav_home_active,
        inactiveImageId = R.drawable.ic_nav_home_inactive,
    )

    data object ReminderScreen : BottomNavItem(
        activeImageId = R.drawable.ic_nav_reminder_active,
        inactiveImageId = R.drawable.ic_nav_reminder_inactive,
    )

    data object ProfileScreen : BottomNavItem(
        activeImageId = R.drawable.ic_nav_profile_active,
        inactiveImageId = R.drawable.ic_nav_profile_inactive,
    )

    companion object {
        val items = listOf(HomeScreen, ReminderScreen, ProfileScreen)
    }
}

@Composable
fun NavigationBarScreen(
    mainActivityViewModel: MainActivityViewModel,
    startRoute: String,
    onSetupDailyGoal: () -> Unit,
    onProfileScreen: () -> Unit,
    onLogOut: () -> Unit,
    onRegistration: () -> Unit,
    onSounds: () -> Unit,
    onGetPro: (String) -> Unit,
    onAboutApp: () -> Unit,
    onHistoryReminders: () -> Unit,
    onTips: (TipInfo)->Unit
) {
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    var selectedTabIndex by rememberSaveable {
        mutableIntStateOf(
            value = when (startRoute) {
                HOME_SCREEN_ROUTE -> 0
                REMINDER_SCREEN_ROUTE -> 1
                PROFILE_SCREEN_ROUTE -> 2
                else -> 0
            }
        )
    }
    val navController = rememberNavController()
    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = startRoute) {
            homeScreen(
                mainActivityViewModel = mainActivityViewModel,
                onHistoryReminders = { onHistoryReminders() },
                onReminderScreen = {
                    selectedTabIndex = 1
                    navController.navigateToReminderScreen()
                },
                onGetPro = {onGetPro(HOME_SCREEN_ROUTE)},
                onTips = {onTips(it)}
            )
            reminderScreen(onSounds, onHomeScreen = {
                navController.navigateToHomeScreen()
                selectedTabIndex = 0
            })
            profileScreen(
                mainActivityViewModel,
                onSetupDailyGoal,
                onProfileScreen,
                onLogOut,
                onRegistration,
                onGetPro = {
                    onGetPro(
                        PROFILE_SCREEN_ROUTE
                    )
                },
                onAboutApp,
                onHomeScreen = {
                    navController.navigateToHomeScreen()
                    selectedTabIndex = 0
                },
            )
        }

        BottomNavigation(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomBarHeight+30.dp),
            navItems = BottomNavItem.items,
            selectedTabIndex = selectedTabIndex,
            onHomeScreen = {
                navController.navigateToHomeScreen()
            },
            onReminderScreen = {
                navController.navigateToReminderScreen()

            },
            onProfileScreen = {
                navController.navigateToProfileScreen()
            },
            onChangeTabIndex = { selectedTabIndex = it }
        )
    }

}


@Composable
fun BottomNavigation(
    modifier: Modifier,
    navItems: List<BottomNavItem>,
    selectedTabIndex: Int,
    onHomeScreen: () -> Unit,
    onReminderScreen: () -> Unit,
    onProfileScreen: () -> Unit,
    onChangeTabIndex: (Int) -> Unit,
) {

    Box(
        modifier = modifier
            .fillMaxWidth(0.6f)
            .height(60.dp)
            .shadow(
                elevation = 14.dp,
                ambientColor = Color.Black,
                spotColor = Color.Black,
                shape = RoundedCornerShape(56.dp)
            )
            .clip(RoundedCornerShape(56.dp))
            .background(colorResource(R.color.NavBarBorder))
            .padding(4.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(52.dp))
                .background(colorResource(R.color.MainNavBarBgLayer1)),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val hapticHelper = rememberHapticFeedbackHelper()
            navItems.forEachIndexed { index, bottomNavItem ->
                val iconId = if (index == selectedTabIndex) {
                    bottomNavItem.activeImageId
                } else {
                    bottomNavItem.inactiveImageId
                }
                Box(modifier = Modifier
                    .weight(1f)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        hapticHelper.medium()
                        onChangeTabIndex(index)
                        when (bottomNavItem) {
                            is BottomNavItem.HomeScreen -> onHomeScreen()
                            is BottomNavItem.ReminderScreen -> onReminderScreen()
                            is BottomNavItem.ProfileScreen -> onProfileScreen()
                        }
                    }, contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconId),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(28.dp)

                    )
                }

            }
        }
    }

}