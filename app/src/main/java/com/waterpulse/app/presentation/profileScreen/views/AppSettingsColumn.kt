package com.waterpulse.app.presentation.profileScreen.views


import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.common.CustomSwitchButton
import com.waterpulse.app.presentation.common.formatNumberWithSpaces
import com.waterpulse.app.presentation.profileScreen.ProfileButton
import com.waterpulse.app.presentation.profileScreen.viewmodel.ProfileScreenContract
import com.waterpulse.app.presentation.util.UnitConverter
import java.util.Locale

@Composable
internal fun AppSettingsColumn(
    state: ProfileScreenContract.State,
    event: (ProfileScreenContract.Event) -> Unit,
    onSetupDailyGoal: () -> Unit,
    onUnits: () -> Unit,
) {
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(false) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                event(ProfileScreenContract.Event.EnableNotifications(true))
            } else {
                showPermissionDialog = true
            }
        }
    )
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
                if (state.waterMeasureName == WaterMeasure.LITERS.name) R.string.value_ml else R.string.value_oz,
                if (state.waterMeasureName == WaterMeasure.LITERS.name) formatNumberWithSpaces(state.user?.dailyGoal.toString())
                else formatNumberWithSpaces(
                    UnitConverter.millilitersToOunces(state.user?.dailyGoal ?: 0).toString()
                )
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
                    if (isChecked) {

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val permission = Manifest.permission.POST_NOTIFICATIONS
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    permission
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                event(ProfileScreenContract.Event.EnableNotifications(true))
                            } else {
                                requestPermissionLauncher.launch(permission)
                            }
                        } else {
                            event(ProfileScreenContract.Event.EnableNotifications(true))
                        }
                    } else {
                        event(ProfileScreenContract.Event.EnableNotifications(false))
                    }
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
            leftIconId = R.drawable.ic_units,
            leftIconSize = 36.dp,
            text = stringResource(R.string.units),
            rightText = "${state.waterUnit}, ${state.weightUnit}, ${state.timeUnit}",
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            onUnits()
        }
    }
    if (state.showAppThemeDialog) {
        AppThemeBottomSheet(onSelect = { theme ->
            event(ProfileScreenContract.Event.ChangeAppTheme(theme))
        }, onDismiss = {
            event(ProfileScreenContract.Event.ChangeAppThemeDialogVisibility(false))
        })
    }
    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text(stringResource(R.string.permission_required)) },
            text = { Text(stringResource(R.string.you_need_to_enable_notifications_in_settings)) },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionDialog = false
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                }) {
                    Text(stringResource(R.string.go_to_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}