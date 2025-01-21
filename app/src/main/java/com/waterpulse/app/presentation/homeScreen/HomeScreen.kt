package com.waterpulse.app.presentation.homeScreen

import android.annotation.SuppressLint
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalConfiguration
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.nativead.AdChoicesView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.waterpulse.app.R
import com.waterpulse.app.presentation.ads.AdMobNativeAdHelper
import com.waterpulse.app.presentation.common.ConfirmDeleteModalBottomSheet
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.waterpulse.app.presentation.homeScreen.viewmodel.HomeScreenViewModel
import com.waterpulse.app.presentation.homeScreen.views.DailyGoalAchievedDialog
import com.waterpulse.app.presentation.homeScreen.views.HistorySectionWithContent
import com.waterpulse.app.presentation.homeScreen.views.IntakeCarousel
import com.waterpulse.app.presentation.homeScreen.views.StatisticsChart
import com.waterpulse.app.presentation.homeScreen.views.TodayIntakeCircle
import com.waterpulse.app.presentation.homeScreen.views.TotalDrankSection
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val viewModel: HomeScreenViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    val context = LocalContext.current
    val adHelper = AdMobNativeAdHelper(context)
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(Unit) {
        adHelper.loadAd("ca-app-pub-3940256099942544/2247696110") { ad ->
            nativeAd = ad
        }
    }
    effect.collectInLaunchedEffect {
        when (it) {
            is HomeScreenContract.Effect.ShowToast -> {
                Toast.makeText(context, it.text, Toast.LENGTH_LONG).show()
            }
        }
    }
    val gradientBgColors =
        listOf(colorResource(R.color.GradientFullBlue1), colorResource(R.color.GradientFullBlue2))

    LaunchedEffect(Unit) {
        event(Event.GetInfoFromDB)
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
    if (state.showHalfGoalAchieved == true) {
        DailyGoalAchievedDialog(
            isFull = false,
            onDismiss = { event(Event.SetHalfGoalAchievedVisibility(false)) }) { }
    }

    if (state.showFullGoalAchieved == true) {

        DailyGoalAchievedDialog(
            isFull = true,
            onDismiss = { event(Event.SetFullGoalAchievedVisibility(false)) }) { }
    }

    val screenHeight = LocalConfiguration.current.screenHeightDp
    val peekHeight = (screenHeight * 0.35).dp
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    var bottomSheetHeight by remember { mutableStateOf(0.dp) }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .gradientBackground(gradientBgColors, angle = 270f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val inflater = android.view.LayoutInflater.from(context)
        val adView = inflater.inflate(R.layout.native_ad_layout, null) as NativeAdView

        Spacer(Modifier.height(statusBarHeight))

        nativeAd?.let { ad ->
            AndroidView(factory = { context ->
                adView.headlineView = adView.findViewById(R.id.ad_headline)
                (adView.headlineView as TextView).text = ad.headline

                adView.mediaView = adView.findViewById(R.id.ad_media)
                adView.mediaView?.setMediaContent(ad.mediaContent)

                adView.iconView = adView.findViewById(R.id.ad_icon)
                ad.icon?.let { icon ->
                    (adView.iconView as ImageView).setImageDrawable(icon.drawable)
                    adView.iconView?.visibility = View.VISIBLE
                } ?: run {
                    adView.iconView?.visibility = View.GONE
                }

                adView.bodyView = adView.findViewById(R.id.ad_body)
                ad.body?.let {
                    (adView.bodyView as TextView).text = it
                    adView.bodyView?.visibility = View.VISIBLE
                } ?: run {
                    adView.bodyView?.visibility = View.GONE
                }


                adView.findViewById<RatingBar>(R.id.ad_stars)?.let { ratingBar ->
                    if (ad.starRating != null) {
                        ratingBar.rating = ad.starRating!!.toFloat()
                        ratingBar.visibility = View.VISIBLE
                    } else {
                        ratingBar.visibility = View.GONE
                    }
                }

                adView.callToActionView = adView.findViewById(R.id.btn_install)
                adView.callToActionView?.let { button ->
                    (button as Button).text = ad.callToAction
                    button.visibility = View.VISIBLE
                }

                val adChoicesView = AdChoicesView(context)
                adView.setAdChoicesView(adChoicesView)

                adView.setNativeAd(ad)
                adView
            }, Modifier.fillMaxWidth(0.9f))
        }

        Spacer(Modifier.height(25.dp))
        TodayIntakeCircle(state.currentIntake, state.goalIntake, state.animationPercentage)
        Spacer(modifier = Modifier.height(20.dp))
        var selectedIntake by remember { mutableIntStateOf(0) }
        IntakeCarousel(state.defaultIntakeVolume) {
            selectedIntake = it
        }
        Spacer(modifier = Modifier.size(20.dp))
        val localDensity = LocalDensity.current

        ButtonsRow(
            showBackBtn = !state.backButtonLocked,
            isDefaultVolumeSelected = state.defaultIntakeVolume == selectedIntake,
            onBackBtnClicked = { event(Event.ClickBack) },
            onPlusBtnClicked = { event(Event.AddWaterIntake(selectedIntake)) },
            onLockButtonClicked = { event(Event.LockDefaultWaterIntake(selectedIntake)) })
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .onPlaced {
                    bottomSheetHeight = with(localDensity) {
                        (it.size.height)
                            .toDp()
                            .minus(40.dp)
                    }
                },
        )
    }
    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = if (bottomSheetHeight.value > 0f) bottomSheetHeight else peekHeight,
        sheetContent = {
            BottomSheetContent(
                state = state,
                event = event,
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
}


@Composable
fun ButtonsRow(
    showBackBtn: Boolean,
    isDefaultVolumeSelected: Boolean,
    onBackBtnClicked: () -> Unit,
    onPlusBtnClicked: () -> Unit,
    onLockButtonClicked: () -> Unit,
) {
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
                    .background(colorResource(R.color.IconLightBlue))
                    .clickable { onBackBtnClicked() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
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
                .background(Color.White)
                .clickable { onPlusBtnClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = null,
                modifier = Modifier
                    .padding(1.dp)
                    .size(32.dp),
                tint = Color.Unspecified
            )
        }
        Spacer(modifier = Modifier.width(1.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    if (isDefaultVolumeSelected) colorResource(R.color.black)
                    else colorResource(R.color.IconLightBlue)
                )
                .clickable { onLockButtonClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(if (isDefaultVolumeSelected) R.drawable.ic_lock_closed else R.drawable.ic_lock_opened),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}


@SuppressLint("NewApi")
@Composable
private fun BottomSheetContent(
    state: HomeScreenContract.State,
    event: (Event) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.93f)
            .verticalScroll(rememberScrollState()),
    ) {
        StatisticsFrameRounded(stringResource(R.string.history_reminders)) {
            if (state.todayIntakesList.isEmpty() && !state.showNextReminder) {
                FrameContentWithoutData(
                    R.drawable.no_history_of_water_intake,
                    stringResource(R.string.you_have_no_history_of_water_intake_today)
                )
            } else {
                HistorySectionWithContent(state, onDotsClicked = {
                    event(Event.ShowRecordOptions(it))
                }, onReminderDotsClicked = { event(Event.ShowRemoveReminderBottomSheet(true)) })
            }
        }

        Spacer(modifier = Modifier.size(8.dp))

        if (!state.dbHasRecords) {
            StatisticsFrameRounded(headerText = stringResource(R.string.statistics)) {
                FrameContentWithoutData(
                    R.drawable.no_statistics_of_water_intake,
                    stringResource(R.string.you_have_no_statistics_of_water_intake_yet)
                )
            }
        } else {
            val headerText = if (!state.nextWeekBtnEnabled) {
                stringResource(R.string.this_week)
            } else extractDayAndMonth(state.startAndEndOfWeek?.first) +
            "-" + extractDayAndMonth(state.startAndEndOfWeek?.second)
            StatisticsChart(
                headerText = headerText,
                averageVolume = formatToShortNumber(state.averageWeekVolume, 2),
                statistics = state.weekStatisticsList.map {
                    Pair(
                        it.first,
                        formatToShortNumber(it.second, 1)
                    )
                },
                dailyGoal = state.goalIntake,
                nextButtonEnabled = state.nextWeekBtnEnabled,
                showDataStoredDeeply = state.showDataStoredDeeply,
                rewardedAdLoaded = state.adLoaded,
                onBackBtnClicked = {
                    if(state.availableWeeks.contains(headerText) && state.availableWeeks.indexOf(headerText) != state.availableWeeks.size-1){
                        event(Event.ShowPreviousWeekStatistics)
                        event(Event.ChangeDataStoredDeeplyVisibility(false))
                    }else {
                        event(Event.ChangeDataStoredDeeplyVisibility(!state.showDataStoredDeeply))
                    }
                },

                onNextBtnClicked = {
                    event(Event.ShowNextWeekStatistics)
                    event(Event.ChangeDataStoredDeeplyVisibility(false))
                },
                onContinueFromDataStoredDeeply = {
                    event(Event.ShowPreviousWeekStatistics)
                    event(Event.ChangeDataStoredDeeplyVisibility(false))
                },
                onRewardedAdLoaded = { event(Event.SetAdLoaded(it)) },
                addAvailableWeek = {event(Event.AddAvailableWeek(it))}
            )
        }

        Spacer(modifier = Modifier.size(8.dp))
        StatisticsFrameRounded(headerText = stringResource(R.string.total_drank)) {
            if (state.dbHasRecords) {
                TotalDrankSection(state.totalDrank, state.selectedPeriod,
                    onSelectPeriod = {
                        event(Event.GetTotalDrank(it))
                    },
                    onShareWithFriends = {}
                )
            } else {
                FrameContentWithoutData(
                    R.drawable.no_statistics_of_total_drank,
                    stringResource(R.string.you_have_no_statistics_of_water_intake_yet)
                )
            }

        }
        Spacer(modifier = Modifier.height(86.dp))

    }
}


@Composable
private fun FrameContentWithoutData(imageId: Int, text: String) {
    Spacer(modifier = Modifier.size(29.dp))
    Image(
        painter = painterResource(imageId),
        contentDescription = null,
        modifier = Modifier.size(134.dp)
    )
    Spacer(modifier = Modifier.size(8.dp))
    Text(
        text = text,
        style = TextStyle(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(400),
            color = colorResource(R.color.ThemeRelatedContent),
            textAlign = TextAlign.Center,
        )
    )
    Spacer(modifier = Modifier.size(29.dp))
}

@Composable
fun StatisticsFrameRounded(headerText: String, content: @Composable() (ColumnScope.() -> Unit)) {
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
            .background(colorResource(R.color.ThemeRelatedWhiteOnWhite))
            .border(
                1.5.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = RoundedCornerShape(16.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Text(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .fillMaxWidth(),
            text = headerText,
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.5.dp,
            color = colorResource(R.color.ThemeRelatedLines)
        )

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
        "%.${decimalNums}f".format(value / 1000f).toFloat()
    } catch (e: Exception) {
        e.printStackTrace()
        0f
    }
}