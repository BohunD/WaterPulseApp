package com.hydroguru.app.presentation.reminderScreen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.Sound
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.common.EditMessageDialog
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.reminderScreen.soundsScreen.playSystemSound
import com.hydroguru.app.presentation.reminderScreen.viewmodel.ReminderContract
import com.hydroguru.app.presentation.reminderScreen.viewmodel.ReminderViewModel
import com.hydroguru.app.presentation.reminderScreen.views.MessageBox
import com.hydroguru.app.presentation.reminderScreen.views.MuteNotificationsDialog
import com.hydroguru.app.presentation.reminderScreen.views.NotificationSoundBox
import com.hydroguru.app.presentation.reminderScreen.views.ScheduleColumn
import com.hydroguru.app.presentation.reminderScreen.views.TurnOnNotificationsDialog
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.delay


@Composable
fun ReminderScreen(
    mainViewModel: MainActivityViewModel,
    needToEnableNotifications: Boolean = false,
    onSounds: () -> Unit,
    onJoinPro: () -> Unit,
) {
    val viewModel = hiltViewModel<ReminderViewModel>()
    val (state, event) = use(viewModel)
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }


    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    var wasPermissionRequested by remember { mutableStateOf(false) }
    var openedSettings by remember { mutableStateOf(false) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            event(ReminderContract.Event.LogPermissionGranted(isGranted))
            if (isGranted) {
                event(ReminderContract.Event.EnableNotifications(true))
            }else{
                if(wasPermissionRequested)
                    event(ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility(true))

            }
            wasPermissionRequested = true
        }
    )
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {

        if(needToEnableNotifications){

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val permission = Manifest.permission.POST_NOTIFICATIONS
                if (ContextCompat.checkSelfPermission(
                        context,
                        permission
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    event(ReminderContract.Event.EnableNotifications(true))
                } else {
                    requestPermissionLauncher.launch(permission)
                }
            } else {
                event(ReminderContract.Event.EnableNotifications(true))
            }

        }else{
            event(ReminderContract.Event.GetInfoFromDb)
        }

    }
    LaunchedEffect(Unit, state.notificationsEnabled) {
        event(ReminderContract.Event.SetIsEnergySavingModeActive(!isIgnoringBatteryOptimizations(context)))
    }

    LaunchedEffect(state.showDisableEnergySavingToggle, state.notificationsEnabled) {
        delay(100)
        mainViewModel.showReminderWarning.value = !state.notificationsEnabled
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val isIgnoring = isIgnoringBatteryOptimizations(context)

                event(ReminderContract.Event.SetIsEnergySavingModeActive(!isIgnoring&& isPowerSavingModeEnabled(context)))
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }



    val playSound: () -> Unit = {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            event(ReminderContract.Event.SetIsPlaying(false))
        } else {
            if (state.selectedSound?.name == "Default") {
                Log.d("PLAY_SOUND", "default")
                playSystemSound(context) {
                    event(ReminderContract.Event.SetIsPlaying(false))
                }
            } else {
                mediaPlayer?.release()

                mediaPlayer = if (state.selectedSound?.resId != null) {
                    MediaPlayer.create(context, state.selectedSound.resId)
                } else if (state.selectedSound?.uri != null) {
                    MediaPlayer.create(context, Uri.parse(state.selectedSound.uri))
                } else null

                mediaPlayer?.apply {
                    start()
                    event(ReminderContract.Event.SetIsPlaying(true))
                    setOnCompletionListener {
                        event(ReminderContract.Event.SetIsPlaying(false))
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedBG))
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.reminder_title),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(top = 70.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
        ) {
            NotificationToggleRow(state, context, event, requestPermissionLauncher)
            if (state.muteDuration.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    color = colorResource(R.color.ThemeRelatedLines),
                    thickness = 1.dp
                )
                Text(
                    text = stringResource(R.string.reminder_change_snooze_btn),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.PrimaryColorPrimary),
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorResource(R.color.ThemeRelatedMain))
                        .clickable {
                            event(ReminderContract.Event.ChangeMuteNotificationsDialogVisibility(true))
                        }
                        .padding(16.dp)

                )
            }
            if (state.showDisableEnergySavingToggle && isPowerSavingModeEnabled(context)) {
                Log.d("REMINDER3","")
                HorizontalDivider(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    color = colorResource(R.color.ThemeRelatedLines),
                    thickness = 1.dp
                )
                EnergySavingToggleRow(context, state, event)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        ScheduleColumn(
            state, event
        )
        Spacer(modifier = Modifier.height(12.dp))
        MessageBox(
            state.isProUser,
            state.currentMessage, isActive = state.notificationsEnabled,
            onClick = {
                if (state.isProUser) {
                    event(ReminderContract.Event.ChangeEditMessageDialogVisibility(true))
                } else {
                    onJoinPro()
                }
            },
            onContainerClicked = {
                if (state.isProUser) {
                    event(ReminderContract.Event.ChangeEditMessageDialogVisibility(true))
                } else {
                    onJoinPro()
                }
            })
        if (state.notificationsEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
            NotificationSoundBox(
                isPro = state.isProUser,
                currentSound = state.selectedSound ?: Sound("Default"),
                isPlaying = state.isPlaying,
                onPlay = { playSound() },
                onChangeSound = { onSounds() },
                onContainerClicked = { onJoinPro() })
        }
        Spacer(modifier = Modifier.height(bottomBarHeight + 116.dp))
    }

    if (state.showEditMessageDialog) {
        EditMessageDialog(
            header = stringResource(R.string.reminder_message_title),
            currentMessage = state.tempMessage,
            buttonEnabled = true,
            onDismiss = {
                event(ReminderContract.Event.ResetTempMessage)
                event(ReminderContract.Event.ChangeEditMessageDialogVisibility(false))
            },
            onChangeMessage = { event(ReminderContract.Event.EditMessage(it)) },
            onSave = {
                event(ReminderContract.Event.SaveMessage)
                event(ReminderContract.Event.ChangeEditMessageDialogVisibility(false))
            }
        )
    }
    if (state.showTurnOnNotificationsDialog) {
        TurnOnNotificationsDialog(
            onOpenSettings = {
                event(ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility(false))
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                openedSettings = true
                context.startActivity(intent)
            },
            onDismiss = {
                event(
                    ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility(
                        false
                    )
                )
            }
        )
    }
    if (state.showMuteNotificationsDialog) {
        MuteNotificationsDialog(
            onNotify = {
                event(ReminderContract.Event.EnableNotifications(true))
                event(ReminderContract.Event.ChangeMuteNotificationsDialogVisibility(false))
            },
            onMuteForHour = {
                event(ReminderContract.Event.MuteNotificationsFor(1L))
            },
            onMuteFor8Hours = {
                event(ReminderContract.Event.MuteNotificationsFor(8L))
            },
            onMuteFor3Days = {
                event(ReminderContract.Event.MuteNotificationsFor(72L))
            },
            onMuteForever = {
                event(ReminderContract.Event.EnableNotifications(false))
            }
        ) {
            event(ReminderContract.Event.ChangeMuteNotificationsDialogVisibility(false))
        }
    }

}

