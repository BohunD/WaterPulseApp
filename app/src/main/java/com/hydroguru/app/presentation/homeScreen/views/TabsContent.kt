package com.hydroguru.app.presentation.homeScreen.views

import android.app.Activity
import android.content.Context
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.SharePlace
import com.hydroguru.app.presentation.homeScreen.FrameContentWithoutData
import com.hydroguru.app.presentation.homeScreen.StatisticsFrameRounded
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract.Event
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenTab
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.util.ShareView
import com.hydroguru.app.presentation.util.gradientBackground


@Composable
internal fun HistoryTabContent(
    mainActivityViewModel: MainActivityViewModel?,
    state: HomeScreenContract.State,
    event: (Event) -> Unit,
    onReminderScreen: (Boolean) -> Unit,
    onHistoryReminders: () -> Unit,
    onAboutApp: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colorResource(R.color.ThemeRelatedLines))
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(32.dp)
                .gradientBackground(
                    colors = listOf(
                        colorResource(R.color.CalendarTopGradient),
                        colorResource(R.color.transparent),
                    ), angle = 270f
                )
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(15.dp))
            StatisticsFrameRounded(
                headerText = stringResource(R.string.home_history_reminders_title),
                content = {
                    if (state.todayIntakesList.isEmpty() && !state.showNextReminder) {
                        FrameContentWithoutData(
                            R.drawable.no_history_of_water_intake,
                            stringResource(R.string.home_history_no_history_today_placeholder)
                        )
                    } else {
                        HistorySectionWithContent(
                            mainViewModel = mainActivityViewModel,
                            state,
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
                                text = stringResource(R.string.home_statistics_option_all),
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
            AppTermsPolicyRow(onAboutApp = onAboutApp)
            Spacer(Modifier.height(39.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_logo_smile_gray),
                contentDescription = null,
                contentScale = ContentScale.None,
                modifier = Modifier
                    .padding(0.dp)
                    .width(35.94382.dp)
                    .height(43.41897.dp)
            )
            Spacer(Modifier.height(11.dp))
            Text(
                text = stringResource(R.string.home_widgets_are_coming_soon),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.sf_pro)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedTertiary),
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.1.sp,
                )
            )
            Spacer(Modifier.height(100.dp))
        }
    }
}

@Composable
internal fun StatisticsTabContent(
    state: HomeScreenContract.State,
    context: Context,
    event: (Event) -> Unit,
    selectPeriod: (String) -> Unit,
    onAboutApp: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colorResource(R.color.ThemeRelatedLines))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(32.dp)
                .gradientBackground(
                    colors = listOf(
                        colorResource(R.color.CalendarTopGradient),
                        colorResource(R.color.transparent),
                    ), angle = 270f
                )
        )
        var heightTotalDrank by remember { mutableStateOf<Int?>(null) }
        var widthTotalDrank by remember { mutableStateOf<Int?>(null) }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(15.dp))

            StatisticsFrameRounded(
                headerText = stringResource(R.string.home_statistics_title),
                content = {
                    if (state.dbHasRecords) {
                        TotalDrankSection(
                            state.totalDrank,
                            state.selectedPeriod,
                            state.waterMeasure,
                            onSelectPeriod = {
                                if (!state.availableDrankPeriods.contains(it) && state.isProUser == false) {
                                    if (it == context.getString(R.string.home_statistics_option_yearly) || it == context.getString(
                                            R.string.home_statistics_option_all
                                        )
                                    ) {
                                        event(Event.ChangeTotalDrankBottomSheetVisibility(true))
                                        selectPeriod(it)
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
                                        state.waterMeasure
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
                                        shareView.setDimensions(
                                            heightTotalDrank!!,
                                            widthTotalDrank!!
                                        )

                                        shareView.post {
                                            shareView.run { captureAndShare(context.getString(R.string.share_view_sharing_text)) }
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
                            stringResource(R.string.home_statistics_no_statistics_placeholder)
                        )
                    }
                })
            AppTermsPolicyRow(onAboutApp = onAboutApp)
            Spacer(Modifier.height(39.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_logo_smile_gray),
                contentDescription = null,
                contentScale = ContentScale.None,
                modifier = Modifier
                    .padding(0.dp)
                    .width(35.94382.dp)
                    .height(43.41897.dp)
            )
            Spacer(Modifier.height(11.dp))
            Text(
                text = stringResource(R.string.home_widgets_are_coming_soon),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.sf_pro)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedTertiary),
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.1.sp,
                )
            )
            Spacer(Modifier.height(100.dp))
        }
    }
}

@Composable
internal fun TabsSelector(
    selectedTab: HomeScreenTab,
    onSelectTab: (tab: HomeScreenTab) -> Unit,
) {
    val selectedContentColor = colorResource(R.color.ThemeRelatedContent)
    val unselectedContentColor = colorResource(R.color.ThemeRelatedSecondary)

    val selectedContainerColor = colorResource(R.color.ThemeRelatedMain)
    val unselectedContainerColor = colorResource(R.color.ThemeRelatedGrayOnWhite)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(CircleShape)
            .background(
                colorResource(R.color.ThemeRelatedGrayOnWhite)
            )
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(CircleShape)
                .background(if (selectedTab == HomeScreenTab.CALENDAR) selectedContainerColor else unselectedContainerColor)
                .clickable(onClick = {onSelectTab(HomeScreenTab.CALENDAR)})
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(HomeScreenTab.CALENDAR.iconId),
                contentDescription = null,
                tint = if (selectedTab == HomeScreenTab.CALENDAR) selectedContentColor else unselectedContentColor
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = stringResource(HomeScreenTab.CALENDAR.textId),
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = if (selectedTab == HomeScreenTab.CALENDAR) selectedContentColor else unselectedContentColor,
                )
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(CircleShape)
                .background(if (selectedTab == HomeScreenTab.HISTORY) selectedContainerColor else unselectedContainerColor)
                .clickable(onClick = {onSelectTab(HomeScreenTab.HISTORY)})
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(HomeScreenTab.HISTORY.iconId),
                contentDescription = null,
                tint = if (selectedTab == HomeScreenTab.HISTORY) selectedContentColor else unselectedContentColor
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = stringResource(HomeScreenTab.HISTORY.textId),
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = if (selectedTab == HomeScreenTab.HISTORY) selectedContentColor else unselectedContentColor,
                )
            )
        }
    }
}

@Preview
@Composable
private fun TabsSelectorPreview(){
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        TabsSelector(selectedTab = HomeScreenTab.CALENDAR) { }
    }
}

@Composable
internal fun TabView(modifier: Modifier, tab: HomeScreenTab, isSelected: Boolean) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val textColor =
                colorResource(if (isSelected) R.color.ThemeRelatedContent else R.color.ThemeRelatedSecondary)
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(tab.iconId),
                contentDescription = null,
                tint = textColor
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(tab.textId),
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = textColor,
                )
            )
        }
        Spacer(Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .height(2.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isSelected) 2.dp else 1.dp)
                    .background(
                        colorResource(
                            if (isSelected) R.color.PrimaryColorPrimary
                            else R.color.ThemeRelatedLines
                        )
                    )
            )
        }
    }
}