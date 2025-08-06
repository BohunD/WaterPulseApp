package com.hydroguru.app.presentation.joinPro2

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.joinPro.PurchaseStatus
import com.hydroguru.app.presentation.joinPro.StartButton
import com.hydroguru.app.presentation.joinPro.SubscriptionPlanPrices
import com.hydroguru.app.presentation.joinPro2.viewmodel.JoinPro2Contract
import com.hydroguru.app.presentation.joinPro2.viewmodel.JoinPro2ViewModel
import com.hydroguru.app.presentation.joinPro3.DiscountDialog
import com.hydroguru.app.presentation.joinPro3.viewmodel.JoinPro3Contract
import com.hydroguru.app.presentation.mainActivity.MainActivityViewModel
import com.hydroguru.app.presentation.util.GooglePlayUtils
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.ui.mvi.collectInLaunchedEffect
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime

private const val LIFETIME_PLAN = "Lifetime"

private const val SIX_MONTHS_PLAN = "6"
private const val TWELVE_MONTHS_PLAN = "12"

private const val ONE_MONTH_PLAN = "1"

@Composable
fun JoinPro2Screen(
    mainActivityViewModel: MainActivityViewModel,
    getProPlace: GetProPlace,
    showLifetime: Boolean,
    onClose: () -> Unit,
    onNext: () -> Unit,
) {

    BackHandler(enabled = true) {
        // Do nothing — effectively disables the back button
    }
    var bottomVisible by remember { mutableStateOf(false) }
    val bottomHeight by animateFloatAsState(
        targetValue = if (bottomVisible) 1.4f else 0.001f,
        animationSpec = tween(durationMillis = 500),
        label = "BottomColumn Animation"
    )
    val viewModel: JoinPro2ViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    val context = LocalContext.current

    effect.collectInLaunchedEffect {
        when (it) {
            is JoinPro2Contract.Effect.ShowToast -> {
                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
            }

            JoinPro2Contract.Effect.RefreshUserInfo -> {
                mainActivityViewModel.refreshUserInfo()
            }
        }
    }

    LaunchedEffect(Unit) {
        event(JoinPro2Contract.Event.LogEnterScreen(getProPlace))
    }
    val purchaseStatus by mainActivityViewModel.purchaseResult.collectAsState()
    LaunchedEffect(purchaseStatus) {
        if (purchaseStatus == PurchaseStatus.Success) {
            onClose()
            mainActivityViewModel.subscriptionManager.resetPurchaseStatus()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (bottomVisible) Color.Black else colorResource(R.color.ThemeRelatedBG))
    ) {
        val context = LocalContext.current
        val planPrices = mainActivityViewModel.planPrices.collectAsState()
        TopColumn(
            mainActivityViewModel,
            planPrices = planPrices,
            state, event,
            getProPlace,
            bottomVisible,
            Modifier
                .fillMaxWidth()
                .weight(5f)
        ) {
            if (getProPlace == GetProPlace.SETUP_DAILY_GOAL)
                onNext()
            else onClose()
        }
        val installDateTime = state.installDateTime
        installDateTime?.let { installTime ->
            val remainingTime by produceState(initialValue = getRemainingTime(installTime)) {
                while (true) {
                    delay(60_000)
                    value = getRemainingTime(installTime)
                }
            }

            LaunchedEffect(Unit) {
                delay(600)
                if (remainingTime.isNotEmpty() && showLifetime) {
                    bottomVisible = true
                }
            }
            if (remainingTime.isNotEmpty() && showLifetime) {
                val isLifetimePriceEmpty = checkIfPlanIsEmpty(LIFETIME_PLAN, planPrices.value)
                BottomColumn(
                    lifetimePrice = planPrices.value.lifetimePrice,
                    Modifier.weight(bottomHeight),
                    remainingTime,
                    isLifetimePriceEmpty
                ) {
                    mainActivityViewModel.trackPurchase(
                        AnalyticsEvent.AdPlace.PRO_SCREEN_ONE,
                        "pro_lifetime"
                    )
                    mainActivityViewModel.purchase("pro_lifetime", context as Activity)
                }
            }
        }
    }
    if (state.showDiscountDialog) {
        DiscountDialog(
            currentCode = state.currentDiscountText,
            onCodeChange = { event(JoinPro2Contract.Event.SetDiscountText(it)) },
            onDismiss = { event(JoinPro2Contract.Event.ChangeDiscountDialogVisibility(false)) }
        ) {
            event(JoinPro2Contract.Event.VerifyDiscountCode)
            event(JoinPro2Contract.Event.ChangeDiscountDialogVisibility(false))
            if (mainActivityViewModel.isProUser.value)
                onClose()
        }
    }
}

