package com.hydroguru.app.presentation.navigationBar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.presentation.historyReminders.HISTORY_REMINDERS_SCREEN_ROUTE
import com.hydroguru.app.presentation.homeScreen.HOME_SCREEN_ROUTE
import com.hydroguru.app.presentation.homeScreen.TAB_STATISTICS
import com.hydroguru.app.presentation.homeScreen.homeScreen
import com.hydroguru.app.presentation.homeScreen.navigateToHomeScreen
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.notificationsCenter.NOTIFICATIONS_ROUTE
import com.hydroguru.app.presentation.profileScreen.PROFILE_SCREEN_ROUTE
import com.hydroguru.app.presentation.profileScreen.navigateToProfileScreen
import com.hydroguru.app.presentation.profileScreen.profileScreen
import com.hydroguru.app.presentation.reminderScreen.REMINDER_SCREEN_ROUTE
import com.hydroguru.app.presentation.reminderScreen.navigateToReminderScreen
import com.hydroguru.app.presentation.reminderScreen.reminderScreen
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import java.time.LocalDate

sealed class BottomNavItem(
    val nameResId: Int,
    val activeImageId: Int,
    val inactiveImageId: Int,
) {
    data object HomeScreen : BottomNavItem(
        nameResId = R.string.navigation_item_home,
        activeImageId = R.drawable.ic_nav_home_active,
        inactiveImageId = R.drawable.ic_nav_home_inactive,
    )

    data object ReminderScreen : BottomNavItem(
        nameResId = R.string.navigation_item_reminder,
        activeImageId = R.drawable.ic_nav_reminder_active,
        inactiveImageId = R.drawable.ic_nav_reminder_inactive,
    )

    data object ProfileScreen : BottomNavItem(
        nameResId = R.string.navigation_item_profile,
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
    previousRoute: String,
    openStatistics: Boolean = false,
    onSetupDailyGoal: () -> Unit,
    onProfileScreen: () -> Unit,
    onLogOut: () -> Unit,
    onRegistration: () -> Unit,
    onSounds: () -> Unit,
    onGetPro: (String) -> Unit,
    onAboutApp: () -> Unit,
    onHistoryReminders: (LocalDate) -> Unit,
    onTips: (TipInfo) -> Unit,
    onHydrationTrack: () -> Unit,
    onUnits: () -> Unit,
    onWidgetSettings: () -> Unit,
    onNotifications: ()->Unit,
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
    LaunchedEffect(previousRoute) {
        if (previousRoute == HISTORY_REMINDERS_SCREEN_ROUTE||previousRoute == NOTIFICATIONS_ROUTE) {
            navController.navigateToReminderScreen(true)
            selectedTabIndex = 1
        }
    }
    LaunchedEffect(openStatistics) {
        if(openStatistics){
            navController.navigateToHomeScreen(initialTab = TAB_STATISTICS)
        }
    }
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(navController = navController, startDestination = startRoute) {
                homeScreen(
                    mainActivityViewModel = mainActivityViewModel,
                    onHistoryReminders = { onHistoryReminders(it) },
                    onReminderScreen = {
                        selectedTabIndex = 1
                        navController.navigateToReminderScreen(it)
                    },
                    onGetPro = { onGetPro(GetProPlace.HOME.name) },
                    onTips = { onTips(it) },
                    onHydrationTrack = { onHydrationTrack() },
                    onSetupDailyGoal = { onSetupDailyGoal() },
                    onNotifications = onNotifications,
                    onAboutApp = onAboutApp
                )
                reminderScreen(
                    mainViewModel = mainActivityViewModel,
                    onSounds = onSounds, onHomeScreen = {
                        navController.navigateToHomeScreen()
                        selectedTabIndex = 0
                    },
                    onJoinProScreen = { onGetPro(GetProPlace.REMINDER.name) })
                profileScreen(
                    mainActivityViewModel,
                    onSetupDailyGoal,
                    onProfileScreen,
                    onLogOut,
                    onRegistration,
                    onGetPro = {
                        onGetPro(GetProPlace.PROFILE.name)
                    },
                    onAboutApp,
                    onHomeScreen = {
                        navController.navigateToHomeScreen()
                        selectedTabIndex = 0
                    },
                    onUnits = onUnits,
                    onWidgetSettings = onWidgetSettings
                )
            }

            val showReminderWarning = mainActivityViewModel.showReminderWarning.collectAsState()
            BottomNavigation(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomBarHeight + 30.dp),
                navItems = BottomNavItem.items,
                selectedTabIndex = selectedTabIndex,
                showReminderWarning = showReminderWarning.value,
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
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .height(bottomBarHeight + 30.dp)
                    .fillMaxWidth()
                    .gradientBackground(
                        colors = listOf(
                            Color.Transparent,
                            colorResource(R.color.ThemeRelatedMain)
                        ),
                        angle = 270f
                    )
            )
        }


}


