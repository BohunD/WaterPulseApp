package com.waterpulse.app.presentation.homeScreen

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.waterpulse.app.R
import com.waterpulse.app.auth.FacebookAuthHelper
import com.waterpulse.app.auth.GoogleAuthHelper
import com.waterpulse.app.domain.models.Challenge
import com.waterpulse.app.domain.models.LoginSource
import com.waterpulse.app.domain.models.SharePlace
import com.waterpulse.app.domain.models.TipInfo
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.common.ConfirmDeleteModalBottomSheet
import com.waterpulse.app.presentation.common.LoadingAnimation
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenViewModel
import com.waterpulse.app.presentation.homeScreen.views.AfterThreeIntakesDialog
import com.waterpulse.app.presentation.homeScreen.views.AfterTwoIntakesDialog
import com.waterpulse.app.presentation.homeScreen.views.CalculateTotalDrankBottomSheet
import com.waterpulse.app.presentation.homeScreen.views.ChallengeFinishedDialog
import com.waterpulse.app.presentation.homeScreen.views.DailyGoalAchievedDialog
import com.waterpulse.app.presentation.homeScreen.views.DailyGoalAchievedDialogView
import com.waterpulse.app.presentation.homeScreen.views.HistorySectionWithContent
import com.waterpulse.app.presentation.homeScreen.views.HydrationChallengeDialog
import com.waterpulse.app.presentation.homeScreen.views.IntakeCarousel
import com.waterpulse.app.presentation.homeScreen.views.NotLoggedInNotification
import com.waterpulse.app.presentation.homeScreen.views.NotificationsOffDialog
import com.waterpulse.app.presentation.homeScreen.views.ShowRandomProDialog
import com.waterpulse.app.presentation.homeScreen.views.StatisticsChart
import com.waterpulse.app.presentation.homeScreen.views.TipsCollectionsSection
import com.waterpulse.app.presentation.homeScreen.views.TodayIntakeSection
import com.waterpulse.app.presentation.homeScreen.views.TotalDrankSection
import com.waterpulse.app.presentation.homeScreen.views.TotalDrankView
import com.waterpulse.app.presentation.homeScreen.views.UnlockTipDialog
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.profileScreen.views.LoginBottomSheet
import com.waterpulse.app.presentation.profileScreen.views.RateUsDialog
import com.waterpulse.app.presentation.util.ShareView
import com.waterpulse.app.presentation.util.UnitConverter
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.presentation.util.rememberHapticFeedbackHelper
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale


@Composable
fun HomeScreen(
    mainViewModel: MainActivityViewModel,
    onHistoryReminders: () -> Unit,
    onReminderScreen: (Boolean) -> Unit,
    onGetPro: () -> Unit,
    onTips: (TipInfo) -> Unit,
    onHydrationTrack: () -> Unit,
    onSetupDailyGoal: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val viewModel: HomeScreenViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    val context = LocalContext.current
    val isRewardedAdLoaded by mainViewModel.isRewardedAdLoaded.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val activity = context as? ComponentActivity
    LaunchedEffect(isRewardedAdLoaded) {
        if (!isRewardedAdLoaded && state.isProUser == false) {
            mainViewModel.loadRewardedAd()
        }
    }
    effect.collectInLaunchedEffect {
        when (it) {
            is HomeScreenContract.Effect.ShowToast -> {
                Toast.makeText(context, it.text, Toast.LENGTH_LONG).show()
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
        val observer = LifecycleEventObserver { _, event ->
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

    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    var selectedPeriod by remember { mutableStateOf("") }
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidthPx =  with(density) { configuration.screenWidthDp.dp.toPx().toInt() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBg2))
            .gradientBackground(colors = listOf(
                Color(0xFF5FEEF2).copy(alpha = 0.7f),
                Color(0xFF5FEEF2).copy(alpha = 0.7f),
                colorResource(R.color.transparent),
                colorResource(R.color.transparent),
                colorResource(R.color.transparent),
                colorResource(R.color.transparent),
                colorResource(R.color.transparent),
                ),
                angle = 270f)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .height(400.dp)
                .fillMaxWidth()
                .align(Alignment.TopEnd)
                .offset(x = 150.dp, y = (-20).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF058CFA).copy(alpha = 0.5f),
                            Color(0xFF058CFA).copy(alpha = 0.5f),
                            Color(0xFF058CFA).copy(alpha = 0.3f),
                            Color.Transparent
                        ),
                        radius = 500f
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Transparent
                ),


            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(statusBarHeight))


            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .padding(horizontal = 17.dp)
                    .fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.welcome),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_light)),
                            fontWeight = FontWeight(400),
                            color = colorResource(R.color.ThemeRelatedContent),
                        )
                    )
                    Text(
                        text = state.username,
                        style = TextStyle(
                            fontSize = 32.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(800),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        )
                    )
                }
                Spacer(Modifier.weight(1f))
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
                        .size(44.dp)
                )

            }
            Spacer(Modifier.height(18.dp))
            TodayIntakeSection(
                state.currentIntake,
                state.goalIntake,
                state.animationPercentage,
                state.waterMeasureName
            ) {
                onSetupDailyGoal()
            }
            Spacer(modifier = Modifier.height(27.dp))

            Text(
                text = stringResource(R.string.add_water_intake),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.StaticSecondary)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
            IntakeCarousel(state.waterMeasureName, state.defaultIntakeVolume) {
                event(Event.LockDefaultWaterIntake(it))
            }
            Spacer(modifier = Modifier.size(20.dp))

            ButtonsRow(
                showBackBtn = !state.backButtonLocked,
                isDefaultVolumeSelected = true,
                challengeIsActive = state.challengeIsActive,
                challengeDuration = state.daysOfChallenge,
                challengeTarget = state.challengeTargetDays,
                onBackBtnClicked = { event(Event.ClickBack) },
                onPlusBtnClicked = { event(Event.AddWaterIntake) },
                onChallengeButtonClicked = {
                    if (state.challengeIsActive)
                        onHydrationTrack()
                    else
                        event(Event.ChangeChallengeDialogVisibility(true))
                }
            )
            if (state.showNotLoggedInNotification) {
                NotLoggedInNotification(onClose = {
                    event(Event.HideNotLoggedInNotification)
                }, onLogin = {
                    event(Event.ChangeLoginDialogVisibility(true))
                })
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
            Spacer(Modifier.height(20.dp))
            StatisticsFrameRounded(headerText = stringResource(R.string.history_reminders),
                content = {
                    if (state.todayIntakesList.isEmpty() && !state.showNextReminder) {
                        FrameContentWithoutData(
                            R.drawable.no_history_of_water_intake,
                            stringResource(R.string.you_have_no_history_of_water_intake_today)
                        )
                    } else {
                        HistorySectionWithContent(state,
                            onDotsClicked = {
                                event(Event.ShowRecordOptions(it))
                            },
                            onReminderDotsClicked = { event(Event.ShowRemoveReminderBottomSheet(true)) },
                            onTurnOnNotificationsClicked = {
                                onReminderScreen(true)
                            })
                    }
                },
                headerButton = {
                    if (state.todayIntakesList.isEmpty() && !state.showNextReminder) {
                    } else {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(colorResource(R.color.HomeHydrationGoalContainer))
                                .clickable {
                                    onHistoryReminders()
                                }
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.all),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(700),
                                    color = Color.White,
                                )
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_next_gray),
                                modifier = Modifier.size(16.dp),
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                })

            Spacer(modifier = Modifier.size(8.dp))

            if (!state.dbHasRecords) {
                StatisticsFrameRounded(headerText = stringResource(R.string.statistics), content = {
                    FrameContentWithoutData(
                        R.drawable.no_statistics_of_water_intake,
                        stringResource(R.string.you_have_no_statistics_of_water_intake_yet)
                    )
                })
            } else {
                val headerText = if (!state.nextWeekBtnEnabled) {
                    stringResource(R.string.this_week)
                } else extractDayAndMonth(state.startAndEndOfWeek?.first) +
                        "-" + extractDayAndMonth(state.startAndEndOfWeek?.second)
                Box(modifier = Modifier.fillMaxWidth()) {
                    StatisticsChart(
                        mainViewModel = mainViewModel,
                        waterMeasureName = state.waterMeasureName,
                        isRewardedAdLoaded = isRewardedAdLoaded,
                        isProUser = state.isProUser,
                        headerText = headerText,
                        averageVolume = if (state.waterMeasureName == WaterMeasure.LITERS.name) formatToShortNumber(
                            state.averageWeekVolume,
                            2
                        ) else formatToShortNumber(
                            UnitConverter.litersToOunces(state.averageWeekVolume.toFloat()).toInt(),
                            2
                        ),
                        statistics = state.weekStatisticsList.map {
                            Pair(
                                it.first,
                                if (state.waterMeasureName == WaterMeasure.LITERS.name) {
                                    formatToShortNumber(it.second, 1)
                                } else {
                                    it.second.toFloat()
                                }
                            )
                        },
                        dailyGoal = state.goalIntake,
                        nextButtonEnabled = state.nextWeekBtnEnabled,
                        showDataStoredDeeply = state.showDataStoredDeeply,
                        showAd = state.showWeekStatisticsAd,
                        onBackBtnClicked = {
                            if (state.availableWeeks.contains(headerText) && state.availableWeeks.indexOf(
                                    headerText
                                ) != state.availableWeeks.size - 1
                            ) {
                                event(Event.ShowPreviousWeekStatistics)
                                event(Event.ChangeDataStoredDeeplyVisibility(false))
                            } else {
                                event(Event.ChangeDataStoredDeeplyVisibility(!state.showDataStoredDeeply))
                            }
                            event(Event.ChangeGetMoreInsightsVisibility(false))
                        },

                        onNextBtnClicked = {
                            if (!state.showDataStoredDeeply)
                                event(Event.ShowNextWeekStatistics)
                            event(Event.ChangeDataStoredDeeplyVisibility(false))
                        },
                        onContinueFromDataStoredDeeply = {
                            event(Event.ShowPreviousWeekStatistics)
                            event(Event.ChangeDataStoredDeeplyVisibility(false))
                        },
                        addAvailableWeek = { event(Event.AddAvailableWeek(it)) }
                    )
                    if (state.showGetMoreInsights)
                        GetMoreInsightsTooltip() {
                            event(Event.ChangeGetMoreInsightsVisibility(false))
                        }
                }
            }
            var heightTotalDrank by remember { mutableStateOf<Int?>(null) }
            var widthTotalDrank by remember { mutableStateOf<Int?>(null) }

            StatisticsFrameRounded(headerText = stringResource(R.string.total_drank), content = {
                if (state.dbHasRecords) {
                    TotalDrankSection(
                        state.totalDrank,
                        state.selectedPeriod,
                        state.waterMeasureName,
                        onSelectPeriod = {
                            if (!state.availableDrankPeriods.contains(it) && state.isProUser == false) {
                                if (it == context.getString(R.string.yearly) || it == context.getString(
                                        R.string.all
                                    )
                                ) {
                                    event(Event.ChangeTotalDrankBottomSheetVisibility(true))
                                    selectedPeriod = it
                                }
                            } else {
                                event(Event.GetTotalDrank(it))
                            }
                        },
                        onShareWithFriends = {
                            val shareView = ShareView(context, null, 0)
                            shareView.setContent {
                                TotalDrankView(
                                    state.totalDrank,
                                    state.selectedPeriod,
                                    state.totalDrankPeriodInterval,
                                    state.waterMeasureName
                                ) { width, height ->
                                    heightTotalDrank = height
                                    widthTotalDrank = width
                                }
                            }

                            val rootView =
                                (context as? Activity)?.findViewById<ViewGroup>(android.R.id.content)
                            rootView?.addView(shareView)

                            shareView.post {
                                if (heightTotalDrank != null && widthTotalDrank != null) {
                                    shareView.setDimensions(heightTotalDrank!!, widthTotalDrank!!)

                                    shareView.post {
                                        shareView.run { captureAndShare(context.getString(R.string.sharing_text)) }
                                        rootView?.removeView(shareView)
                                    }
                                }
                            }
                            event(Event.LogShareAnalytics(SharePlace.TOTAL_DRANK))
                        }
                    )
                } else {
                    FrameContentWithoutData(
                        R.drawable.no_statistics_of_total_drank,
                        stringResource(R.string.you_have_no_statistics_of_water_intake_yet)
                    )
                }
            })

            val bottomBarHeight = with(LocalDensity.current) {
                WindowInsetsCompat.toWindowInsetsCompat(
                    androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                ).systemWindowInsetBottom.toDp()
            }

            Spacer(modifier = Modifier.height(bottomBarHeight + 151.dp))

        }
    }
    /*BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = if (bottomSheetHeight.value > 0f) bottomSheetHeight else peekHeight,
        sheetContent = {
            BottomSheetContent(
                mainViewModel = mainViewModel,
                state = state,
                event = event,
                isRewardedAdLoaded = isRewardedAdLoaded,
                onSelectPeriod = {
                    selectedPeriod = it
                },
                onHistoryReminders = onHistoryReminders,
                onReminderScreen = {
                    onReminderScreen(false)
                },
                onTipsCollectionClicked = {
                    if (it.isLocked) {
                        event(Event.SelectTip(it))
                        event(Event.ChangeUnlockTipDialogVisibility(true))
                    } else {
                        onTips(it)
                    }
                }
            )
        },
        sheetContainerColor = colorResource(R.color.MainBG),
        sheetDragHandle = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .padding(top = 11.dp)
                        .height(7.dp)
                        .width(70.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(
                            colorResource(R.color.ThemeRelatedTertiary)
                        )
                )
            }
        },
    ) {
    }*/


    ManageDialogs(
        state,
        event,
        context,
        widthDailyGoal,
        heightDailyGoal,
        onGetPro,
        activity,
        coroutineScope,
        mainViewModel,
        selectedPeriod,
        onTips,
        onReminderScreen
    )

}

