package com.hydroguru.app.presentation.profileScreen.views


import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.AppTheme
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.common.formatNumberWithSpaces
import com.hydroguru.app.presentation.profileScreen.ProfileButton
import com.hydroguru.app.presentation.profileScreen.viewmodel.ProfileScreenContract
import com.hydroguru.app.presentation.reminderScreen.views.TurnOnNotificationsDialog
import com.hydroguru.app.presentation.util.UnitConverter
import java.util.Locale

@Composable
internal fun AppSettingsColumn(
    state: ProfileScreenContract.State,
    event: (ProfileScreenContract.Event) -> Unit,
    onSetupDailyGoal: () -> Unit,
    onUnits: () -> Unit,
    onWidgetSettings: () -> Unit,
    onLanguage: () -> Unit,
) {
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(false) }
    var openedSettings by remember { mutableStateOf(false) }
    var wasPermissionRequested by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (openedSettings) {
                    openedSettings = false
                    if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                        event(ProfileScreenContract.Event.EnableNotifications(true))
                    }
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            event(ProfileScreenContract.Event.LogPermissionGranted(isGranted))
            if (isGranted) {
                event(ProfileScreenContract.Event.EnableNotifications(true))
            } else {
                if(wasPermissionRequested)

                    showPermissionDialog = true
            }
            wasPermissionRequested = true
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
            leftIconSize = 24.dp,
            text = stringResource(R.string.profile_daily_goal_btn),
            rightText = stringResource(
                if (state.waterMeasureName == WaterMeasure.LITERS.name) R.string.value_ml else R.string.value_oz,
                if (state.waterMeasureName == WaterMeasure.LITERS.name) formatNumberWithSpaces(state.dailyGoal?.goal.toString())
                else formatNumberWithSpaces(
                    UnitConverter.millilitersToOunces(state.dailyGoal?.goal ?: 0).toString()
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
                leftIconSize = 24.dp,
                text = stringResource(R.string.profile_notifications_btn),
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
                onText = "",
                offText = "",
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
            leftIconSize = 24.dp,
            text = stringResource(R.string.profile_app_theme_btn),
            rightText = when(state.currentTheme){
                AppTheme.LIGHT -> stringResource(R.string.profile_theme_option_light)
                AppTheme.DARK -> stringResource(R.string.profile_theme_option_dark)
                AppTheme.AUTO -> stringResource(R.string.profile_theme_option_auto)
            },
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
            leftIconSize = 24.dp,
            text = stringResource(R.string.profile_units_btn),
            rightText = "${stringResource(state.waterUnitId)}, ${stringResource(state.weightUnit)}, ${state.timeUnit}",
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            onUnits()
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
            leftIconId = R.drawable.ic_translate,
            leftIconSize = 24.dp,
            text = stringResource(R.string.profile_language_btn),
            rightText = state.selectedLanguage.displayName,
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            onLanguage()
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
            leftIconId = R.drawable.ic_profile_widget_settings,
            leftIconSize = 24.dp,
            text = stringResource(R.string.widget_settings_title),
            rightText = "${state.widgetVolume} ${stringResource( state.waterUnitId)}",
            showRightIcon = true,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) {
            onWidgetSettings()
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
        TurnOnNotificationsDialog(
            onOpenSettings = {
                showPermissionDialog = false
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                openedSettings = true
                context.startActivity(intent)
            },
            onDismiss = {
                showPermissionDialog = false

            }
        )
    }
}