@Composable
private fun TopColumn(
    mainActivityViewModel: MainActivityViewModel,
    planPrices: State<SubscriptionPlanPrices>,
    state: JoinPro2Contract.State,
    event: (JoinPro2Contract.Event) -> Unit,
    getProPlace: GetProPlace,
    bottomVisible: Boolean,
    modifier: Modifier,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(bottomEnd = 24.dp, bottomStart = 24.dp))
            .verticalScroll(rememberScrollState())
            .gradientBackground(
                colors = listOf(
                    colorResource(R.color.ThemeRelatedBG),
                    colorResource(R.color.ThemeRelatedBG),
                    colorResource(R.color.ThemeRelatedBG),
                    colorResource(R.color.ThemeRelatedBG),
                    colorResource(R.color.ThemeRelatedBG),
                ),
                angle = 270f
            )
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
                            event(JoinPro2Contract.Event.ChangeDiscountDialogVisibility(true))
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
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.periodicity_plans),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                PlanItem(
                    modifier = Modifier.weight(1f),
                    bottomAdditionalText = "",
                    topAdditionalText = "",
                    planDurationText = ONE_MONTH_PLAN,
                    middleText = stringResource(R.string.month),
                    priceText = if (planPrices.value.monthlyPrice.isNotEmpty()) planPrices.value.monthlyPrice else stringResource(
                        R.string.loading
                    ),
                    selectedPlan = state.selectedPlan,
                    onClick = {
                        event(JoinPro2Contract.Event.SelectPlan(it))
                    }
                )
                Spacer(Modifier.width(10.dp))
                PlanItem(
                    modifier = Modifier.weight(1f),
                    bottomAdditionalText = stringResource(R.string.best_offer),
                    topAdditionalText = if (planPrices.value.sixMonthDiscountText.isNotEmpty()) "Save ${planPrices.value.sixMonthDiscountText}" else "",
                    planDurationText = SIX_MONTHS_PLAN,
                    middleText = stringResource(R.string.months),
                    priceText = if (planPrices.value.sixMonthPrice.isNotEmpty()) planPrices.value.sixMonthPrice else stringResource(
                        R.string.loading
                    ),
                    selectedPlan = state.selectedPlan,
                    onClick = {
                        event(JoinPro2Contract.Event.SelectPlan(it))

                    }
                )
                Spacer(Modifier.width(10.dp))
                PlanItem(
                    modifier = Modifier.weight(1f),
                    bottomAdditionalText = "",
                    topAdditionalText = if (planPrices.value.yearlyDiscountText.isNotEmpty()) "Save ${planPrices.value.yearlyDiscountText}" else "",
                    planDurationText = TWELVE_MONTHS_PLAN,
                    middleText = stringResource(R.string.months),
                    priceText = if (planPrices.value.yearlyPrice.isNotEmpty()) planPrices.value.yearlyPrice else stringResource(
                        R.string.loading
                    ),
                    selectedPlan = state.selectedPlan,
                    onClick = {
                        event(JoinPro2Contract.Event.SelectPlan(it))
                    }
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.not_sure_enable_free_trial),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
                CustomSwitchButton(modifier = Modifier
                    .padding(1.dp)
                    .width(57.dp)
                    .height(28.dp),
                    onText = "",
                    offText = "",
                    isChecked = state.trialSelected,
                    onCheckedChange = { event(JoinPro2Contract.Event.SelectTrial(it)) })
            }
        }
        Spacer(Modifier.height(19.dp))
        Spacer(Modifier.weight(1f))
        StartButton(
            selectedPlan = state.selectedPlan,
            trialSelected = state.trialSelected
        ) {
            val planId = when (state.selectedPlan) {
                ONE_MONTH_PLAN -> if (!state.trialSelected) "pro-one-month" else "pro-one-month-trial"
                SIX_MONTHS_PLAN -> if (!state.trialSelected) "pro-six-month" else "pro-six-month-trial"
                TWELVE_MONTHS_PLAN -> if (!state.trialSelected) "pro-one-year" else "pro-one-year-trial"
                LIFETIME_PLAN -> "pro_lifetime"
                else -> null
            }
            if (checkIfPlanIsEmpty(state.selectedPlan, planPrices.value)) {
                Toast.makeText(context, "An error occurred. Try later", Toast.LENGTH_LONG).show()
                onClose()
            } else {
                planId?.let {
                    mainActivityViewModel.trackPurchase(
                        AnalyticsEvent.AdPlace.PRO_SCREEN_TWO,
                        it
                    )
                    mainActivityViewModel.purchase(it, context as Activity)
                    event(JoinPro2Contract.Event.LogBuyClick(it, getProPlace))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val price = when (state.selectedPlan) {
            com.hydroguru.app.presentation.joinPro3.ONE_MONTH_PLAN -> planPrices.value.monthlyPrice
            com.hydroguru.app.presentation.joinPro3.SIX_MONTHS_PLAN -> planPrices.value.sixMonthPrice
            com.hydroguru.app.presentation.joinPro3.TWELVE_MONTHS_PLAN -> planPrices.value.yearlyPrice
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
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.raleway)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(18.dp))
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
                    //.weight(1f)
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
                    // .weight(1f)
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
                    //.weight(1f)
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

        val bottomBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetBottom.toDp()
        }
        Spacer(Modifier.height(if (bottomVisible) 22.dp else bottomBarHeight + 12.dp))

    }
}