@Composable
private fun ManageDialogs(
    state: HomeScreenContract.State,
    event: (Event) -> Unit,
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
    if (state.showHalfGoalAchieved == true) {
        DailyGoalAchievedDialog(
            isFull = false,
            onDismiss = { event(Event.SetHalfGoalAchievedVisibility(false)) }) {
            val shareView = ShareView(context, null, 0)
            shareView.setContent {
                DailyGoalAchievedDialogView(
                    isFull = false,
                    currentVolume = state.currentIntake.replace(" ", ""),
                    goalVolume = state.goalIntake.replace(" ", "")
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
    }
    if (state.showFullGoalAchieved == true) {

        DailyGoalAchievedDialog(
            isFull = true,
            onDismiss = { event(Event.SetFullGoalAchievedVisibility(false)) }) {
            val shareView = ShareView(context, null, 0)
            shareView.setContent {
                DailyGoalAchievedDialogView(
                    isFull = true,
                    currentVolume = state.currentIntake.replace(" ", ""),
                    goalVolume = state.goalIntake.replace(" ", "")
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
    }
    if (state.showSalesDialog && state.isProUser == false) {
        ShowRandomProDialog(
            buttonText = state.getProDialogButtonText,
            onDismiss = { event(Event.ChangeSalesDialogVisibility(false)) },
            onGetPro = {
                onGetPro()
                event(Event.ChangeSalesDialogVisibility(false))
            }
        )
    }
    if (state.showRemoveRecordBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.record_options),
            buttonText = stringResource(R.string.remove),
            onRemove = { event(Event.DeleteRecord) },
            onDismiss = { event(Event.HideRecordOptions) })
    }
    if (state.showRemoveReminderBottomSheet) {
        ConfirmDeleteModalBottomSheet(
            header = stringResource(R.string.reminder_options),
            buttonText = stringResource(R.string.remove),
            onRemove = { event(Event.CancelNextReminder) },
            onDismiss = { event(Event.ShowRemoveReminderBottomSheet(false)) })
    }
    if (state.showLoginDialog) {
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
            },
            onContinueWithFacebook = {
                event(Event.SetLoginSource(LoginSource.FACEBOOK))
                if (activity != null) {
                    FacebookAuthHelper().signIn(activity) { credential, throwable ->
                        if (credential != null) {
                            event.invoke(Event.SignIn(credential))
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

    if (state.showChallengeFinishedDialog) {
        ChallengeFinishedDialog(
            challengeDuration = state.finishedChallengeDuration,
            challengeReward = state.finishedChallengeReward,
            onDismiss = { event(Event.ChangeChallengeFinishedDialogVisibility(false)) }) {
            event(Event.ChangeChallengeFinishedDialogVisibility(false))
        }
    }

    if (state.showCalculateTotalDrankBottomSheet) {
        CalculateTotalDrankBottomSheet(
            onDismiss = {
                event(Event.ChangeTotalDrankBottomSheetVisibility(false))
            },
            onSeeSuccess = {
                if (state.showTotalDrankAd) {
                    coroutineScope.launch {
                        activity?.let {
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
            }
        )
    }
    if (state.showAfterTwoIntakesDialog) {
        AfterTwoIntakesDialog(onGotIt = { doNotShow ->
            if (doNotShow) {
                event(Event.SetDoNotShowAfterTwoIntakesDialog)
            }
            event(Event.ChangeAfterTwoIntakesDialogVisibility(false))
        }, onDismiss = {
            event(Event.ChangeAfterTwoIntakesDialogVisibility(false))
        })
    }
    if (state.showAfterThreeIntakesDialog ) {
        AfterThreeIntakesDialog(
            onWatchAd = {
                coroutineScope.launch {
                    activity?.let {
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
            onDismiss = { event(Event.ChangeAfterThreeIntakesDialogVisibility(false)) })
    }

    if (state.showUnlockTipsDialog) {
        state.selectedTip?.let { tip ->
            UnlockTipDialog(
                tip,
                onWatchAd = {
                    if(state.showUnlockTipDialogAd) {
                        mainViewModel.showRewardedAd(activity as Activity) {
                            val unlockedTip = tip.copy(isLocked = false)
                            event(Event.UpdateTip(unlockedTip))
                            event(Event.LogUnlockTipAnalytics(tip.id))
                            onTips(unlockedTip)
                        }
                    }else{
                        val unlockedTip = tip.copy(isLocked = false)
                        event(Event.UpdateTip(unlockedTip))
                        event(Event.LogUnlockTipAnalytics(tip.id))
                        onTips(unlockedTip)
                    }
                },
                onDismiss = { event(Event.ChangeUnlockTipDialogVisibility(false)) })
        }
    }
    if (state.showChallengeDialog && !state.challengeIsActive) {
        HydrationChallengeDialog(
            selectedChallengeDuration = state.selectedChallenge?.durationDays ?: 3,
            onStart = { event(Event.StartChallenge) },
            onDismiss = { event(Event.ChangeChallengeDialogVisibility(false)) },
            onSelectChallenge = { challengeDuration ->
                val rewardDays = when (challengeDuration) {
                    3 -> 3
                    7 -> 14
                    30 -> 90
                    else -> 0
                }
                val dateTimeFormatter: DateTimeFormatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val challenge = Challenge(
                    startDateTime = LocalDateTime.now().format(dateTimeFormatter),
                    durationDays = challengeDuration,
                    rewardProDays = rewardDays,
                    finishDateTime = LocalDateTime.now().plusDays(challengeDuration.toLong())
                        .format(dateTimeFormatter)
                )
                event(Event.SelectChallenge(challenge))
            }
        )
    }
    if (state.showRateUsDialog) {
        RateUsDialog(selectedRate = state.selectedRating,
            onSelectRating = { event(Event.SelectRating(it)) },
            onRate = { event(Event.ChangeRateUsDialogVisibility(false, true)) },
            onDismiss = { event(Event.ChangeRateUsDialogVisibility(false, false)) })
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
            NotificationsOffDialog({
                mainViewModel.setShowNotificationsAreOffDialog(false)
                onReminderScreen(true)
            }
            ) {
                mainViewModel.setShowNotificationsAreOffDialog(false)
            }
        }
    }
}


@Composable
fun ButtonsRow(
    showBackBtn: Boolean,
    isDefaultVolumeSelected: Boolean,
    challengeIsActive: Boolean,
    challengeDuration: Int,
    challengeTarget: Int,
    onBackBtnClicked: () -> Unit,
    onPlusBtnClicked: () -> Unit,
    onChallengeButtonClicked: () -> Unit,
) {
    val hapticHelper = rememberHapticFeedbackHelper()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (showBackBtn) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.HomeHydrationGoalContainer))
                    .clickable {
                        hapticHelper.low()
                        onBackBtnClicked()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.size(64.dp))
        }
        Spacer(modifier = Modifier.width(1.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.HomeHydrationGoalContainer))
                .clickable {
                    hapticHelper.medium()
                    onPlusBtnClicked()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = null,
                modifier = Modifier
                    .padding(1.dp)
                    .size(32.dp),
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.width(1.dp))

        ChallengeButton(challengeIsActive, challengeDuration, challengeTarget) {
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
    onClick: () -> Unit,
) {
    var showIcon by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            showIcon = !showIcon
        }
    }
    Box(
        modifier = Modifier
            .size(80.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFCE0A),
                        Color(0xFFFFCE0A),
                        Color.Transparent
                    )
                )
            )
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.5.dp)
                .size(62.dp)
                .clip(CircleShape)
                .gradientBackground(
                    colors = listOf(
                        colorResource(R.color.ChallengeYellowGradientStart),
                        colorResource(R.color.ChallengeYellowGradientEnd),
                    ),
                    angle = 315f
                )
                .clickable {
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                modifier = Modifier.size(62.dp),
                targetState = showIcon,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = tween(700),
                        initialOffsetY = { fullHeight: Int -> fullHeight }
                    ) + fadeIn() with slideOutVertically(
                        animationSpec = tween(700),
                        targetOffsetY = { fullHeight: Int -> -fullHeight }
                    ) + fadeOut()).using(
                        SizeTransform(clip = true)
                    )
                }
            ) { isIconVisible ->
                if (isIconVisible) {
                    Icon(
                        painter = painterResource(R.drawable.ic_challenge_calendar),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 2.dp)
                            .size(56.dp),
                        tint = Color.Unspecified,
                    )
                } else {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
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
                                modifier = Modifier
                                    .padding(4.dp)
                                    .fillMaxSize()
                            )
                            Text(
                                text = "$challengeDuration/$challengeTarget",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(700),
                                    color = colorResource(R.color.BlueJoinProGradient1),
                                    textAlign = TextAlign.Center
                                ),
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.hydration_challenge),
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(700),
                                    color = colorResource(R.color.HomeHydrationGoalContainer),
                                    textAlign = TextAlign.Center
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
        modifier = Modifier
            .padding(top = 62.dp, start = 10.dp)
    ) {
        Box(
            Modifier.padding(4.dp)
        ) {

            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .shadow(
                        elevation = 24.dp,
                        ambientColor = colorResource(R.color.black),
                        spotColor = colorResource(R.color.black)
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorResource(R.color.PrimaryColorPrimary))
                    .padding(start = 13.dp, top = 13.dp, bottom = 13.dp, end = 9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.get_more_insights),
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.white),
                        )
                    )
                    Spacer(Modifier.width(50.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_close_rounded_bold),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                onClose()
                            }
                            .padding(1.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.review_your_water_consumption_for_previous_period),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.white),
                    )
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 6.dp, start = 26.dp)
                    .size(14.dp)
                    .rotate(45f)
                    .clip(
                        RoundedCornerShape(2.dp)
                    )
                    .background(colorResource(R.color.PrimaryColorPrimary))
            )

        }
    }
}


