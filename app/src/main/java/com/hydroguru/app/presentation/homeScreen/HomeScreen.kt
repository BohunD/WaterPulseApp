package com.hydroguru.app.presentation.homeScreen

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.auth.GoogleAuthHelper
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.domain.models.Challenge
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.domain.models.SharePlace
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.ConfirmDeleteModalBottomSheet
import com.hydroguru.app.presentation.common.LoadingAnimation
import com.hydroguru.app.presentation.homeScreen.overlay.ManageOverlayItems
import com.hydroguru.app.presentation.homeScreen.overlay.OverlayPositionInfo
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenTab
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenViewModel
import com.hydroguru.app.presentation.homeScreen.views.AfterThreeIntakesDialog
import com.hydroguru.app.presentation.homeScreen.views.AfterTwoIntakesDialog
import com.hydroguru.app.presentation.homeScreen.views.CalculateTotalDrankBottomSheet
import com.hydroguru.app.presentation.homeScreen.views.CalendarView
import com.hydroguru.app.presentation.homeScreen.views.ChallengeFinishedDialog
import com.hydroguru.app.presentation.homeScreen.views.DailyGoalAchievedDialog
import com.hydroguru.app.presentation.homeScreen.views.DailyGoalAchievedDialogView
import com.hydroguru.app.presentation.homeScreen.views.HistoryTabContent
import com.hydroguru.app.presentation.homeScreen.views.HydrationChallengeDialog
import com.hydroguru.app.presentation.homeScreen.views.IntakeCarousel
import com.hydroguru.app.presentation.homeScreen.views.NotLoggedInNotification
import com.hydroguru.app.presentation.homeScreen.views.NotificationsOffDialog
import com.hydroguru.app.presentation.homeScreen.views.ShowRandomProDialog
import com.hydroguru.app.presentation.homeScreen.views.StatisticsTabContent
import com.hydroguru.app.presentation.homeScreen.views.TabView
import com.hydroguru.app.presentation.homeScreen.views.TipsCollectionsSection
import com.hydroguru.app.presentation.homeScreen.views.TodayIntakeSection
import com.hydroguru.app.presentation.homeScreen.views.UnlockTipDialog
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.profileScreen.views.LoginBottomSheet
import com.hydroguru.app.presentation.profileScreen.views.RateUsDialog
import com.hydroguru.app.presentation.util.ShareView
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper
import com.hydroguru.app.ui.activity.MainActivity
import com.hydroguru.app.ui.mvi.collectInLaunchedEffect
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    mainViewModel: MainActivityViewModel,
    onHistoryReminders: (LocalDate) -> Unit,
    onReminderScreen: (Boolean) -> Unit,
    onGetPro: () -> Unit,
    onTips: (TipInfo) -> Unit,
    onHydrationTrack: () -> Unit,
    onSetupDailyGoal: () -> Unit,
    onNotifications: () -> Unit,
    onAboutApp: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val viewModel: HomeScreenViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    val context = LocalContext.current
    val isRewardedAdLoaded by mainViewModel.isRewardedAdLoaded.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val activity = context as? ComponentActivity
    val monthPriceText = mainViewModel.planPrices.collectAsState().value.monthlyPrice
    val isProUser = mainViewModel.isProUser.collectAsState()

    var overlayInfoMap: MutableMap<Int, OverlayPositionInfo?> by remember {
        mutableStateOf(
            mutableMapOf()
        )
    }
    var isOverlayVisible by remember { mutableStateOf(true) }
    var overlayItemSizeMap by remember { mutableStateOf<MutableMap<Int, DpSize?>>(mutableMapOf()) }
    var currentGuideStepIndex by remember { mutableIntStateOf(1) }

    val density = LocalDensity.current

    val bottomBarHeight =
        with(LocalDensity.current) {
            WindowInsetsCompat
                .toWindowInsetsCompat(
                    androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets,
                ).systemWindowInsetBottom
                .toDp()
        }
    DisposableEffect(Unit) {
        onDispose {
            mainViewModel.currentTab = TAB_CALENDAR
        }
    }
    val initialTab = mainViewModel.currentTab
    LaunchedEffect(initialTab) {
        when (initialTab) {
            TAB_CALENDAR -> event(Event.SelectTab(HomeScreenTab.CALENDAR))
            TAB_HISTORY -> event(Event.SelectTab(HomeScreenTab.HISTORY))
            TAB_STATISTICS -> event(Event.SelectTab(HomeScreenTab.STATISTICS))
        }
    }
    LaunchedEffect(isRewardedAdLoaded) {
        if (!isRewardedAdLoaded && state.isProUser == false) {
            mainViewModel.loadRewardedAd()
        }
    }
    LaunchedEffect(isProUser) {
        if (isProUser.value && state.isProUser != true) {
            viewModel.forceProUser()
        }
    }
    effect.collectInLaunchedEffect {
        when (it) {
            is HomeScreenContract.Effect.ShowToast -> {
                Toast.makeText(context, it.text, Toast.LENGTH_LONG).show()
            }

            HomeScreenContract.Effect.RefreshUserData -> {
                mainViewModel.refreshUserInfo()
            }
        }
    }

    LaunchedEffect(Unit) {
        keyboardController?.hide()
        event(Event.GetInfoFromDB)
    }
    LaunchedEffect(state.isProUser) {
        if (state.isProUser == false) {
            event(Event.ChangeSalesDialogVisibility(true))
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    event(Event.UpdateNextReminder)
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    var heightDailyGoal by remember { mutableStateOf<Int?>(null) }
    var widthDailyGoal by remember { mutableStateOf<Int?>(null) }

    val statusBarHeight =
        with(LocalDensity.current) {
            WindowInsetsCompat
                .toWindowInsetsCompat(
                    androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets,
                ).systemWindowInsetTop
                .toDp()
        }

    var selectedPeriod by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val screenHeightDp = with(density) {
        LocalConfiguration.current.screenHeightDp
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize(),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(colorResource(R.color.ThemeRelatedBg2))
                    .verticalScroll(scrollState)
                    .gradientBackground(
                        colors =
                            listOf(
                                Color(0xFF5FEEF2).copy(alpha = 0.7f),
                                Color(0xFF5FEEF2).copy(alpha = 0.5f),
                                colorResource(R.color.transparent),
                                colorResource(R.color.transparent),
                                colorResource(R.color.transparent),
                                colorResource(R.color.transparent),
                                colorResource(R.color.transparent),
                                colorResource(R.color.transparent),
                            ),
                        angle = 270f,
                    ),
        ) {
            Box(
                modifier =
                    Modifier
                        .height(400.dp)
                        .fillMaxWidth()
                        .align(Alignment.TopEnd)
                        .offset(x = 150.dp, y = (-20).dp)
                        .background(
                            brush =
                                Brush.radialGradient(
                                    colors =
                                        listOf(
                                            Color(0xFF058CFA).copy(alpha = 0.6f),
                                            Color(0xFF058CFA).copy(alpha = 0.3f),
                                            Color.Transparent,
                                        ),
                                    radius = 500f,
                                ),
                            shape = CircleShape,
                        ),
            )

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Color.Transparent,
                        ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(statusBarHeight))

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier =
                        Modifier
                            .padding(horizontal = 17.dp)
                            .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.home_welcome),
                            style =
                                TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                                    fontWeight = FontWeight(400),
                                    color = colorResource(R.color.ThemeRelatedContent),
                                ),
                        )
                        Text(
                            text = state.username,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style =
                                TextStyle(
                                    fontSize = 32.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(800),
                                    color = colorResource(R.color.ThemeRelatedContent),
                                    textAlign = TextAlign.Start,
                                ),
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Box(
                        modifier =
                            Modifier
                                .height(40.dp)
                                .width(46.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        color = Color(0x33FFFFFF),
                                        shape = RoundedCornerShape(size = 100.dp),
                                    )
                                    .clickable { onNotifications() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_alert_empty),
                                tint = Color.Unspecified,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        if (state.unreadNotificationsNumber > 0) {
                            Text(
                                text = state.unreadNotificationsNumber.toString(),
                                style =
                                    TextStyle(
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(700),
                                        color = colorResource(R.color.white),
                                        textAlign = TextAlign.Center,
                                    ),
                                modifier =
                                    Modifier
                                        .size(
                                            16.dp,
                                        )
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(colorResource(R.color.SuccessFail100)),
                            )
                        }
                    }

                    Spacer(Modifier.width(13.dp))

                    val preloaderLottieComposition by rememberLottieComposition(
                        LottieCompositionSpec.RawRes(
                            R.raw.side_looking,
                        ),
                    )

                    val preloaderProgress by animateLottieCompositionAsState(
                        preloaderLottieComposition,
                        iterations = LottieConstants.IterateForever,
                        isPlaying = true,
                    )

                    val interactionSource = remember { MutableInteractionSource() }
                    LottieAnimation(
                        composition = preloaderLottieComposition,
                        progress = preloaderProgress,
                        modifier =
                            Modifier
                                .scale(1.8f)
                                .size(44.dp)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) {
                                    val intent = Intent(context, MainActivity::class.java)
                                    context.startActivity(intent)
                                },
                    )
                }
                Spacer(Modifier.height(18.dp))
                TodayIntakeSection(
                    state.currentIntake,
                    state.goalIntake,
                    state.animationPercentage,
                    state.waterMeasureName,
                    currentGuideStepIndex = currentGuideStepIndex,
                    onOverlayInfoReceived = { index, info ->
                        overlayInfoMap[index] = info
                    },
                    onSizeReceived = { index, size ->
                        overlayItemSizeMap[index] = size
                    }
                ) {
                    onSetupDailyGoal()
                }
                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            overlayInfoMap[3] = (
                                    OverlayPositionInfo(
                                        position = coords.positionInWindow(),
                                        size = coords.size
                                    )
                                    )
                            val sizeDp = with(density) {
                                coords.size.toSize().toDpSize()
                            }
                            overlayItemSizeMap[3] = sizeDp
                        }) {
                    Spacer(modifier = Modifier.height(9.dp))
                    Text(
                        text = stringResource(R.string.home_add_water_intake),
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(500),
                                color = colorResource(R.color.StaticSecondary),
                            ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    IntakeCarousel(state.waterMeasureName, state.defaultIntakeVolume) {
                        event(Event.LockDefaultWaterIntake(it))
                    }

                    Spacer(modifier = Modifier.size(20.dp))

                    ButtonsRow(
                        showBackBtn = !state.backButtonLocked,
                        challengeIsActive = state.challengeIsActive,
                        challengeDuration = state.daysOfChallenge,
                        challengeTarget = state.challengeTargetDays,
                        onBackBtnClicked = { event(Event.ClickBack) },
                        onPlusBtnClicked = {
                            mainViewModel.trackWaterIntake()
                            event(Event.AddWaterIntake)
                        },
                        onChallengeButtonClicked = {
                            if (state.challengeIsActive) {
                                onHydrationTrack()
                            } else {
                                event(Event.ChangeChallengeDialogVisibility(true))
                            }
                        },
                    )
                    if (state.showNotLoggedInNotification) {
                        NotLoggedInNotification(onClose = {
                            event(Event.HideNotLoggedInNotification)
                        }, onLogin = {
                            event(Event.ChangeLoginDialogVisibility(true))
                        })
                    }
                }
                LaunchedEffect(state.tipsList) {
                    val allImageUrls = state.tipsList
                        .mapNotNull { it.images }
                        .flatten()
                    preloadTipImages(context, allImageUrls)
                }

                TipsCollectionsSection(itemsList = state.tipsList, onUpdateTips = {
                    event(Event.UpdateTipsInfo)
                }) {
                    if (it.isLocked) {
                        event(Event.SelectTip(it))
                        event(Event.ChangeUnlockTipDialogVisibility(true))
                    } else {
                        onTips(it)
                        event(Event.LogViewTipAnalytics(it.id))
                    }
                }
                Spacer(Modifier.height(25.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    TabView(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clickable(
                                    indication = null,
                                    interactionSource = null,
                                    onClick = { event(Event.SelectTab(HomeScreenTab.CALENDAR)) }),
                        tab = HomeScreenTab.CALENDAR,
                        isSelected = state.selectedTab == HomeScreenTab.CALENDAR,
                    )
                    TabView(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clickable(
                                    indication = null,
                                    interactionSource = null,
                                    onClick = { event(Event.SelectTab(HomeScreenTab.HISTORY)) }),
                        tab = HomeScreenTab.HISTORY,
                        isSelected = state.selectedTab == HomeScreenTab.HISTORY,
                    )
                    TabView(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clickable(
                                    indication = null,
                                    interactionSource = null,
                                    onClick = { event(Event.SelectTab(HomeScreenTab.STATISTICS)) }),
                        tab = HomeScreenTab.STATISTICS,
                        isSelected = state.selectedTab == HomeScreenTab.STATISTICS,
                    )
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(colorResource(R.color.ThemeRelatedMain))
                ) {
                    when (state.selectedTab) {
                        HomeScreenTab.CALENDAR -> {
                            state.currentStatisticsDay?.let {
                                CalendarView(
                                    selectedDate = it,
                                    modifier = Modifier.fillMaxWidth(),
                                    showDataStoredDeeply = false,
                                    headerText = state.currentCalendarMonth,
                                    nextButtonEnabled = state.nextMonthBtnEnabled,
                                    state.goalIntake,
                                    state.monthStatisticsList,
                                    state.calendarAnimatedText,
                                    event,
                                    { onHistoryReminders(it) },
                                    onAboutApp = onAboutApp
                                )
                            }
                        }

                        HomeScreenTab.HISTORY -> {
                            HistoryTabContent(
                                mainViewModel, state, event, onReminderScreen, {
                                    onHistoryReminders(
                                        LocalDate.now(),
                                    )
                                },
                                onAboutApp
                            )
                        }

                        HomeScreenTab.STATISTICS -> {
                            StatisticsTabContent(
                                state,
                                context,
                                event,
                                { selectedPeriod = it },
                                onAboutApp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(bottomBarHeight + 151.dp))
                }
            }
        }
        if (state.showIntakeAddedToast) {
            IntakeAddedToast(
                Modifier.align(Alignment.BottomCenter),
                bottomBarHeight,
                state,
                event,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 42.dp)
                .padding(horizontal = 14.dp)
                .fillMaxWidth(0.33f)
                .height(44.dp)
                .onGloballyPositioned { coords ->
                    overlayInfoMap[4] = (
                            OverlayPositionInfo(
                                position = coords.positionInWindow(),
                                size = coords.size
                            )
                            )
                    val sizeDp = with(density) {
                        coords.size.toSize().toDpSize()
                    }
                    overlayItemSizeMap[4] = sizeDp
                }
        )
    }

    if (isOverlayVisible && !state.userViewedMainScreen) {
        ManageOverlayItems(
            state,
            true,
            overlayInfoMap[currentGuideStepIndex],
            overlayItemSizeMap[currentGuideStepIndex],
            currentGuideStepIndex,
            onReminderClick = {onReminderScreen(false)},
            onAddWaterClick = {
                mainViewModel.trackWaterIntake()
                event(Event.AddWaterIntake)
            },
            onDismiss = {
                isOverlayVisible = false
                event(Event.HideGuide)
                        },
            onNext = {
                if(currentGuideStepIndex==2 && screenHeightDp < 700) {
                    val offsetPx = with(density) { 200.dp.toPx() }
                    coroutineScope.launch {
                        scrollState.animateScrollTo(
                            scrollState.value + offsetPx.toInt()
                        )
                        delay(50)
                        currentGuideStepIndex += 1
                    }
                }else
                    currentGuideStepIndex += 1
            }
        )
    } else if (state.userViewedMainScreen) {
        ManageDialogs(
            state,
            event,
            monthPriceText,
            context,
            widthDailyGoal,
            heightDailyGoal,
            onGetPro,
            activity,
            coroutineScope,
            mainViewModel,
            selectedPeriod,
            onTips,
            onReminderScreen,
        )
    }


}

