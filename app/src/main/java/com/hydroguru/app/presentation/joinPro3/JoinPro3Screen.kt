package com.hydroguru.app.presentation.joinPro3

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract
import com.hydroguru.app.presentation.joinPro.PurchaseStatus
import com.hydroguru.app.presentation.joinPro.StartButton
import com.hydroguru.app.presentation.joinPro.SubscriptionManager
import com.hydroguru.app.presentation.joinPro2.checkIfPlanIsEmpty
import com.hydroguru.app.presentation.joinPro3.viewmodel.JoinPro3Contract
import com.hydroguru.app.presentation.joinPro3.viewmodel.JoinPro3ViewModel
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.registration.enterName.viewmodel.EnterNameContract
import com.hydroguru.app.presentation.util.GooglePlayUtils
import com.hydroguru.app.ui.mvi.collectInLaunchedEffect
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime

private const val LIFETIME_PLAN = "Lifetime"
const val SIX_MONTHS_PLAN = "6"
const val TWELVE_MONTHS_PLAN = "12"

const val ONE_MONTH_PLAN = "1"

@Composable
fun JoinPro3Screen(
    getProPlace: GetProPlace,
    mainActivityViewModel: MainActivityViewModel,
    onClose: () -> Unit,
    onNext: () -> Unit,
    onCalculatingScreen: (String) -> Unit,
) {

    BackHandler(enabled = true) {
        // Do nothing — effectively disables the back button
    }

    var bottomVisible by remember { mutableStateOf(false) }
    val viewModel: JoinPro3ViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    val context = LocalContext.current
    effect.collectInLaunchedEffect {
        when (it) {
            is JoinPro3Contract.Effect.ShowToast -> {
                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
            }

            JoinPro3Contract.Effect.RefreshUserInfo -> {
                mainActivityViewModel.refreshUserInfo()
                if (getProPlace == GetProPlace.CALCULATE_GOAL_DIALOG)
                    onCalculatingScreen(context.getString(R.string.calculating_your_daily_goal))
            }
        }
    }

    LaunchedEffect(Unit) {
        event(JoinPro3Contract.Event.LogEnterScreen(getProPlace))
    }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(if (bottomVisible) Color.Black else colorResource(R.color.ThemeRelatedBG)),
    ) {

        TopColumn(
            mainActivityViewModel,
            state,
            event,
            getProPlace,
            bottomVisible,
            Modifier
                .fillMaxWidth()
                .weight(5f),
            onCalculate = {
                onCalculatingScreen(context.getString(R.string.calculating_your_daily_goal))
            },
            onClose = {
                if (getProPlace == GetProPlace.SETUP_DAILY_GOAL) {
                    onNext()
                } else {
                    onClose()
                }
            }
        )
    }
}

