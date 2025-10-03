package com.hydroguru.app.presentation.profileScreen

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.auth.GoogleAuthHelper
import com.hydroguru.app.data.healthconnect.HealthConnectUtils
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.presentation.aboutApp.OpenEmailSender
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.common.LoadingAnimation
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.profileScreen.viewmodel.ProfileScreenContract
import com.hydroguru.app.presentation.profileScreen.viewmodel.ProfileScreenViewModel
import com.hydroguru.app.presentation.profileScreen.views.AppInfoColumn
import com.hydroguru.app.presentation.profileScreen.views.AppSettingsColumn
import com.hydroguru.app.presentation.profileScreen.views.LoginBottomSheet
import com.hydroguru.app.presentation.profileScreen.views.LogoutDialog
import com.hydroguru.app.presentation.profileScreen.views.RateUsDialog
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.presentation.welcomePage.SelectLanguageBottomSheet
import com.hydroguru.app.ui.mvi.collectInLaunchedEffect
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.launch


@Composable
fun ProfileScreen(
    mainViewModel: MainActivityViewModel,
    onSetupDailyGoal: () -> Unit,
    onProfileSettingsScreen: () -> Unit,
    onLogout: () -> Unit,
    onRegistration: () -> Unit,
    onGetPro: () -> Unit,
    onAboutApp: () -> Unit,
    onUnits: () -> Unit,
    onWidgetSettings: () -> Unit,
    goBack: () -> Unit,
) {
    val viewModel: ProfileScreenViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    LaunchedEffect(Unit) {
        event(ProfileScreenContract.Event.GetInfoFromDb)
    }
    val context = LocalContext.current
    val isProUser = mainViewModel.isProUser.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                event(ProfileScreenContract.Event.SetEmailSenderVisibility(false))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val activity = context as? ComponentActivity
    effect.collectInLaunchedEffect {
        when (it) {
            ProfileScreenContract.Effect.GoToLogin -> {
                event(ProfileScreenContract.Event.ChangeLogoutDialogVisibility(false))
            }

            is ProfileScreenContract.Effect.ShowToast -> {
                Toast.makeText(
                    context,
                    it.message,
                    Toast.LENGTH_LONG
                ).show()
            }

            ProfileScreenContract.Effect.GoToRegistration -> {
                onRegistration()
            }
        }
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(colorResource(R.color.ThemeRelatedBG))
        ) {
            Spacer(Modifier.height(56.dp + statusBarHeight))

            if (state.loggedIn == true && state.user != null) {
                AuthorizedUserHeader(
                    state.user.username,
                    state.user.email,
                    isPro = isProUser.value
                ) { onProfileSettingsScreen() }
                Spacer(modifier = Modifier.size(16.dp))

            } else {
                GuestHeader {
                    event(ProfileScreenContract.Event.ChangeLoginDialogVisibility(true))
                }
            }
            if (state.loggedIn == false) {
                Spacer(modifier = Modifier.size(16.dp))
            }
            if (state.user?.subscriptionType != SubscriptionType.PAID) {
                Image(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onGetPro() },
                    painter = painterResource(R.drawable.profile_pro_button),
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                )

                Spacer(Modifier.height(10.dp))
            }
            if (state.loggedIn == true) {
                ProfileButton(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorResource(R.color.ThemeRelatedMain)),
                    containerColorId = R.color.Transparent,
                    textColorId = R.color.ThemeRelatedContent,
                    leftIconId = R.drawable.ic_settings,
                    leftIconSize = 24.dp,
                    text = stringResource(R.string.profile_settings_title),
                    rightIconTintId = R.color.ThemeRelatedTertiary,
                    showRightIcon = true
                ) {
                    onProfileSettingsScreen()
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            HealthConnectSwitch(state, event)

            Spacer(modifier = Modifier.height(10.dp))

            AppSettingsColumn(
                state, event, onUnits = { onUnits() }, onSetupDailyGoal = {
                    onSetupDailyGoal()
                },
                onWidgetSettings = { onWidgetSettings() },
                onLanguage = {
                    event(
                        ProfileScreenContract.Event.ChangeLanguageBottomSheetVisibility(
                            true
                        )
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            AppInfoColumn(state, event, onAboutApp)

            Spacer(modifier = Modifier.height(10.dp))

            if (state.loggedIn == true) {
                ProfileButton(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorResource(R.color.ThemeRelatedMain)),
                    containerColorId = R.color.Transparent,
                    textColorId = R.color.ThemeRelatedContent,
                    leftIconId = R.drawable.ic_profile_logout,
                    leftIconSize = 24.dp,
                    text = stringResource(R.string.profile_log_out_btn),
                    rightIconTintId = R.color.ThemeRelatedTertiary,
                    showRightIcon = true
                ) {
                    event(ProfileScreenContract.Event.ChangeLogoutDialogVisibility(true))
                }
            }

            val bottomBarHeight = with(LocalDensity.current) {
                WindowInsetsCompat.toWindowInsetsCompat(
                    androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                ).systemWindowInsetBottom.toDp()
            }
            Spacer(Modifier.height(bottomBarHeight + 151.dp))

        }

        if (state.showLogoutDialog) {
            LogoutDialog(
                onDismiss = { event(ProfileScreenContract.Event.ChangeLogoutDialogVisibility(false)) },
                onLogout = {
                    onLogout()
                    event(ProfileScreenContract.Event.ClearLocalData)
                }
            )
        }

        if (state.showRateUsDialog) {
            RateUsDialog(
                selectedRate = state.selectedRating,
                onSelectRating = { event(ProfileScreenContract.Event.SelectRating(it)) },
                onRate = {
                    event(ProfileScreenContract.Event.ChangeRateUsDialogVisibility(false))
                    if (state.selectedRating <= 3) {
                        event(ProfileScreenContract.Event.SetEmailSenderVisibility(true))
                    } else {
                        val playStoreUrl =
                            "https://play.google.com/store/apps/details?id=${context.packageName}"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl))
                        context.startActivity(intent)
                    }
                }
            ) {
                event(ProfileScreenContract.Event.ChangeRateUsDialogVisibility(false))
            }
        }
        if (state.showEmailSender) {
            OpenEmailSender(ctx = context)
        }

        if (state.showLoginDialog) {
            LoginBottomSheet(
                onDismiss = { event(ProfileScreenContract.Event.ChangeLoginDialogVisibility(false)) },
                onContinueWithGoogle = {

                    if (activity != null) {
                        event(ProfileScreenContract.Event.SetLoginSource(LoginSource.GOOGLE))
                        GoogleAuthHelper().signIn(activity) { credential, throwable ->
                            if (credential != null) {
                                event.invoke(ProfileScreenContract.Event.SignIn(credential))
                            }
                            throwable?.printStackTrace()
                        }
                    }
                }
            )
        }
        if (state.isLoading) {
            LoadingAnimation()
        }
        if (state.showSelectLanguageBottomSheet) {
            SelectLanguageBottomSheet(
                currentLanguagesList = state.currentLanguagesList,
                currentQuery = state.currentSelectLanguageSearchQuery,
                selectedLanguage = state.selectedLanguage,
                onSelectLanguage = { event(ProfileScreenContract.Event.SelectLanguage(it)) },
                onDismiss = {
                    event(
                        ProfileScreenContract.Event.ChangeLanguageBottomSheetVisibility(
                            false
                        )
                    )
                    if (state.selectedLanguage != state.initialLanguage) {
                        val rootActivity = context as? android.app.Activity
                        rootActivity?.let {
                            restartApp(it)
                        }
                    }
                },
                onChangeQuery = {
                    event(
                        ProfileScreenContract.Event.ChangeSelectLanguageSearchQuery(
                            it
                        )
                    )
                }
            )
        }

        ButtonBack(modifier = Modifier.padding(start = 16.dp)) {
            goBack()
        }
    }
}

