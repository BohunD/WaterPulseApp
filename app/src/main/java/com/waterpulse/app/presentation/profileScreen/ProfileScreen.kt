package com.waterpulse.app.presentation.profileScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.AppTheme
import com.waterpulse.app.domain.models.SubscriptionType
import com.waterpulse.app.presentation.common.CustomSwitchButton
import com.waterpulse.app.presentation.common.formatNumberWithSpaces
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenContract
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenViewModel
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use
import java.util.Locale

@Composable
fun ProfileScreen(
    onSetupDailyGoal: () -> Unit,
    onProfileSettingsScreen: () -> Unit,
    onLogout:()->Unit
) {
    val viewModel: ProfileScreenViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    LaunchedEffect(Unit) {
        event(ProfileScreenContract.Event.GetInfoFromDb)
    }
    effect.collectInLaunchedEffect {
        when (it) {
            ProfileScreenContract.Effect.GoToOnboarding -> {onLogout()}
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedBG))
    ) {
        if (state.loggedIn == true && state.user != null) {
            AuthorizedUserHeader(
                state.user.username,
                state.user.email
            ) { onProfileSettingsScreen() }
            Spacer(modifier = Modifier.size(16.dp))
            if (state.user.subscriptionType != SubscriptionType.PAID) {
                ProfileButton(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .gradientBackground(
                            colors = listOf(
                                colorResource(R.color.BlackGradient1),
                                colorResource(R.color.BlackGradient2),
                            ),
                            angle = 0f
                        )
                        .border(
                            width = 1.5.dp,
                            color = colorResource(R.color.ThemeRelatedLines),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    containerColorId = R.color.Transparent,
                    textColorId = R.color.white,
                    leftIconId = R.drawable.ic_crown_in_frame,
                    leftIconSize = 36.dp,
                    text = stringResource(R.string.get_pro),
                    rightIconTintId = R.color.NeurtalsAlphaL30,
                    showRightIcon = true
                ) { }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        AccountRelatedBlock(state, event) { onSetupDailyGoal() }
        Spacer(modifier = Modifier.height(10.dp))
        AppInfoBlock(state, event)
        Spacer(modifier = Modifier.height(10.dp))
        ProfileButton(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.ThemeRelatedMain)),
            containerColorId = R.color.Transparent,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_logout,
            leftIconSize = 24.dp,
            text = stringResource(R.string.log_out),
            rightIconTintId = R.color.ThemeRelatedTertiary,
            showRightIcon = false
        ) {
            event(ProfileScreenContract.Event.ClearLocalData)

        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun AccountRelatedBlock(
    state: ProfileScreenContract.State,
    event: (ProfileScreenContract.Event) -> Unit,
    onSetupDailyGoal: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedMain)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_daily_goal,
            leftIconSize = 36.dp,
            text = stringResource(R.string.daily_goal),
            rightText = stringResource(
                R.string.value_ml,
                formatNumberWithSpaces(state.user?.dailyGoal.toString())
            ),
            rightIconTintId = R.color.ThemeRelatedTertiary,

            showRightIcon = true
        ) {
            onSetupDailyGoal()
        }
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.5.dp
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            ProfileButton(
                containerColorId = R.color.ThemeRelatedMain,
                textColorId = R.color.ThemeRelatedContent,
                leftIconId = R.drawable.ic_profile_notifications,
                leftIconSize = 36.dp,
                text = stringResource(R.string.notifications),
                showRightIcon = false,
                isClickable = false,
                rightIconTintId = R.color.ThemeRelatedTertiary,
            ) { }
            CustomSwitchButton(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp),
                isChecked = state.notificationsEnabled,
                thumbColor = Color.White,
                onCheckedChange = { isChecked ->
                    event(
                        ProfileScreenContract.Event.EnableNotifications(isChecked)
                    )
                })
        }
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.5.dp
        )
        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_app_theme,
            leftIconSize = 36.dp,
            text = stringResource(R.string.app_theme),
            rightText = state.currentTheme.name.lowercase(Locale.ROOT)
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            event(ProfileScreenContract.Event.ChangeAppThemeDialogVisibility(true))
        }
    }
    if (state.showAppThemeDialog) {
        AppThemeBottomSheet(onSelect = { theme ->
            event(ProfileScreenContract.Event.ChangeAppTheme(theme))
        }, onDismiss = {
            event(ProfileScreenContract.Event.ChangeAppThemeDialogVisibility(false))
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppThemeBottomSheet(
    onSelect: (AppTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        containerColor = colorResource(R.color.MainBG),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(colorResource(R.color.MainBG))
                .padding(start = 16.dp, end = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.app_theme),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedLines))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_dismiss),
                        contentDescription = "close",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
            ProfileButton(
                containerColorId = R.color.ThemeRelatedBG,
                textColorId = R.color.ThemeRelatedContent,
                leftIconId = R.drawable.ic_app_theme_light,
                leftIconSize = 24.dp,
                text = stringResource(R.string.light),
                showRightIcon = true,
                rightIconTintId = R.color.ThemeRelatedSecondary,
            ) {
                onSelect(AppTheme.LIGHT)
                onDismiss()
            }
            Spacer(modifier = Modifier.height(8.dp))
            ProfileButton(
                containerColorId = R.color.ThemeRelatedBG,
                textColorId = R.color.ThemeRelatedContent,
                leftIconId = R.drawable.ic_app_theme_dark,
                leftIconSize = 24.dp,
                text = stringResource(R.string.dark),
                showRightIcon = true,
                rightIconTintId = R.color.ThemeRelatedSecondary,
            ) {
                onSelect(AppTheme.DARK)
                onDismiss()
            }
            Spacer(modifier = Modifier.height(8.dp))

            AppThemeAutoButton(onDismiss, onSelect)
        }
        Spacer(modifier = Modifier.height(49.dp))
    }

}