@Composable
private fun TopColumn(
    mainActivityViewModel: MainActivityViewModel,
    state: JoinPro3Contract.State,
    event: (JoinPro3Contract.Event) -> Unit,
    getProPlace: GetProPlace,
    bottomVisible: Boolean,
    modifier: Modifier,
    onClose: () -> Unit,
    onCalculate: () -> Unit,
) {
    val context = LocalContext.current
    val planPrices = mainActivityViewModel.planPrices.collectAsState()
    val purchaseStatus by mainActivityViewModel.purchaseResult.collectAsState()
    LaunchedEffect(purchaseStatus) {
        if (getProPlace == GetProPlace.CALCULATE_GOAL_DIALOG) {
            when (purchaseStatus) {
                PurchaseStatus.Success -> {
                    onCalculate()
                    mainActivityViewModel.subscriptionManager.resetPurchaseStatus()
                }

                PurchaseStatus.Cancelled,
                PurchaseStatus.Error,
                    -> {
                    onClose()
                    mainActivityViewModel.subscriptionManager.resetPurchaseStatus()
                }

                else -> Unit
            }
        } else if (purchaseStatus == PurchaseStatus.Success) {
            onClose()
            mainActivityViewModel.subscriptionManager.resetPurchaseStatus()
        }
    }

    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(bottomEnd = 24.dp, bottomStart = 24.dp))
                .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier =
                Modifier
                    .statusBarsPadding()
                    .padding(top = 10.dp, end = 16.dp)
                    .fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(16.dp))
            if (state.correctDiscountCode != null && state.isTrialAvailable) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_discount),
                        tint = colorResource(R.color.ThemeRelatedContent),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = stringResource(R.string.have_discount_code),
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(400),
                                color = colorResource(R.color.ThemeRelatedContent),
                                textAlign = TextAlign.Center,
                                textDecoration = TextDecoration.Underline,
                            ),
                        modifier =
                            Modifier.clickable {
                                event(JoinPro3Contract.Event.ChangeDiscountDialogVisibility(true))
                            },
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Box(
                modifier =
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedContent).copy(alpha = 0.1f))
                        .clickable {
                            val installDateTime = state.installDateTime
                            if (installDateTime != null && Duration
                                    .between(
                                        installDateTime,
                                        LocalDateTime.now()
                                    )
                                    .toDays() >= 1 && state.isProUser != true && mainActivityViewModel.isInterstitialLoaded.value
                            ) {
                                mainActivityViewModel.trackAdShown(
                                    AnalyticsEvent.AdPlace.PRO_SCREEN,
                                    AnalyticsEvent.AdType.INTERSTITIAL
                                )
                                mainActivityViewModel.showInterstitialAd(context as Activity) {
                                    onClose()
                                }
                            } else {
                                onClose()
                            }
                        }
                        .padding(2.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    tint = colorResource(R.color.ThemeRelatedContent).copy(alpha = 0.5f),
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Pager()

        Spacer(Modifier.height(12.dp))

        Column(
            modifier =
                Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .padding(24.dp),
        ) {
            Text(
                text = stringResource(R.string.select_your_plan),
                style =
                    TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
            )

            Spacer(modifier = Modifier.height(24.dp))

            PlanItem(
                planDurationText = ONE_MONTH_PLAN,
                priceText = if (planPrices.value.monthlyPrice.isNotEmpty()) planPrices.value.monthlyPrice else stringResource(
                    R.string.loading
                ),
                selectedPlan = state.selectedPlan,
                onClick = {
                    event(JoinPro3Contract.Event.SelectPlan(it))
                },
            )

            Spacer(Modifier.height(4.dp))

            if (planPrices.value.sixMonthDiscountText.isNotEmpty()){
                PlanItemWithSave(
                    planDurationText = SIX_MONTHS_PLAN,
                    priceText = planPrices.value.sixMonthPrice,
                    selectedPlan = state.selectedPlan,
                    onClick = {
                        event(JoinPro3Contract.Event.SelectPlan(it))
                    },
                    saveAdditionalText = "Save ${planPrices.value.sixMonthDiscountText}",
                    crossedText = multiplyPriceString(priceText = planPrices.value.monthlyPrice, multiplier = 6),
                )
            }else {
                PlanItem(
                    planDurationText = SIX_MONTHS_PLAN,
                    priceText = if (planPrices.value.sixMonthPrice.isNotEmpty()) planPrices.value.sixMonthPrice else stringResource(
                        R.string.loading
                    ),
                    selectedPlan = state.selectedPlan,
                    onClick = {
                        event(JoinPro3Contract.Event.SelectPlan(it))
                    },
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (state.trialSelected) {
                                colorResource(R.color.AccentsC20)
                            } else {
                                colorResource(
                                    R.color.ThemeRelatedGrayOnWhite,
                                )
                            },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_join_pro3_trial),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp),
                )

                Spacer(Modifier.width(8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)        // takes all remaining space in Row
                        .fillMaxWidth()
                ) {
                    AutoResizeTextSingleLine(
                        text = stringResource(R.string.not_sure_enable_free_trial),
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(800),
                                color = colorResource(R.color.ThemeRelatedContent),
                            ),
                        maxLines = 1,
                        maxFontSize = 14.sp,
                        minFontSize = 10.sp
                    )

                    AutoResizeTextSingleLine(
                        text = stringResource(R.string._3_days_totally_free_no_charging),
                        style =
                            TextStyle(
                                fontSize = 12.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(500),
                                color = colorResource(R.color.ThemeRelatedContent),
                            ),
                        maxLines = 1,
                        maxFontSize = 12.sp,
                        minFontSize = 10.sp
                    )
                }

                Spacer(Modifier.width(4.dp))

                CustomSwitchButton(
                    modifier =
                        Modifier
                            .padding(1.dp)
                            .width(57.dp)
                            .height(28.dp),
                    onText = "",
                    offText = "",
                    isChecked = state.trialSelected,
                    backgroundColor = colorResource(R.color.AccentsC100),
                    uncheckedBackgroundColor = colorResource(R.color.StaticTertiary),
                    onCheckedChange = { event(JoinPro3Contract.Event.SelectTrial(it)) },
                )
            }

            Spacer(Modifier.height(24.dp))

            StartButton(
                selectedPlan = state.selectedPlan,
                trialSelected = state.trialSelected,
                paddingValues = PaddingValues(0.dp),
            ) {
                val planId =
                    when (state.selectedPlan) {
                        ONE_MONTH_PLAN -> if (state.trialSelected) "pro-one-month-trial" else "pro-one-month"
                        SIX_MONTHS_PLAN -> if (state.trialSelected) "pro-six-month-trial" else "pro-six-month"
                        TWELVE_MONTHS_PLAN -> if (state.trialSelected) "pro-one-year-trial" else "pro-one-year"
                        LIFETIME_PLAN -> "pro_lifetime"
                        else -> null
                    }

                if (checkIfPlanIsEmpty(state.selectedPlan, planPrices.value)) {
                    Toast.makeText(context, "An error occurred. Try later", Toast.LENGTH_LONG)
                        .show()
                    onClose()
                } else {
                    planId?.let {
                        mainActivityViewModel.trackPurchase(
                            AnalyticsEvent.AdPlace.PRO_SCREEN_ONE,
                            it
                        )
                        mainActivityViewModel.purchase(it, activity = context as Activity)
                        event(JoinPro3Contract.Event.LogBuyClick(it, getProPlace))
                    }
                }
            }


            Spacer(Modifier.height(16.dp))

            val price = when (state.selectedPlan) {
                ONE_MONTH_PLAN -> planPrices.value.monthlyPrice
                SIX_MONTHS_PLAN -> planPrices.value.sixMonthPrice
                TWELVE_MONTHS_PLAN -> planPrices.value.yearlyPrice
                else -> " "
            }
            Text(
                text =
                    if (state.trialSelected) {
                        stringResource(
                            R.string.free_trial_for_3_days_then_per_months_cancel_before_the_trial_ends_to_avoid_being_charged,
                            price,
                            state.selectedPlan
                        )
                    } else {
                        stringResource(
                            R.string.you_ll_be_charged_now_the_subscription_renews_automatically_every_months_unless_canceled,
                            price,
                            state.selectedPlan
                        )
                    },
                style =
                    TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(28.dp))
        if (!bottomVisible) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.terms_of_use),
                    modifier = Modifier
                        .height(24.dp)
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(context.getString(R.string.terms_of_use_url))
                            )
                            context.startActivity(intent)
                        }
                        .wrapContentHeight(align = Alignment.CenterVertically),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.raleway)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    )
                )
                VerticalDivider(
                    thickness = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    modifier = Modifier.height(24.dp)
                )
                Text(
                    text = stringResource(R.string.privacy_policy),
                    modifier = Modifier
                        .height(24.dp)
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(context.getString(R.string.privacy_policy_url))
                            )
                            context.startActivity(intent)
                        }
                        .wrapContentHeight(align = Alignment.CenterVertically),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.raleway)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    )
                )
                VerticalDivider(
                    thickness = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    modifier = Modifier.height(24.dp)
                )
                Text(
                    text = stringResource(R.string.manage_subscription),
                    modifier = Modifier
                        .height(24.dp)
                        .clickable { GooglePlayUtils.openGooglePlaySubscriptions(context) }
                        .wrapContentHeight(align = Alignment.CenterVertically),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.raleway)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    ),
                    overflow = TextOverflow.Ellipsis
                )

            }

        }

        Spacer(
            modifier =
                Modifier
                    .navigationBarsPadding()
                    .height(32.dp),
        )
    }

    if (state.showDiscountDialog) {
        DiscountDialog(
            currentCode = state.currentDiscountText,
            onCodeChange = { event(JoinPro3Contract.Event.SetDiscountText(it)) },
            onDismiss = { event(JoinPro3Contract.Event.ChangeDiscountDialogVisibility(false)) }
        ) {
            event(JoinPro3Contract.Event.VerifyDiscountCode)
            event(JoinPro3Contract.Event.ChangeDiscountDialogVisibility(false))
        }
    }
}