private fun getRemainingTime(installTime: LocalDateTime): String {
    val now = LocalDateTime.now()
    val endTime = installTime.plusDays(30)

    if (now.isAfter(endTime)) {
        return ""
    }
    val duration = Duration.between(now, endTime)
    val days = duration.toDays()
    val hours = duration.toHours() % 24
    val minutes = duration.toMinutes() % 60

    return "Will end in ${days}D ${hours}H ${minutes}M"
}

@Composable
private fun BottomColumn(
    lifetimePrice: String,
    modifier: Modifier,
    remainingTime: String,
    isPlanPriceEmpty: Boolean,
    onPurchase: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = 24.dp, topStart = 24.dp))
            .gradientBackground(colors = listOf(Color(0xFF656565), Color(0xFF1E1E1E)), angle = 270f)
            .padding(1.dp)
    ) {
        val context = LocalContext.current
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .clip(RoundedCornerShape(topEnd = 23.dp, topStart = 23.dp))
                .background(Color(0xFF1E1E1E))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.lifetime_plan_),
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = Color.White,
                    )
                )

                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.limited_offer),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.sf_pro)),
                        fontWeight = FontWeight(800),
                        color = Color(0xFFFFFFFF),
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            color = Color(0xFFFF455E),
                            shape = RoundedCornerShape(size = 6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = remainingTime,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = Color.White.copy(alpha = 0.4f),
                )
            )
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (lifetimePrice.isNotEmpty()) lifetimePrice else stringResource(R.string.loading),
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(700),
                            color = Color.White,
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.pay_once_pro_plan_forever),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(400),
                            color = Color.White.copy(alpha = 0.4f),
                        )
                    )
                }
                Text(
                    text = stringResource(R.string.purchase_lifetime_plan),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.dark),
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(200.dp))
                        .background(Color.White)
                        .clickable {
                            if (isPlanPriceEmpty) {
                                Toast
                                    .makeText(
                                        context,
                                        "An error occured. Try later",
                                        Toast.LENGTH_LONG
                                    )
                                    .show()
                            } else {
                                onPurchase()
                            }
                        }
                        .padding(8.dp)
                )
            }
            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(11.dp)
            )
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
private fun CarouselItem(
    imageId: Int,
) {
    Image(
        painter = painterResource(imageId),
        contentDescription = null,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(361 / 171f)
            .clip(RoundedCornerShape(16.dp))
    )
}