@Composable
private fun AppThemeAutoButton(
    onDismiss: () -> Unit,
    onSelect: (AppTheme) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedBG))
            .clickable {
                onDismiss()
                onSelect(AppTheme.AUTO)
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_app_theme_auto),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = stringResource(R.string.auto),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Text(
                text = stringResource(R.string.based_on_your_phone_settings),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                )
            )
        }
        Spacer(modifier = Modifier.weight(1f))

        Icon(
            painter = painterResource(R.drawable.ic_arrow_next_gray),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = colorResource(R.color.ThemeRelatedSecondary)
        )

    }
}

@Composable
private fun AppInfoBlock(
    state: ProfileScreenContract.State,
    event: (ProfileScreenContract.Event) -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedMain)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_about_app,
            leftIconSize = 24.dp,
            text = stringResource(R.string.about_app),
            rightText = stringResource(R.string.ver, state.currentAppVersion),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) { }
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.5.dp
        )

        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_rate_us,
            leftIconSize = 24.dp,
            text = stringResource(R.string.rate_us),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) { }
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.5.dp
        )

        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconId = R.drawable.ic_profile_support_us,
            leftIconSize = 24.dp,
            text = stringResource(R.string.support_us),
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) { }
    }
}

@Composable
fun AuthorizedUserHeader(username: String, email: String, onSettings: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.GradientFullBlue1),
                    colorResource(R.color.GradientFullBlue2)
                ), angle = 270f
            )
            .padding(horizontal = 16.dp)

    ) {
        Text(
            text = stringResource(R.string.my_profile),
            modifier = Modifier.padding(top = 70.dp),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.white),
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_user_avatar), contentDescription = null,
                tint = Color.Unspecified, modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = username,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = email,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.NeurtalsAlphaL50),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        colorResource(R.color.NeurtalsAlphaL20)
                    )
                    .clickable { onSettings() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings), contentDescription = null,
                    tint = Color.Unspecified, modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

    }
}

@Composable
fun ProfileButton(
    modifier: Modifier = Modifier,
    containerColorId: Int,
    textColorId: Int,
    leftIconId: Int,
    leftIconSize: Dp,
    text: String,
    rightText: String = "",
    showRightIcon: Boolean,
    isClickable: Boolean = true,
    rightIconTintId: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(containerColorId))
            .then(if (isClickable) modifier.clickable { onClick() } else modifier)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(leftIconId), contentDescription = null,
            modifier = Modifier.size(leftIconSize), tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(textColorId),
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = rightText,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Right,
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        if (showRightIcon) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_next_gray),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colorResource(rightIconTintId)
            )
        }
    }
}