@Composable
fun DiscountDialog(
    currentCode: String,
    onCodeChange: (code: String) -> Unit,
    onDismiss: () -> Unit,
    onVerify: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier =
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .border(
                        color = colorResource(R.color.PrimaryColorPrimaryBG),
                        width = 3.dp,
                        shape = RoundedCornerShape(24.dp),
                    ),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 24.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_discount_dialog),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(56.dp)
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.have_discount_code),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    text = stringResource(R.string.complete_the_field_below_to_get_discount),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    Modifier
                        .padding(horizontal = 6.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            color = colorResource(R.color.ThemeRelatedLines),
                            shape = RoundedCornerShape(12.dp),
                            width = 1.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    TextField(
                        value = currentCode,
                        onValueChange = onCodeChange,
                        colors = TextFieldDefaults.colors().copy(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = if (currentCode.isEmpty()) Color.Transparent else colorResource(
                                R.color.ThemeRelatedContent
                            )
                        ),
                        maxLines = 1,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(800),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        ),
                        placeholder = {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.enter_code),
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(700),
                                        color = colorResource(R.color.ThemeRelatedTertiary),
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }

                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                RoundedButton(
                    paddingValues = PaddingValues(),
                    containerColorId = if (currentCode.isNotEmpty()) R.color.PrimaryColorPrimary else R.color.ThemeRelatedTertiary,
                    textColorId = if (currentCode.isNotEmpty()) R.color.white else R.color.ThemeRelatedSecondary,
                    text = stringResource(R.string.verify),
                ) {
                    if (currentCode.isNotEmpty()) {
                        onVerify()
                    }
                }

            }

            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                        .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_dismiss),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedContent),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun Pager() {
    val pagerState = rememberPagerState(pageCount = { Int.MAX_VALUE })
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            val nextPage = (pagerState.currentPage + 1) % Int.MAX_VALUE
            pagerState.animateScrollToPage(nextPage, animationSpec = tween(durationMillis = 800))
        }
    }
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(end = 28.dp, start = 16.dp),
        pageSpacing = 12.dp,
    ) { index ->
        if (index % 5 == 0) {
            CarouselItem(
                imageId = R.drawable.paywall_just_you_your_goal,
            )
        }
        if (index % 5 == 1) {
            CarouselItem(
                imageId = R.drawable.paywall_unlimited_insights,
            )
        }
        if (index % 5 == 2) {
            CarouselItem(
                imageId = R.drawable.paywall_smarter_faster,
            )
        }
        if (index % 5 == 3) {
            CarouselItem(
                imageId = R.drawable.paywall_built_by_us,
            )
        }
        if (index % 5 == 4) {
            CarouselItem(
                imageId = R.drawable.paywall_healthy_habits,
            )
        }
    }
}