@Composable
private fun NotificationToggleRow(
    state: ReminderContract.State,
    context: Context,
    event: (ReminderContract.Event) -> Unit,
    requestPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        if (!state.notificationsEnabled) {
            AllowNotificationsBox(
                modifier = Modifier.padding(top = 25.dp),
                R.drawable.ic_notifications,
                stringResource(R.string.reminder_allow_notification_title),
                stringResource(R.string.reminder_allow_notification_body)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .then(
                    if (!state.notificationsEnabled) Modifier.shadow(
                        elevation = 5.dp,
                        shape = RoundedCornerShape(size = 16.dp),
                        spotColor = Color.Black,
                    ) else Modifier
                )
                .background(colorResource(R.color.ThemeRelatedMain))

                .padding(vertical = 16.dp)

        ) {
            Icon(
                painter = painterResource(if (state.notificationsEnabled) R.drawable.ic_notifications else R.drawable.ic_notifications_off),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(if (state.notificationsEnabled) 24.dp else 20.dp),
                tint = Color.Unspecified
            )
            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.profile_notifications_btn),
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),

                    )
                if (state.muteDuration.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.reminder_muted_for, state.muteDuration),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                        )
                    )
                }
            }
            CustomSwitchButton(
                modifier = Modifier
                    .padding(end = 16.dp),
                isChecked = state.notificationsEnabled && state.muteDuration.isEmpty(),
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
                                event(ReminderContract.Event.EnableNotifications(true))
                            } else {
                                requestPermissionLauncher.launch(permission)
                            }
                        } else {
                            event(ReminderContract.Event.EnableNotifications(true))
                        }
                    } else {
                        event(ReminderContract.Event.EnableNotifications(false))
                    }

                })
        }
    }
}


