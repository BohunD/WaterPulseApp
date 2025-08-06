package com.hydroguru.app.presentation.notificationsCenter

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.LayoutInflater
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.data.notification.NotificationType
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.historyReminders.SmallNativeAd
import com.hydroguru.app.presentation.homeScreen.TAB_STATISTICS
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.notificationsCenter.viewmodel.NotificationsContract
import com.hydroguru.app.presentation.notificationsCenter.viewmodel.NotificationsViewModel
import com.hydroguru.app.presentation.reminderScreen.views.TurnOnNotificationsDialog
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

@Composable
fun NotificationsScreen(
    mainActivityViewModel: MainActivityViewModel,
    onBackClicked: () -> Unit,
    onTips: () -> Unit,
    onChallengeNotification: () -> Unit,
    onReminder: () -> Unit,
    onStatistics: () -> Unit,
) {
    val viewModel: NotificationsViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    LaunchedEffect(Unit) {
        if (!mainActivityViewModel.isProUser.value && nativeAd == null) {
            nativeAd = mainActivityViewModel.nativeAd.firstOrNull { it != null }
            if (nativeAd == null)
                mainActivityViewModel.loadNativeAd()
        }
        event(NotificationsContract.Event.GetData)
    }
    val context = LocalContext.current
    val allNotifications = (state.todayNotifications + state.last30DaysNotifications)
        .sortedByDescending { it.dateTime }
    val waterReminderLimit = 100
    val filteredNotifications = mutableListOf<Notification>()
    var waterReminderCount = 0

    for (notification in allNotifications) {
        if (notification.notificationTypeName == NotificationType.WaterReminder.name) {
            if (waterReminderCount < waterReminderLimit) {
                filteredNotifications.add(notification)
                waterReminderCount++
            }
        } else {
            filteredNotifications.add(notification)
        }
    }

    val todayNotifications = filteredNotifications.filter {
        val notificationDate =
            LocalDateTime.parse(it.dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        notificationDate.toLocalDate() == LocalDateTime.now().toLocalDate()
    }
    val last30DaysNotifications = filteredNotifications.filter {
        val notificationDate =
            LocalDateTime.parse(it.dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        notificationDate.toLocalDate() != LocalDateTime.now().toLocalDate()
    }
    var wasPermissionRequested by remember { mutableStateOf(false) }
    var openedSettings by remember { mutableStateOf(false) }
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                event(NotificationsContract.Event.CheckNotificationsRequest)
            } else {
                if (wasPermissionRequested)
                    event(NotificationsContract.Event.ChangeTurnOnNotificationsDialogVisibility(true))
                event(NotificationsContract.Event.CheckNotificationsRequest)

            }
            wasPermissionRequested = true
        }
    )
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (openedSettings) {
                    openedSettings = false

                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedMain))

    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            ButtonBack {
                onBackClicked()
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.notifications),
                style = TextStyle(
                    fontSize = 40.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.height(11.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val unreadNumber =
                    todayNotifications.filter { !it.isRead }.size + last30DaysNotifications.filter { !it.isRead }.size
                Text(
                    text =
                    if (unreadNumber > 0)
                        stringResource(
                            R.string.value_unreads,
                            unreadNumber,
                        ) else {
                        stringResource(R.string.all_read)
                    },
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.sf_pro)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    )
                )
                Spacer(Modifier.weight(1f))
                if (unreadNumber > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(32.dp))
                            .clickable(
                                indication = null,
                                interactionSource = null,
                                onClick = { event(NotificationsContract.Event.ReadAll) })
                            .padding(horizontal = 2.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_read_all),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.read_all),
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = FontFamily(Font(R.font.sf_pro)),
                                fontWeight = FontWeight(590),
                                color = colorResource(R.color.PrimaryColorPrimary),
                                textAlign = TextAlign.Center,
                            )
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.dp
        )
        Spacer(Modifier.height(24.dp))
        if (state.last30DaysNotifications.isEmpty() && state.todayNotifications.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp)
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedGrayOnWhite)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_alert_empty),
                        contentDescription = null,
                        tint = colorResource(R.color.ThemeRelatedContent),
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.no_notifications_available),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.here_you_will_be_able_to_view_all_notifications_from_the_app),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    )
                )

            }
        } else {
            Text(
                text = stringResource(R.string.today),
                style = TextStyle(
                    fontSize = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(24.dp))
            todayNotifications.forEachIndexed { index, notification ->
                key(notification.id) {
                    NotificationItem(notification, onDelete = { deletedNotification ->
                        event(NotificationsContract.Event.DeleteNotification(deletedNotification))
                    }, onClick = {
                        event(NotificationsContract.Event.ReadNotification(notification))
                        when (notification.notificationTypeName) {
                            NotificationType.Static3Days.name -> {
                                mainActivityViewModel.currentTab = TAB_STATISTICS
                                onStatistics()
                            }

                            NotificationType.Static7Days.name -> {
                                mainActivityViewModel.currentTab = TAB_STATISTICS
                                onStatistics()
                            }

                            NotificationType.Static30Days.name -> {
                                mainActivityViewModel.currentTab = TAB_STATISTICS
                                onStatistics()
                            }

                            NotificationType.FiftyPercentGoal.name -> {
                                mainActivityViewModel.currentTab = TAB_STATISTICS
                                onStatistics()
                            }

                            NotificationType.OneHundredPercentGoal.name -> onStatistics()
                            NotificationType.RedAlarm.name -> onBackClicked()
                            NotificationType.OrangeAlarm.name -> onBackClicked()
                            NotificationType.WaterReminder.name -> onBackClicked()
                            NotificationType.TipsReminder.name -> onTips()
                            NotificationType.ChallengeReminder.name -> if (state.challengeIsActive) onChallengeNotification() else onBackClicked()
                            NotificationType.NotificationsDisabled.name -> onReminder()

                            NotificationType.BatterySavingModeActive.name -> {
                                requestIgnoreBatteryOptimizations(context)

                            }

                            NotificationType.NotificationsPermissionGranted.name -> {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val permission = Manifest.permission.POST_NOTIFICATIONS
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            permission
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        requestPermissionLauncher.launch(permission)
                                    }
                                }
                            }

                        }
                    })
                }
                Spacer(Modifier.height(8.dp))
                if (index == 1 && nativeAd != null) {
                    LaunchedEffect(index) {
                        mainActivityViewModel.useNativeAd()
                        mainActivityViewModel.loadNativeAd()
                        mainActivityViewModel.trackAdShown(
                            AnalyticsEvent.AdPlace.NOTIFICATION_SCREEN,
                            AnalyticsEvent.AdType.NATIVE
                        )
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        val context = LocalContext.current
                        val inflater = LayoutInflater.from(context)
                        val adView =
                            inflater.inflate(R.layout.native_ad_layout_small, null) as NativeAdView
                        SmallNativeAd(adView, nativeAd!!)
                    }
                }

            }
            if (last30DaysNotifications.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.last_30_days),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(24.dp))
                last30DaysNotifications.forEach { notification ->
                    key(notification.id) {
                        NotificationItem(notification, onDelete = { deletedNotification ->
                            event(NotificationsContract.Event.DeleteNotification(deletedNotification))
                        }, onClick = {})
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }

    if (state.showNotificationsRequestDialog) {
        TurnOnNotificationsDialog(
            onOpenSettings = {
                event(NotificationsContract.Event.ChangeTurnOnNotificationsDialogVisibility(false))
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                openedSettings = true
                context.startActivity(intent)
            },
            onDismiss = {
                event(
                    NotificationsContract.Event.ChangeTurnOnNotificationsDialogVisibility(
                        false
                    )
                )
            }
        )
    }
}