@Composable
private fun CarouselItem(imageId: Int) {
    Image(
        painter = painterResource(imageId),
        contentDescription = null,
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(361 / 171f)
                .clip(RoundedCornerShape(16.dp)),
    )
}

@Composable
fun PlanItem(
    modifier: Modifier = Modifier,
    planDurationText: String,
    priceText: String,
    selectedPlan: String?,
    onClick: (String) -> Unit,
) {
    val isSelected = (selectedPlan == planDurationText)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(
                shape = RoundedCornerShape(12.dp),
                width = if (isSelected) 2.dp else 1.dp,
                color =
                    if (isSelected) {
                        colorResource(R.color.ThemeRelatedContent)
                    } else {
                        colorResource(R.color.ThemeRelatedLines)
                    },
            )
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.ThemeRelatedMain))
            .clickable {
                onClick(planDurationText)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_checkmark),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier =
                    Modifier
                        .size(24.dp),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(
                            shape = CircleShape,
                            color = colorResource(R.color.ThemeRelatedLines),
                            width = 1.dp,
                        ),
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = planDurationText,
                style =
                    TextStyle(
                        fontSize = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    ),
            )

            Text(
                text = stringResource(R.string.months_upper),
                style =
                    TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    ),
            )
        }

        Spacer(Modifier.weight(1f))

        Spacer(Modifier.width(8.dp))

        Text(
            text = priceText,
            style =
                TextStyle(
                    fontSize = 20.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                ),
        )
    }
}

