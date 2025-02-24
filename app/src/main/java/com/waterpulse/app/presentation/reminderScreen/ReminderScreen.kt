package com.waterpulse.app.presentation.reminderScreen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.presentation.common.CustomSwitchButton
import com.waterpulse.app.presentation.common.EditMessageDialog
import com.waterpulse.app.presentation.profileScreen.ProfileButton
import com.waterpulse.app.presentation.reminderScreen.soundsScreen.playSystemSound
import com.waterpulse.app.presentation.reminderScreen.viewmodel.ReminderContract
import com.waterpulse.app.presentation.reminderScreen.viewmodel.ReminderViewModel
import com.waterpulse.app.presentation.reminderScreen.views.MessageBox
import com.waterpulse.app.presentation.reminderScreen.views.NotificationSoundBox
import com.waterpulse.app.presentation.reminderScreen.views.ScheduleColumn
import com.waterpulse.app.presentation.reminderScreen.views.TurnOnNotificationsDialog
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.use


@Composable
fun ReminderScreen(
    onSounds: () -> Unit,
    onJoinPro: () ->Unit
) {
    val viewModel = hiltViewModel<ReminderViewModel>()
    val (state, event) = use(viewModel)
    val context = LocalContext.current


    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var permissionRequested by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        event(ReminderContract.Event.GetInfoFromDb)
    }
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                event(ReminderContract.Event.EnableNotifications(true))
            } else {
                Toast.makeText(context, "Permission denied for notifications", Toast.LENGTH_SHORT)
                    .show()
            }
            permissionRequested = true

        }
    )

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
            text = stringResource(R.string.reminder),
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
        Column(modifier = Modifier/*.padding(16.dp)*/) {
            NotificationToggleRow(state, context, event, requestPermissionLauncher)

        }
        Spacer(modifier = Modifier.height(12.dp))
        ScheduleColumn(
            state, event
        )
        Spacer(modifier = Modifier.height(12.dp))
        MessageBox(
            state.isProUser,
            state.currentMessage, isActive = state.notificationsEnabled,

        onClick =  {
            if ( state.isProUser) {
                event(ReminderContract.Event.ChangeEditMessageDialogVisibility(true))
                }else{
                    onJoinPro()
            }
        },
            onContainerClicked = {
                onJoinPro()
            })
        if (state.notificationsEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
            NotificationSoundBox(
                isPro = state.isProUser,
                currentSound = state.selectedSound ?: Sound("Default"),
                isPlaying = state.isPlaying,
                onPlay = { playSound() },
                onChangeSound = { onSounds() },
                onContainerClicked = {onJoinPro()})
        }
        Spacer(modifier = Modifier.height(bottomBarHeight + 116.dp))
    }

    if (state.showEditMessageDialog) {
        EditMessageDialog(
            header = stringResource(R.string.message),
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
    if(state.showTurnOnNotificationsDialog){
        TurnOnNotificationsDialog(
            onOpenSettings = {
                event(ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility(false))
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                context.startActivity(intent)
            },
            onDismiss = {event(ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility(false))}
        )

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
            AllowNotificationsBox(modifier = Modifier.padding(top = 25.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (!state.notificationsEnabled) Modifier.shadow(
                        elevation = 5.dp,
                        shape = RoundedCornerShape(size = 16.dp),
                        spotColor = Color.Black,
                    ) else Modifier
                )
        ) {
            ProfileButton(
                containerColorId = R.color.ThemeRelatedMain,
                textColorId = R.color.ThemeRelatedContent,
                leftIconId = if (state.notificationsEnabled) R.drawable.ic_notifications else R.drawable.ic_notifications_off,
                leftIconSize = if (state.notificationsEnabled) 24.dp else 19.dp,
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
                                event(ReminderContract.Event.EnableNotifications(true))
                            } else {
                                handleNotificationRequest(context, requestPermissionLauncher, event)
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

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun handleNotificationRequest(context: Context, requestPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>, event: (ReminderContract.Event)->Unit) {
    val permission = Manifest.permission.POST_NOTIFICATIONS
    when {
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED -> {
            event(ReminderContract.Event.EnableNotifications(true))
        }

        ActivityCompat.shouldShowRequestPermissionRationale(context as Activity, permission) -> {
            requestPermissionLauncher.launch(permission)
        }

        else -> {
            event(ReminderContract.Event.ChangeTurnOnNotificationsDialogVisibility(true))
        }
    }
}


@Composable
fun AllowNotificationsBox(modifier: Modifier) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(size = 17.dp),
                spotColor = Color.Black,
            )
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.GradientFullBlue1),
                    colorResource(R.color.GradientFullBlue2)
                ),
                angle = 270f
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_notifications),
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
                    text = stringResource(R.string.allow_notification),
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
                text = stringResource(R.string.we_will_help_you_not_forget_about_your_water_balance),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.NeurtalsAlphaL50),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.height(16.dp))


        }

    }
}