@Composable
fun HealthConnectSwitch(
    state: ProfileScreenContract.State,
    event: (ProfileScreenContract.Event) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showInstallPopup by remember { mutableStateOf(false) }

    val requestPermissions = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(HealthConnectUtils.PERMISSIONS)) {
            Toast.makeText(context, "Health Connect enabled", Toast.LENGTH_SHORT).show()
            event(ProfileScreenContract.Event.SetHealthConnectEnabled(true))
        } else {
            Toast.makeText(context, "Permissions rejected", Toast.LENGTH_SHORT).show()
            event(ProfileScreenContract.Event.SetHealthConnectEnabled(false))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        ProfileButton(
            containerColorId = R.color.ThemeRelatedMain,
            textColorId = R.color.ThemeRelatedContent,
            leftIconTint = Color.Unspecified,
            leftIconId = R.drawable.ic_health_connect,
            leftIconSize = 24.dp,
            text = stringResource(R.string.profile_health_connect_btn),
            showRightIcon = false,
            isClickable = false,
            rightIconTintId = R.color.ThemeRelatedTertiary,
        ) { }

        CustomSwitchButton(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            isChecked = state.isHealthConnectEnabled,
            thumbColor = Color.White,
            onText = "",
            offText = "",
            onCheckedChange = { isChecked ->
                if (isChecked) {
                    when (HealthConnectUtils.checkForHealthConnectInstalled(context)) {
                        HealthConnectClient.SDK_UNAVAILABLE -> {
                            Toast.makeText(
                                context,
                                "Health Connect is not supported on this device",
                                Toast.LENGTH_SHORT
                            ).show()
                            event(ProfileScreenContract.Event.SetHealthConnectEnabled(false))
                        }

                        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
                            showInstallPopup = true
                            event(ProfileScreenContract.Event.SetHealthConnectEnabled(false))
                        }

                        HealthConnectClient.SDK_AVAILABLE -> {
                            coroutineScope.launch {
                                if (HealthConnectUtils.checkPermissions()) {
                                    Toast.makeText(
                                        context,
                                        "Already connected ✅",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    event(ProfileScreenContract.Event.SetHealthConnectEnabled(true))
                                } else {
                                    requestPermissions.launch(HealthConnectUtils.PERMISSIONS)
                                }
                            }
                        }
                    }
                } else {
                    coroutineScope.launch {
                        HealthConnectUtils.disableHealthConnect()
                        Toast.makeText(context, "Health Connect disabled", Toast.LENGTH_SHORT).show()
                        event(ProfileScreenContract.Event.SetHealthConnectEnabled(false))
                    }
                }
            }
        )
    }

    if (showInstallPopup) {
        AlertDialog(
            onDismissRequest = { showInstallPopup = false },
            confirmButton = {
                Text(
                    text = "Install",
                    modifier = Modifier.clickable {
                        showInstallPopup = false
                        val uriString =
                            "market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW).apply {
                                setPackage("com.android.vending")
                                data = Uri.parse(uriString)
                                putExtra("overlay", true)
                                putExtra("callerId", this.`package`)
                            }
                        )
                    },
                    color = colorResource(R.color.PrimaryColorPrimary)
                )
            },
            title = { Text("Install Health Connect") },
            text = { Text("Health Connect is required to use dynamic goals.") }
        )
    }
}