@Composable
private fun IntakeAddedToast(
    modifier: Modifier,
    bottomBarHeight: Dp,
    state: HomeScreenContract.State,
    event: (Event) -> Unit,
) {
    var visible by remember { mutableStateOf(true) }
    val ozText = stringResource(R.string.setup_goal_oz_placeholder)
    val mlText = stringResource(R.string.setup_goal_ml_placeholder)
    val intakeVolume =
        remember {
            val volume =
                if (state.waterMeasureName == WaterMeasure.OUNCES.name) {
                    UnitConverter.millilitersToOunces(state.defaultIntakeVolume)
                } else {
                    state.defaultIntakeVolume
                }
            volume to if (state.waterMeasureName == WaterMeasure.OUNCES.name) ozText else mlText
        }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(100)),
        exit = fadeOut(animationSpec = tween(500)),
        modifier = modifier,
    ) {
        LaunchedEffect(Unit) {
            delay(5000)
            visible = false
            delay(500)
            event(Event.ChangeIntakeAddedToastVisibility(false))
        }

        Box(
            modifier =
                Modifier
                    .padding(bottom = 110.dp + bottomBarHeight)
                    .fillMaxWidth(0.7f)
                    .clip(RoundedCornerShape(75.dp))
                    .gradientBackground(
                        colors =
                            listOf(
                                colorResource(R.color.ThemeRelatedSecondary),
                                colorResource(R.color.NavBarGradient1),
                                colorResource(R.color.NavBarGradient2),
                            ),
                        angle = 270f,
                    )
                    .padding(0.7.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(75.dp))
                        .gradientBackground(
                            colors =
                                listOf(
                                    colorResource(R.color.NavBarGradient1),
                                    colorResource(R.color.NavBarGradient2),
                                ),
                            angle = 270f,
                        ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_tick_green),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
                            .size(16.dp)
                            .scale(1.1f),
                    tint = Color.Unspecified,
                )
                Spacer(Modifier.width(8.dp))

                Text(
                    text = stringResource(
                        R.string.home_intake_added,
                        intakeVolume.first,
                        intakeVolume.second
                    ),
                    style =
                        TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.lato)),
                            fontWeight = FontWeight(400),
                            color = Color.White,
                        ),
                    modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
                )

                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))

                val interactionSource = remember { MutableInteractionSource() }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                visible = false
                                event(Event.ClickBack)
                                CoroutineScope(Dispatchers.Main).launch {
                                    delay(300)
                                    event(Event.ChangeIntakeAddedToastVisibility(false))
                                }
                            }
                            .padding(end = 12.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_undo),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White.copy(alpha = 0.5f),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.home_undo),
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                fontFamily = FontFamily(Font(R.font.lato)),
                                fontWeight = FontWeight(400),
                                color = Color.White.copy(alpha = 0.5f),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ManageDialogs(
    state: HomeScreenContract.State,
    event: (Event) -> Unit,
    monthPriceText: String,
    context: Context,
    widthDailyGoal: Int?,
    heightDailyGoal: Int?,
    onGetPro: () -> Unit,
    activity: ComponentActivity?,
    coroutineScope: CoroutineScope,
    mainViewModel: MainActivityViewModel,
    selectedPeriod: String,
    onTips: (TipInfo) -> Unit,
    onReminderScreen: (Boolean) -> Unit,
) {
    var widthDailyGoal1 = widthDailyGoal
    var heightDailyGoal1 = heightDailyGoal

    if (state.isLoading) {
        LoadingAnimation()
    }

    val notificationsAreOffDialogShowed =
        mainViewModel.showNotificationsAreOffDialog.collectAsState()
    if (notificationsAreOffDialogShowed.value && !state.notificationsEnabled) {
        var showDialog by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            delay(400)
            showDialog = true
        }
        if (showDialog && notificationsAreOffDialogShowed.value) {
            NotificationsOffDialog(
                {
                    mainViewModel.setShowNotificationsAreOffDialog(false)
                    onReminderScreen(true)
                },
            ) {
                mainViewModel.setShowNotificationsAreOffDialog(false)
            }
        }
    } else if (state.showHalfGoalAchieved == true) {
        DailyGoalAchievedDialog(
            isFull = false,
            onDismiss = { event(Event.SetHalfGoalAchievedVisibility(false)) },
        ) {
            val shareView = ShareView(context, null, 0)
            shareView.setContent {
                DailyGoalAchievedDialogView(
                    isFull = false,
                    currentVolume = state.currentIntake.replace(" ", ""),
                    goalVolume = state.goalIntake.replace(" ", ""),
                ) { width, height ->
                    widthDailyGoal1 = width
                    heightDailyGoal1 = height
                }
            }

            val rootView = (context as? Activity)?.findViewById<ViewGroup>(android.R.id.content)
            rootView?.addView(shareView)

            shareView.post {
                if (heightDailyGoal1 != null && widthDailyGoal1 != null) {
                    shareView.setDimensions(heightDailyGoal1!!, widthDailyGoal1!!)

                    shareView.post {
                        shareView.captureAndShare("Check out my achievements!")
                        rootView?.removeView(shareView)
                    }
                }
            }
            event(Event.LogShareAnalytics(SharePlace.HALF_GOAL_ACHIEVED_DIALOG))
        }
    } else if (state.showFullGoalAchieved == true) {
        DailyGoalAchievedDialog(
            isFull = true,
            onDismiss = { event(Event.SetFullGoalAchievedVisibility(false)) },
        ) {
            val shareView = ShareView(context, null, 0)
            shareView.setContent {
                DailyGoalAchievedDialogView(
                    isFull = true,
                    currentVolume = state.currentIntake.replace(" ", ""),
                    goalVolume = state.goalIntake.replace(" ", ""),
                ) { width, height ->
                    widthDailyGoal1 = width
                    heightDailyGoal1 = height
                }
            }

            val rootView = (context as? Activity)?.findViewById<ViewGroup>(android.R.id.content)
            rootView?.addView(shareView)

            shareView.post {
                if (heightDailyGoal1 != null && widthDailyGoal1 != null) {
                    shareView.setDimensions(heightDailyGoal1!!, widthDailyGoal1!!)

                    shareView.post {
                        shareView.captureAndShare("Check out my achievements!")
                        rootView?.removeView(shareView)
                    }
                }
            }
            event(Event.LogShareAnalytics(SharePlace.GOAL_ACHIEVED_DIALOG))
        }
    } else if (state.showSalesDialog && state.isProUser == false) {
        ShowRandomProDialog(
            buttonText = state.getProDialogButtonText,
            monthPriceText = monthPriceText,
            onDismiss = {
                mainViewModel.trackAdShown(
                    AnalyticsEvent.AdPlace.PRO_DIALOG,
                    AnalyticsEvent.AdType.INTERSTITIAL
                )
                mainViewModel.showInterstitialAd(context as Activity) {
                    event(Event.ChangeSalesDialogVisibility(false))
                }
            },
            onGetPro = {
                onGetPro()
                event(Event.ChangeSalesDialogVisibility(false))
            },
        )
    } else if (state.showRemoveRecordBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.home_history_record_options),
            buttonText = stringResource(R.string.btn_remove),
            onRemove = { event(Event.DeleteRecord) },
            onDismiss = { event(Event.HideRecordOptions) },
        )
    } else if (state.showRemoveReminderBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.reminder_reminder_options),
            buttonText = stringResource(R.string.btn_remove),
            onRemove = { event(Event.CancelNextReminder) },
            onDismiss = { event(Event.ShowRemoveReminderBottomSheet(false)) },
        )
    } else if (state.showLoginDialog) {
        LoginBottomSheet(
            onDismiss = { event(Event.ChangeLoginDialogVisibility(false)) },
            onContinueWithGoogle = {
                if (activity != null) {
                    event(Event.SetLoginSource(LoginSource.GOOGLE))
                    GoogleAuthHelper().signIn(activity) { credential, throwable ->
                        if (credential != null) {
                            event.invoke(Event.SignIn(credential))
                        }
                        throwable?.printStackTrace()
                    }
                }
            }
        )
    } else if (state.showChallengeFinishedDialog) {
        ChallengeFinishedDialog(
            challengeDuration = state.finishedChallengeDuration,
            challengeReward = state.finishedChallengeReward,
            onDismiss = { event(Event.ChangeChallengeFinishedDialogVisibility(false)) },
        ) {
            event(Event.ChangeChallengeFinishedDialogVisibility(false))
        }
    } else if (state.showCalculateTotalDrankBottomSheet) {
        CalculateTotalDrankBottomSheet(
            onDismiss = {
                event(Event.ChangeTotalDrankBottomSheetVisibility(false))
            },
            onSeeSuccess = {
                if (state.showTotalDrankAd) {
                    coroutineScope.launch {
                        activity?.let {
                            mainViewModel.trackAdShown(
                                AnalyticsEvent.AdPlace.STATS_CALCULATION,
                                AnalyticsEvent.AdType.REWARDED
                            )
                            mainViewModel.showRewardedAd(it) { success ->
                                if (success) {
                                    event(Event.GetTotalDrank(selectedPeriod))
                                    event(Event.ChangeTotalDrankBottomSheetVisibility(false))
                                    event(Event.AddAvailableDrankPeriod(selectedPeriod))
                                }
                            }
                        }
                    }
                } else {
                    event(Event.GetTotalDrank(selectedPeriod))
                    event(Event.ChangeTotalDrankBottomSheetVisibility(false))
                    event(Event.AddAvailableDrankPeriod(selectedPeriod))
                }
            },
        )
    } else if (state.showAfterTwoIntakesDialog) {
        AfterTwoIntakesDialog(onGotIt = { doNotShow ->
            if (doNotShow) {
                event(Event.SetDoNotShowAfterTwoIntakesDialog)
            }
            event(Event.ChangeAfterTwoIntakesDialogVisibility(false))
        }, onDismiss = {
            event(Event.ChangeAfterTwoIntakesDialogVisibility(false))
        })
    } else if (state.showAfterThreeIntakesDialog) {
        AfterThreeIntakesDialog(
            onWatchAd = {
                coroutineScope.launch {
                    activity?.let {
                        mainViewModel.trackAdShown(
                            AnalyticsEvent.AdPlace.INTAKE_LIMIT_DIALOG,
                            AnalyticsEvent.AdType.REWARDED
                        )
                        mainViewModel.showRewardedAd(it) { success ->
                            if (success) {
                                event(Event.AddWaterIntake)
                                event(Event.SetAfterThreeIntakesAdShown)
                                event(Event.ChangeAfterThreeIntakesDialogVisibility(false))
                            }
                        }
                    }
                }
            },
            onDismiss = { event(Event.ChangeAfterThreeIntakesDialogVisibility(false)) },
        )
    } else if (state.showUnlockTipsDialog) {
        state.selectedTip?.let { tip ->
            UnlockTipDialog(
                tip,
                onWatchAd = {
                    if (state.showUnlockTipDialogAd) {
                        mainViewModel.trackAdShown(
                            AnalyticsEvent.AdPlace.TIPS_SCREEN,
                            AnalyticsEvent.AdType.REWARDED
                        )
                        mainViewModel.showRewardedAd(activity as Activity) {
                            val unlockedTip = tip.copy(isLocked = false)
                            event(Event.UpdateTip(unlockedTip))
                            event(Event.LogUnlockTipAnalytics(tip.id))
                            onTips(unlockedTip)
                        }
                    } else {
                        val unlockedTip = tip.copy(isLocked = false)
                        event(Event.UpdateTip(unlockedTip))
                        event(Event.LogUnlockTipAnalytics(tip.id))
                        onTips(unlockedTip)
                    }
                },
                onDismiss = { event(Event.ChangeUnlockTipDialogVisibility(false)) },
            )
        }
    } else if (state.showChallengeDialog && !state.challengeIsActive) {
        HydrationChallengeDialog(
            selectedChallengeDuration = state.selectedChallenge?.durationDays ?: 3,
            onStart = { event(Event.StartChallenge) },
            onDismiss = { event(Event.ChangeChallengeDialogVisibility(false)) },
            onSelectChallenge = { challengeDuration ->
                val rewardDays =
                    when (challengeDuration) {
                        3 -> 3
                        7 -> 14
                        30 -> 90
                        else -> 0
                    }
                val dateTimeFormatter: DateTimeFormatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val challenge =
                    Challenge(
                        startDateTime = LocalDateTime.now().format(dateTimeFormatter),
                        durationDays = challengeDuration,
                        rewardProDays = rewardDays,
                        finishDateTime =
                            LocalDateTime
                                .now()
                                .plusDays(challengeDuration.toLong())
                                .format(dateTimeFormatter),
                    )
                event(Event.SelectChallenge(challenge))
            },
        )
    } else if (state.showRateUsDialog) {
        RateUsDialog(
            selectedRate = state.selectedRating,
            onSelectRating = { event(Event.SelectRating(it)) },
            onRate = { event(Event.ChangeRateUsDialogVisibility(false, true)) },
            onDismiss = { event(Event.ChangeRateUsDialogVisibility(false, false)) },
        )
    }
}

