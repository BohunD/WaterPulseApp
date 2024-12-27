package com.waterpulse.app.presentation.profileScreen.views


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.CustomSwitchButton
import com.waterpulse.app.presentation.common.formatNumberWithSpaces
import com.waterpulse.app.presentation.profileScreen.ProfileButton
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenContract
import java.util.Locale

@Composable
internal fun AppSettingsColumn(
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