@Composable
private fun PlanItemWithSave(
    planDurationText: String,
    priceText: String,
    selectedPlan: String?,
    onClick: (String) -> Unit,
    saveAdditionalText: String,
    crossedText: String,
) {
    Box(modifier = Modifier.fillMaxWidth()) {

        val isSelected = (selectedPlan == planDurationText)

        Row(
            modifier = Modifier.padding(top = 10.dp)
                .fillMaxWidth()
                .border(
                    shape = RoundedCornerShape(12.dp),
                    width = if (isSelected) 2.dp else 1.dp,
                    color =
                        if (isSelected) {
                            colorResource(R.color.ThemeRelatedContent)
                        } else {
                            colorResource(R.color.ThemeRelatedLines)
                        },
                )
                .clip(RoundedCornerShape(12.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .clickable {
                    onClick(planDurationText)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isSelected) {
                Icon(
                    painter = painterResource(R.drawable.ic_checkmark),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedContent),
                    modifier =
                        Modifier
                            .size(24.dp),
                )
            } else {
                Box(
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .border(
                                shape = CircleShape,
                                color = colorResource(R.color.ThemeRelatedLines),
                                width = 1.dp,
                            ),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = planDurationText,
                    style =
                        TextStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        ),
                )

                Text(
                    text = stringResource(R.string.months_upper),
                    style =
                        TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            textAlign = TextAlign.Center,
                        ),
                )
            }

            Spacer(Modifier.weight(1f))

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = priceText,
                    style =
                        TextStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(700),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        ),
                )

                Text(
                    text = crossedText,
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight(600),
                    textDecoration = TextDecoration.LineThrough
                )
            }
        }

        Text(
            text = saveAdditionalText,
            style =
                TextStyle(
                    fontSize = 10.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(500),
                    color = Color(0xFF025560),
                    textAlign = TextAlign.Center,
                ),
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF87F1FF))
                    .padding(4.dp),
        )
    }

}

fun multiplyPriceString(priceText: String, multiplier: Int): String {
    val parts = priceText.trim().replace(" ", " ").split(" ")

    if (parts.size < 2) return priceText

    val currency = parts[0]
    val numberPart = parts[1]

    val decimalPlaces = numberPart.substringAfterLast('.', "").length
        .takeIf { it != numberPart.length } ?: 0
    val cleanNumber = numberPart.replace(" ", "").toDoubleOrNull() ?: return priceText

    val multiplied = cleanNumber * multiplier

    val formatter = java.text.DecimalFormat().apply {
        groupingSize = 3
        isGroupingUsed = true
        decimalFormatSymbols = decimalFormatSymbols.apply {
            groupingSeparator = ' '
            decimalSeparator = '.'
        }
        minimumFractionDigits = decimalPlaces
        maximumFractionDigits = decimalPlaces
    }

    return "$currency ${formatter.format(multiplied)}"
}

@Composable
fun AutoResizeTextSingleLine(
    text: String,
    modifier: Modifier = Modifier,
    maxFontSize: TextUnit = 16.sp,
    minFontSize: TextUnit = 8.sp,
    style: TextStyle,
    maxLines: Int = 1
) {
    require(maxLines == 1) { "This helper targets a single line. For multi-line, adapt to height." }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    var chosenSize by remember(text) { mutableStateOf(maxFontSize) }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val targetWidthPx = with(density) { maxWidth.toPx() }

        // Compute the best size once per text/width change
        LaunchedEffect(text, targetWidthPx, maxFontSize, minFontSize, style) {
            var low = minFontSize.value
            var high = maxFontSize.value
            var best = low

            while (low <= high) {
                val mid = (low + high) / 2f
                val result = textMeasurer.measure(
                    text = AnnotatedString(text),
                    style = style.copy(fontSize = mid.sp),
                    maxLines = 1
                )
                val fits = result.size.width <= targetWidthPx
                if (fits) {
                    best = mid
                    low = mid + 0.5f
                } else {
                    high = mid - 0.5f
                }
            }
            chosenSize = best.sp
        }

        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = style.copy(fontSize = chosenSize)
        )
    }
}