@Composable
private fun GetProButton(onClick: () -> Unit) {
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
            ),
        containerColorId = R.color.Transparent,
        textColorId = R.color.white,
        leftIconId = R.drawable.ic_crown_in_frame,
        leftIconSize = 36.dp,
        text = stringResource(R.string.btn_get_pro),
        rightIconTintId = R.color.NeurtalsAlphaL30,
        showRightIcon = true
    ) { onClick() }
}


@Composable
fun GuestHeader(onLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        val preloaderLottieComposition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(
                R.raw.side_looking
            )
        )
        val preloaderProgress by animateLottieCompositionAsState(
            preloaderLottieComposition,
            iterations = LottieConstants.IterateForever,
            isPlaying = true
        )
        LottieAnimation(
            composition = preloaderLottieComposition,
            progress = preloaderProgress,
            modifier = Modifier
                .scale(1.8f)
                .size(69.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.profile_login_to_your_account),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.profile_guest_header_body),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        RoundedButton(
            text = stringResource(R.string.profile_login_btn),
            textColorId = R.color.white, containerColorId = R.color.dark,
            paddingValues = PaddingValues()
        ) {
            onLogin()
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun AuthorizedUserHeader(username: String, email: String, isPro: Boolean, onSettings: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(modifier = Modifier.padding(end = if (isPro) 18.dp else 0.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_user_avatar),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        top = if (isPro) 22.dp else 0.dp,
                        start = if (isPro) 16.dp else 0.dp
                    )
                    .size(64.dp)
            )
            if (isPro) {
                Icon(
                    painter = painterResource(R.drawable.ic_crown_inclined),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(38.dp),
                    tint = Color.Unspecified
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = username,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            if (isPro) {
                Icon(
                    painter = painterResource(R.drawable.ic_pro_label),
                    contentDescription = "pro",
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .width(34.dp)
                        .height(20.dp),
                    tint = Color.Unspecified
                )
            }
        }
        Text(
            text = email,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.height(24.dp))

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
    leftIconTint: Color = colorResource(R.color.ThemeRelatedContent),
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
            modifier = Modifier.size(leftIconSize), tint = leftIconTint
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

fun restartApp(activity: Activity) {
    activity?.startActivity(Intent.makeRestartActivityTask(activity.intent?.component))
}