@Composable
fun NotificationItem(
    notification: Notification,
    onDelete: (Notification) -> Unit,
    onClick: () -> Unit,
) {
    var offsetX by remember { mutableStateOf(0f) }
    var isVisible by remember { mutableStateOf(true) }

    val swipeThreshold = with(LocalDensity.current) { 200.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.ThemeRelatedMain))
            .clickable { onClick() }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .then(
                    if (notification.notificationTypeName == NotificationType.RedAlarm.name || notification.notificationTypeName == NotificationType.OrangeAlarm.name) {
                        Modifier.padding(vertical = 8.dp)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 16.dp)
                .background(colorResource(R.color.RedGoogleBtn))
                .matchParentSize()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_delete_red),
                contentDescription = null,
                modifier = Modifier
                    .padding(22.dp)
                    .size(20.dp)
                    .align(Alignment.CenterEnd),
                tint = Color.White
            )
        }
        AnimatedVisibility(
            visible = isVisible,
            exit = fadeOut(animationSpec = tween(durationMillis = 300))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(offsetX.roundToInt(), 0) }
                    .then(
                        if (notification.notificationTypeName == NotificationType.RedAlarm.name) {
                            Modifier
                                .padding(horizontal = 16.dp)
                                .background(colorResource(R.color.ThemeRelatedMain))
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorResource(R.color.RedGoogleBtn))
                                .padding(12.dp)
                        } else if (notification.notificationTypeName == NotificationType.OrangeAlarm.name) {
                            Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .background(colorResource(R.color.ThemeRelatedMain))
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorResource(R.color.AccentsO100))
                                .padding(12.dp)
                        } else Modifier
                            .background(colorResource(R.color.ThemeRelatedMain))
                            .padding(horizontal = 12.dp)
                            .padding(vertical = 8.dp)
                    )
                    .then(
                        if (notification.notificationTypeName == NotificationType.RedAlarm.name ||
                            notification.notificationTypeName == NotificationType.OrangeAlarm.name ||
                            notification.notificationTypeName == NotificationType.BatterySavingModeActive.name ||
                            notification.notificationTypeName == NotificationType.NotificationsDisabled.name ||
                            notification.notificationTypeName == NotificationType.NotificationsPermissionGranted.name
                        )
                            Modifier
                        else {
                            Modifier.pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (-offsetX > swipeThreshold) {
                                            isVisible = false
                                            onDelete(notification)
                                        } else {
                                            offsetX = 0f
                                        }
                                    },
                                    onDragCancel = {
                                        offsetX = 0f
                                    }
                                ) { _, dragAmount ->
                                    if (dragAmount < 0) {
                                        offsetX =
                                            (offsetX + dragAmount).coerceAtLeast(-swipeThreshold * 2)
                                    }
                                }
                            }
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (notification.notificationTypeName) {
                    NotificationType.TipsReminder.name,
                    NotificationType.NotificationsDisabled.name,
                    NotificationType.NotificationsPermissionGranted.name,
                    NotificationType.BatterySavingModeActive.name,
                    -> {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.dp,
                                    color = colorResource(R.color.ThemeRelatedLines),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    when (notification.notificationTypeName) {
                                        NotificationType.TipsReminder.name -> R.drawable.ic_alert_empty
                                        else -> R.drawable.ic_notification_info
                                    }
                                ),
                                contentDescription = null,
                                tint = colorResource(R.color.ThemeRelatedContent),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    NotificationType.WaterReminder.name -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_notification_smile),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = Color.Unspecified
                        )
                    }

                    NotificationType.ChallengeReminder.name -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_notification_challenge),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = Color.Unspecified
                        )
                    }

                    NotificationType.RedAlarm.name -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_red_warning),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color.Unspecified
                        )
                    }

                    NotificationType.OrangeAlarm.name -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_orange_warning),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color.Unspecified
                        )
                    }

                    else -> {
                        Icon(
                            painter = painterResource(R.drawable.ic_notification_smile),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = Color.Unspecified
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                val annotatedText = buildAnnotatedString {
                    append(notification.text)
                    withStyle(
                        style = SpanStyle(
                            color = if (notification.notificationTypeName != NotificationType.OrangeAlarm.name && notification.notificationTypeName != NotificationType.RedAlarm.name)
                                colorResource(R.color.StaticSecondary)
                            else colorResource(R.color.NeurtalsAlphaL50)
                        )
                    ) {
                        append(getTimeAgo(notification.dateTime))
                    }
                }
                Box(
                    Modifier
                        .weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(45f)
                            .align(Alignment.CenterStart)
                            .then(
                                if (notification.notificationTypeName == NotificationType.WaterReminder.name) {
                                    Modifier
                                        .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                                        .padding(12.dp)
                                } else {
                                    Modifier
                                }
                            )
                    )
                    Text(
                        text = annotatedText,
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = if (notification.notificationTypeName != NotificationType.OrangeAlarm.name && notification.notificationTypeName != NotificationType.RedAlarm.name)
                                colorResource(R.color.ThemeRelatedContent)
                            else colorResource(R.color.white),
                        ),
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .fillMaxWidth()
                            .then(
                                if (notification.notificationTypeName == NotificationType.WaterReminder.name) {
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                                        .padding(12.dp)
                                } else {
                                    Modifier
                                }
                            )
                    )
                }

                if (!notification.isRead && notification.notificationTypeName != NotificationType.RedAlarm.name && notification.notificationTypeName != NotificationType.OrangeAlarm.name) {
                    Spacer(Modifier.width(12.dp))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .size(8.dp)
                            .background(Color(0xFFFF453A))
                    )
                }
            }
        }
    }
}

fun getTimeAgo(dateTimeString: String): String {
    try {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        val pastDateTime = LocalDateTime.parse(dateTimeString, formatter)
        val now = LocalDateTime.now()

        val days = ChronoUnit.DAYS.between(pastDateTime, now)
        val hours = ChronoUnit.HOURS.between(pastDateTime, now) % 24

        return when {
            days > 0 -> {
                val daysText = if (days == 1L) "day" else "days"
                if (hours > 0) {
                    val hoursText = if (hours == 1L) "hour" else "hours"
                    " $days $daysText $hours $hoursText ago"
                } else {
                    " $days $daysText ago"
                }
            }

            hours > 0 -> {
                val hoursText = if (hours == 1L) "hour" else "hours"
                " $hours $hoursText ago"
            }

            else -> " just now"
        }
    } catch (e: Exception) {
        return "Invalid date"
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