@Composable
fun ButtonsRow(
    showBackBtn: Boolean,
    challengeIsActive: Boolean,
    challengeDuration: Int,
    challengeTarget: Int,
    onBackBtnClicked: () -> Unit,
    onPlusBtnClicked: () -> Unit,
    showAnimation: Boolean = true,
    onChallengeButtonClicked: () -> Unit,
) {
    val hapticHelper = rememberHapticFeedbackHelper()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBackBtn) {
            Box(
                modifier =
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.HomeHydrationGoalContainer))
                        .clickable {
                            hapticHelper.low()
                            onBackBtnClicked()
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            Spacer(modifier = Modifier.size(64.dp))
        }
        Spacer(modifier = Modifier.width(1.dp))

        Box(
            modifier =
                Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.HomeHydrationGoalContainer))
                    .clickable {
                        hapticHelper.medium()
                        onPlusBtnClicked()
                    },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = null,
                modifier =
                    Modifier
                        .padding(1.dp)
                        .size(32.dp),
                tint = Color.White,
            )
        }
        Spacer(modifier = Modifier.width(1.dp))

        ChallengeButton(challengeIsActive, challengeDuration, challengeTarget, showAnimation) {
            onChallengeButtonClicked()
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ChallengeButton(
    challengeIsActive: Boolean,
    challengeDuration: Int,
    challengeTarget: Int,
    showAnimation: Boolean = true,
    onClick: () -> Unit,
) {
    var showIcon by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (showAnimation) {
            while (true) {
                delay(3000)
                showIcon = !showIcon
            }
        }
    }
    Box(
        modifier =
            Modifier
                .size(80.dp)
                .background(
                    brush =
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    Color(0xFFFFCE0A),
                                    Color(0xFFFFCE0A),
                                    Color.Transparent,
                                ),
                        ),
                )
                .padding(bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .padding(top = 1.5.dp)
                    .size(62.dp)
                    .clip(CircleShape)
                    .gradientBackground(
                        colors =
                            listOf(
                                colorResource(R.color.ChallengeYellowGradientStart),
                                colorResource(R.color.ChallengeYellowGradientEnd),
                            ),
                        angle = 315f,
                    )
                    .clickable {
                        onClick()
                    },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                modifier = Modifier.size(62.dp),
                targetState = showIcon,
                transitionSpec = {
                    (
                            slideInVertically(
                                animationSpec = tween(700),
                                initialOffsetY = { fullHeight: Int -> fullHeight },
                            ) + fadeIn() with slideOutVertically(
                                animationSpec = tween(700),
                                targetOffsetY = { fullHeight: Int -> -fullHeight },
                            ) + fadeOut()
                            ).using(
                            SizeTransform(clip = true),
                        )
                },
            ) { isIconVisible ->
                if (isIconVisible) {
                    Icon(
                        painter = painterResource(R.drawable.ic_challenge_calendar),
                        contentDescription = null,
                        modifier =
                            Modifier
                                .align(Alignment.Center)
                                .padding(top = 2.dp)
                                .size(56.dp),
                        tint = Color.Unspecified,
                    )
                } else {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (challengeIsActive) {
                            CircularProgressIndicator(
                                progress = {
                                    challengeDuration.toFloat() / challengeTarget.toFloat()
                                },
                                trackColor = colorResource(R.color.NeurtalsAlphaL30),
                                color = colorResource(R.color.BlueJoinProGradient1),
                                strokeWidth = 3.dp,
                                strokeCap = StrokeCap.Round,
                                gapSize = 0.dp,
                                modifier =
                                    Modifier
                                        .padding(4.dp)
                                        .fillMaxSize(),
                            )
                            Text(
                                text = "$challengeDuration/$challengeTarget",
                                style =
                                    TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(700),
                                        color = colorResource(R.color.BlueJoinProGradient1),
                                        textAlign = TextAlign.Center,
                                    ),
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.hydration_challenge_title),
                                style =
                                    TextStyle(
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(700),
                                        color = colorResource(R.color.HomeHydrationGoalContainer),
                                        textAlign = TextAlign.Center,
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GetMoreInsightsTooltip(onClose: () -> Unit) {
    Box(
        modifier =
            Modifier
                .padding(top = 62.dp, start = 10.dp),
    ) {
        Box(
            Modifier.padding(4.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(top = 12.dp)
                        .shadow(
                            elevation = 24.dp,
                            ambientColor = colorResource(R.color.black),
                            spotColor = colorResource(R.color.black),
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorResource(R.color.PrimaryColorPrimary))
                        .padding(start = 13.dp, top = 13.dp, bottom = 13.dp, end = 9.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.home_tooltip_get_more_insights),
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(700),
                                color = colorResource(R.color.white),
                            ),
                    )
                    Spacer(Modifier.width(50.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_close_rounded_bold),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier =
                            Modifier
                                .size(24.dp)
                                .clickable {
                                    onClose()
                                }
                                .padding(1.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.home_tooltip_body),
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(400),
                            color = colorResource(R.color.white),
                        ),
                )
            }
            Box(
                modifier =
                    Modifier
                        .padding(top = 6.dp, start = 26.dp)
                        .size(14.dp)
                        .rotate(45f)
                        .clip(
                            RoundedCornerShape(2.dp),
                        )
                        .background(colorResource(R.color.PrimaryColorPrimary)),
            )
        }
    }
}