@Composable
fun PlanItem(
    modifier: Modifier,
    bottomAdditionalText: String,
    topAdditionalText: String,
    planDurationText: String,
    middleText: String,
    priceText: String,
    selectedPlan: String?,
    onClick: (String) -> Unit,
) {
    val isSelected = (selectedPlan == planDurationText)
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 22.dp)
                .aspectRatio(103f / 107f)
                .then(

                    if (isSelected)
                        Modifier.border(
                            shape = if (bottomAdditionalText.isNotEmpty()) {
                                RoundedCornerShape(topEnd = 12.dp, topStart = 12.dp)
                            } else RoundedCornerShape(12.dp),
                            width = 2.dp,
                            color = if (isSelected) colorResource(R.color.ThemeRelatedContent) else {
                                colorResource(R.color.ThemeRelatedLines)
                            }
                        )
                    else

                        Modifier.border(
                            shape = if (bottomAdditionalText.isNotEmpty()) {
                                RoundedCornerShape(topEnd = 12.dp, topStart = 12.dp)
                            } else RoundedCornerShape(12.dp),
                            width = 1.dp,
                            color = if (isSelected) colorResource(R.color.PrimaryColorPrimary) else {
                                colorResource(R.color.ThemeRelatedLines)
                            }
                        )
                )
                .clip(RoundedCornerShape(12.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .clickable {
                    onClick(planDurationText)
                }
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = planDurationText,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent).copy(alpha = if (isSelected) 1f else 0.7f),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(Modifier.height(8.dp))

            Text(
                text = middleText,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(400),
                    color = colorResource(R.color.ThemeRelatedContent).copy(alpha = if (isSelected) 1f else 0.7f),
                    textAlign = TextAlign.Center,
                )
            )

            Text(
                text = priceText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent).copy(alpha = if (isSelected) 1f else 0.7f),
                    textAlign = TextAlign.Center,
                )
            )
        }
        if (topAdditionalText.isNotEmpty()) {
            Text(
                text = topAdditionalText,
                style = TextStyle(
                    fontSize = 10.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(500),
                    color = Color(0xFF025560),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF87F1FF))
                    .padding(4.dp)
            )
        }

        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_checkmark),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 22.dp, end = 6.dp)
                    .size(24.dp)
            )
        }
        Text(
            text = bottomAdditionalText,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = if (bottomAdditionalText.isNotEmpty()) Color(0xFF87F1FF) else Color.Transparent,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 1.dp)
                .fillMaxWidth()
                .clip(
                    shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                )
                .background(
                    if (bottomAdditionalText.isEmpty()) Color.Transparent else Color(
                        0xFF025560
                    )
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)

        )

    }

}

fun checkIfPlanIsEmpty(planId: String, planPrices: SubscriptionPlanPrices): Boolean {
    return when (planId) {
        ONE_MONTH_PLAN -> planPrices.monthlyPrice.isEmpty()
        SIX_MONTHS_PLAN -> planPrices.sixMonthPrice.isEmpty()
        TWELVE_MONTHS_PLAN -> planPrices.yearlyPrice.isEmpty()
        LIFETIME_PLAN -> planPrices.lifetimePrice.isEmpty()
        else -> true
    }
}