@Composable
fun BottomNavigation(
    modifier: Modifier,
    showReminderWarning: Boolean,
    navItems: List<BottomNavItem>,
    selectedTabIndex: Int,
    onHomeScreen: () -> Unit,
    onReminderScreen: () -> Unit,
    onProfileScreen: () -> Unit,
    onChangeTabIndex: (Int) -> Unit,
) {

    Box(
        modifier = modifier
            .padding(horizontal = 14.dp)
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(56.dp))
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.ThemeRelatedSecondary),
                    colorResource(R.color.NavBarGradient1),
                    colorResource(R.color.NavBarGradient2),
                ),
                angle = 270f
            )
            .padding(0.7.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .shadow(
                    elevation = 14.dp,
                    ambientColor = Color.Black,
                    spotColor = Color.Black,
                    shape = RoundedCornerShape(56.dp)
                )
                .clip(RoundedCornerShape(56.dp))
                .gradientBackground(
                    colors = listOf(
                        colorResource(R.color.NavBarGradient1),
                        colorResource(R.color.NavBarGradient2),
                    ),
                    angle = 270f
                )

                .padding(horizontal = 12.dp),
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
                val name = stringResource( bottomNavItem.nameResId)
                BottomNavigationItem(
                    Modifier.weight(1f),
                    name = name,
                    iconId = iconId,
                    showWarning = index == 1 && showReminderWarning,
                    isSelected = index == selectedTabIndex
                ) {
                    hapticHelper.medium()
                    onChangeTabIndex(index)
                    when (bottomNavItem) {
                        is BottomNavItem.HomeScreen -> onHomeScreen()
                        is BottomNavItem.ReminderScreen -> onReminderScreen()
                        is BottomNavItem.ProfileScreen -> onProfileScreen()
                    }
                }
            }


        }
    }

}

@Composable
fun BottomNavigationItem(
    modifier: Modifier,
    name: String,
    iconId: Int,
    isSelected: Boolean,
    showWarning: Boolean,
    isClickable: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 2.dp, vertical = 12.dp)
            .fillMaxHeight()
            .then(
                if (isSelected)
                    Modifier
                        .shadow(
                            elevation = 4.dp,
                            spotColor = Color(0x801675FF),
                            ambientColor = Color(0x801675FF),
                            shape = RoundedCornerShape(size = 44.dp)
                        )
                else Modifier
            )
            .clip(RoundedCornerShape(44.dp))
            .then(
                if (isSelected)
                    Modifier
                        .background(colorResource(R.color.PrimaryColorPrimary))
                        .border(
                            width = 1.dp,
                            color = Color(0xFF5399FF),
                            shape = RoundedCornerShape(size = 44.dp)
                        )
                else Modifier
            )
            .then(if(isClickable) Modifier.clickable { onClick() } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.width(28.dp)) {
            Icon(
                painter = painterResource(iconId), contentDescription = null,
                tint = colorResource(if (isSelected) R.color.white else R.color.StaticSecondary),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(1.dp)
                    .size(24.dp)
            )
            if(showWarning){
                Icon(painter = painterResource(R.drawable.ic_red_warning),
                    contentDescription = null,
                    tint = colorResource(R.color.YellowGradientStart),
                    modifier = Modifier.size(14.dp).align(Alignment.BottomEnd)
                )
            }
        }
        Spacer(Modifier.width(2.dp))
        Text(
            text = name,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.sf_pro)),
                fontWeight = FontWeight(500),
                color = colorResource(if (isSelected) R.color.white else R.color.StaticSecondary),
                letterSpacing = 0.1.sp,
            )
        )
    }
}