@Composable
private fun EnergySavingToggleRow(
    context: Context,
    state: ReminderContract.State,
    event: (ReminderContract.Event) -> Unit,
) {
    var textHeightMap by remember { mutableStateOf<MutableMap<Int, Int>>(mutableMapOf()) }

    val totalTextHeightDp = textHeightMap.values.sumOf { it }

    Log.d("textHeightMap", textHeightMap.values.sumOf { it }.toString())
    Log.d("totalTextHeightDp", totalTextHeightDp.toString())


    val density = LocalDensity.current
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        if (state.showDisableEnergySavingMessage) {
            AllowNotificationsBox(
                modifier = Modifier.padding(top = 45.dp + with(density){ totalTextHeightDp.toDp() / 2f}),
                R.drawable.ic_alert_disable_energy_saving,
                stringResource(R.string.reminder_disable_energy_saving),
                stringResource(R.string.reminder_disable_energy_saving_label_description),
                showCloseIcon = true,
                onClose = {
                    event(ReminderContract.Event.HideDisableEnergySavingMessage)
                }
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_energy_saving), contentDescription = null,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(24.dp), tint = Color.Unspecified
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.reminder_disable_energy_saving),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                    modifier = Modifier.onGloballyPositioned {
                        textHeightMap[1] = it.size.height
                    }
                )
                Text(
                    text = stringResource(R.string.reminder_disable_energy_saving_description),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    ),
                    modifier = Modifier.onGloballyPositioned {
                        textHeightMap[2] = it.size.height
                    }
                )
            }
            Spacer(
                Modifier
                    .defaultMinSize(minWidth = 12.dp)
            )
            CustomSwitchButton(
                modifier = Modifier
                    .padding(end = 16.dp),
                isChecked = state.disableEnergySavingChecked,
                thumbColor = Color.White,
                onCheckedChange = { isChecked ->
                    event(ReminderContract.Event.SetDisableEnergySavingChecked(isChecked))
                    if (isChecked) {
                        requestIgnoreBatteryOptimizations(context)
                    }
                })
        }
    }
}

fun requestIgnoreBatteryOptimizations(context: Context) {
    val packageName = context.packageName
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:$packageName")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun handleNotificationRequest(
    context: Context,
    requestPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    event: (ReminderContract.Event) -> Unit,
) {
    val permission = Manifest.permission.POST_NOTIFICATIONS

    when {
        ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED -> {
            event(ReminderContract.Event.EnableNotifications(true))
        }

        (ActivityCompat.shouldShowRequestPermissionRationale(context as Activity, permission)) -> {
            requestPermissionLauncher.launch(permission)
        }

        else -> {
            event(ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility(true))
        }
    }
}


@Composable
fun AllowNotificationsBox(
    modifier: Modifier,
    iconId: Int,
    headerText: String,
    bodyText: String,
    showCloseIcon: Boolean = false,
    onClose: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(size = 17.dp),
                spotColor = Color.Black,
            )
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
            .background(color = Color(0xFF058CFA)),
        contentAlignment = Alignment.TopCenter
    ) {
        if (showCloseIcon) {
            Icon(
                painter = painterResource(R.drawable.ic_cross),
                tint = colorResource(R.color.white),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 42.dp, start = 12.dp)
                    .clip(CircleShape)
                    .size(30.dp)
                    .align(Alignment.TopStart)
                    .clickable { onClose() }
            )
        }
        Icon(
            painter = painterResource(iconId),
            tint = colorResource(R.color.white),
            contentDescription = null,
            modifier = Modifier
                .padding(top = 45.dp)
                .size(24.dp)
        )
        Column(
            modifier = Modifier
                .padding(top = 26.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = headerText,
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                        textAlign = TextAlign.Center,
                    ),

                    )
                Spacer(modifier = Modifier.weight(0.05f))
                Image(
                    painter = painterResource(R.drawable.ic_arrow_curvy),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 5.dp)
                        .weight(0.75f)
                        .height(60.dp),
                    contentScale = ContentScale.FillBounds
                )
                Spacer(modifier = Modifier.weight(0.2f))
            }
            Text(
                text = bodyText,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.NeurtalsAlphaL50),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.padding(horizontal = 55.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))


        }

    }
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val packageName = context.packageName
        powerManager.isIgnoringBatteryOptimizations(packageName)
    } else {
        true
    }
}
fun isPowerSavingModeEnabled(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isPowerSaveMode
}