@Composable
private fun FrameContentWithoutData(imageId: Int, text: String) {
    Spacer(modifier = Modifier.size(24.dp))
    Spacer(modifier = Modifier.size(40.dp))
    Image(
        painter = painterResource(imageId),
        contentDescription = null,
        modifier = Modifier.size(60.dp)
    )
    Spacer(modifier = Modifier.size(14.dp))
    Text(
        text = text,
        style = TextStyle(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily(Font(R.font.nunito_light)),
            fontWeight = FontWeight(500),
            color = colorResource(R.color.ThemeRelatedSecondary),
            textAlign = TextAlign.Center,
        )
    )
    Spacer(modifier = Modifier.size(64.dp))
}

@Composable
fun StatisticsFrameRounded(
    headerText: String,
    content: @Composable() (ColumnScope.() -> Unit),
    headerButton: @Composable() (RowScope.() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(size = 17.dp),
                spotColor = Color.Black,
            )
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.ThemeRelatedWhiteOnWhite)),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Row(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = headerText,
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            headerButton?.let { it() }
        }
        content()

    }

}

@SuppressLint("DefaultLocale")
private fun extractDayAndMonth(date: LocalDateTime?): String {
    return date?.let {
        String.format("%02d.%02d", it.dayOfMonth, it.monthValue)
    } ?: ""
}

fun formatToShortNumber(value: Int, decimalNums: Int): Float {
    return try {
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
}