@Composable
internal fun FrameContentWithoutData(
    imageId: Int,
    text: String,
) {
    Spacer(modifier = Modifier.size(24.dp))
    Spacer(modifier = Modifier.size(40.dp))
    Image(
        painter = painterResource(imageId),
        contentDescription = null,
        modifier = Modifier.size(60.dp),
    )
    Spacer(modifier = Modifier.size(14.dp))
    Text(
        text = text,
        style =
            TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,
            ),
    )
    Spacer(modifier = Modifier.size(64.dp))
}

@Composable
fun StatisticsFrameRounded(
    headerText: String,
    content:
    @Composable()
    (ColumnScope.() -> Unit),
    headerButton:
    @Composable()
    (RowScope.() -> Unit)? = null,
) {
    Column(
        modifier =
            Modifier
                .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(size = 17.dp),
                    spotColor = Color.Black.copy(alpha = 0.3f),
                )
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colorResource(R.color.ThemeRelatedWhiteOnWhite)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier =
                Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = headerText,
                style =
                    TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
            )
            headerButton?.let { it() }
        }
        content()
    }
}

@SuppressLint("DefaultLocale")
private fun extractDayAndMonth(date: LocalDateTime?): String =
    date?.let {
        String.format("%02d.%02d", it.dayOfMonth, it.monthValue)
    } ?: ""

fun formatToShortNumber(
    value: Int,
    decimalNums: Int,
): Float =
    try {
        val locale = Locale.getDefault()
        val symbols = DecimalFormatSymbols(locale)
        val decimalFormat = DecimalFormat("#.${"#".repeat(decimalNums)}", symbols)

        val formattedString = decimalFormat.format(value / 1000f)
        formattedString.replace(symbols.decimalSeparator, '.').toFloat()
    } catch (e: Exception) {
        e.printStackTrace()
        Log.e("DAILY_GOAL_00000", e.message.toString())
        0f
    }

fun preloadTipImages(context: Context, imageUrls: List<String>) {
    val imageLoader = ImageLoader(context)
    imageUrls.forEach { url ->
        val request = ImageRequest.Builder(context)
            .data(url)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .build()
        imageLoader.enqueue(request)
    }
}
