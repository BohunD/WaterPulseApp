package com.waterpulse.app.presentation.joinPro2

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.GetProPlace
import com.waterpulse.app.presentation.common.CustomSwitchButton
import com.waterpulse.app.presentation.joinPro.StartButton
import com.waterpulse.app.presentation.joinPro.SubscriptionManager
import com.waterpulse.app.presentation.joinPro2.viewmodel.JoinPro2Contract
import com.waterpulse.app.presentation.joinPro2.viewmodel.JoinPro2ViewModel
import com.waterpulse.app.presentation.registration.setupDailyGoal.SETUP_DAILY_GOAL_ROUTE_NO_ARGUMENTS
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime

private const val LIFETIME_PLAN = "Lifetime"

private const val SIX_MONTHS_PLAN = "6"
private const val TWELVE_MONTHS_PLAN = "12"

private const val ONE_MONTH_PLAN = "1"

@Composable
fun JoinPro2Screen(
    getProPlace: GetProPlace,
    onClose: () -> Unit,
    onNext: () -> Unit,
) {
    var bottomVisible by remember { mutableStateOf(false) }
    val bottomHeight by animateFloatAsState(
        targetValue = if (bottomVisible) 1.8f else 0.001f,
        animationSpec = tween(durationMillis = 500),
        label = "BottomColumn Animation"
    )
    val viewModel: JoinPro2ViewModel = hiltViewModel()
    val (state, event) = use(viewModel)

    LaunchedEffect(Unit) {
        Log.d("GET_PRO_PLACE2", getProPlace.name)
        event(JoinPro2Contract.Event.LogEnterScreen(getProPlace))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (bottomVisible) Color.Black else colorResource(R.color.ThemeRelatedBG))
    ) {
        val context = LocalContext.current
        val activity = context as? Activity
        val subscriptionManager = remember(activity) { activity?.let { SubscriptionManager(it) } }


        LaunchedEffect(subscriptionManager) {
            subscriptionManager?.startBillingConnection {
                Log.d("JoinProScreen", "Billing client ready")
            }
        }
        TopColumn(
            state, event,
            getProPlace,
            subscriptionManager,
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
                if (remainingTime.isNotEmpty()) {

                    bottomVisible = true
                }
            }
            if (remainingTime.isNotEmpty()) {
                BottomColumn(Modifier.weight(bottomHeight), remainingTime){
                    subscriptionManager?.purchaseSubscription("lifetime_plan_id")
                    if (getProPlace == GetProPlace.SETUP_DAILY_GOAL)
                        onNext()
                    else onClose()                }
            }
        }
    }
}

@Composable
private fun TopColumn(
    state: JoinPro2Contract.State,
    event: (JoinPro2Contract.Event) -> Unit,
    getProPlace: GetProPlace,
    subscriptionManager: SubscriptionManager?,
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
                    colorResource(R.color.GradientBlue),
                    colorResource(R.color.ThemeRelatedBG),
                    colorResource(R.color.ThemeRelatedBG),
                    colorResource(R.color.ThemeRelatedBG),
                    colorResource(R.color.ThemeRelatedBG),
                ),
                angle = 270f
            )
    ) {
        val statusBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetTop.toDp()
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(modifier = Modifier
                .padding(top = statusBarHeight + 10.dp, end = 16.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.ThemeRelatedContent).copy(alpha = 0.1f))
                .clickable {
                    onClose()
                }
                .padding(2.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    tint = colorResource(R.color.ThemeRelatedContent).copy(alpha = 0.5f)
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
                    fontWeight = FontWeight(600),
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
                    priceText = "\$1.99",
                    selectedPlan = state.selectedPlan,
                    trialSelected = state.trialSelected,
                    onClick = {
                        event(JoinPro2Contract.Event.SelectPlan(it))
                    }
                )
                Spacer(Modifier.width(10.dp))
                PlanItem(
                    modifier = Modifier.weight(1f),
                    bottomAdditionalText = stringResource(R.string.best_offer),
                    topAdditionalText = stringResource(R.string.save_16_8),
                    planDurationText = SIX_MONTHS_PLAN,
                    middleText = stringResource(R.string.months),
                    priceText = "\$9.99",
                    selectedPlan = state.selectedPlan,
                    trialSelected = state.trialSelected,
                    onClick = {
                        event(JoinPro2Contract.Event.SelectPlan(it))

                    }
                )
                Spacer(Modifier.width(10.dp))
                PlanItem(
                    modifier = Modifier.weight(1f),
                    bottomAdditionalText = "",
                    topAdditionalText = stringResource(R.string.save_32_1),
                    planDurationText = "12",
                    middleText = stringResource(R.string.months),
                    priceText = "\$18.99",
                    selectedPlan = state.selectedPlan,
                    trialSelected = state.trialSelected,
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
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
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
                ONE_MONTH_PLAN -> "monthly_plan_id"
                SIX_MONTHS_PLAN -> "6_months_plan_id"
                TWELVE_MONTHS_PLAN -> "12_months_plan_id"
                LIFETIME_PLAN -> "lifetime_plan_id"
                else -> null
            }
            if ((planId == null && state.selectedPlan == null) || state.trialSelected) {
                event(JoinPro2Contract.Event.TryTrial {
                    onClose()
                })
            } else {
                planId?.let {
                    subscriptionManager?.purchaseSubscription(it)
                    event(JoinPro2Contract.Event.LogBuyClick(it, getProPlace))
                    onClose()
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = state.cancelAnyTimeText,
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.raleway)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(18.dp))
        if(!bottomVisible) {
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
                        .clickable { }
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
        val bottomBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetBottom.toDp()
        }
        Spacer(Modifier.height(if(bottomVisible) 12.dp else bottomBarHeight + 12.dp))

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
private fun BottomColumn(modifier: Modifier, remainingTime: String, onPurchase: ()->Unit) {
        Box(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(topEnd = 24.dp, topStart = 24.dp))
            .gradientBackground(colors = listOf(Color(0xFF656565), Color(0xFF1E1E1E)), angle = 270f)
            .padding(1.dp)) {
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
                            text = "$32.00",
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
                                onPurchase()
                            }
                            .padding(8.dp)
                    )
                }
                val bottomBarHeight = with(LocalDensity.current) {
                    WindowInsetsCompat.toWindowInsetsCompat(
                        LocalView.current.rootView.rootWindowInsets
                    ).systemWindowInsetBottom.toDp()
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier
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
                            textAlign = TextAlign.Start,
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
                            .clickable { }
                            .wrapContentHeight(align = Alignment.CenterVertically),
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.raleway)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            textAlign = TextAlign.End,
                        ),
                        overflow = TextOverflow.Ellipsis
                    )

                }

                Spacer(Modifier.height(bottomBarHeight + 10.dp))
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
        if (index % 3 == 0) {
            CarouselItem(
                headerText1 = stringResource(R.string.elevate_your),
                headerText2 = stringResource(R.string.hydration_game),
                bodyText = stringResource(R.string.gain_deeper_insights_unlock_premium_features_and_stay_on_top_of_your_water_intake_effortlessly),
                backgroundColor = Color(0xFF0591E2),
                headerAdditionalColor = Color.White,
                imageId = R.drawable.elevate_your_hydration_game
            )
        }
        if (index % 3 == 1) {

            CarouselItem(
                headerText1 = stringResource(R.string.unlock_pro_stay),
                headerText2 = stringResource(R.string.hydrated_like_a_pro),
                bodyText = stringResource(R.string.master_your_daily_water_intake_with_smart_tracking_and_exclusive_insights_tailored_just_for_you),
                backgroundColor = Color(0xFFE2A405),
                headerAdditionalColor = Color.White,
                imageId = R.drawable.unlock_pro_stay_hydrated
            )
        }
        if (index % 3 == 2) {

            CarouselItem(
                headerText1 = stringResource(R.string.stay_on_track_),
                headerText2 = stringResource(R.string.stay_healthy),
                bodyText = stringResource(R.string.let_waterpulse_pro_handle_your_hydration_needs_while_you_focus_on_what_truly_matters),
                backgroundColor = Color(0xFF232323),
                headerAdditionalColor = Color(0xFFFFC055),
                imageId = R.drawable.stay_on_track_stay_healthy
            )
        }
    }
}

@Composable
private fun CarouselItem(
    headerText1: String,
    headerText2: String,
    bodyText: String,
    backgroundColor: Color,
    headerAdditionalColor: Color = Color.White,
    imageId: Int,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(343 / 171f)
            .clip(RoundedCornerShape(16.dp))
            .background(color = backgroundColor),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 15.dp)
                    .weight(3f)
            ) {
                val annotatedString = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(700),
                            color = Color.White,
                        )
                    ) {
                        append(headerText1)
                    }
                    withStyle(
                        SpanStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(700),
                            color = headerAdditionalColor,
                        )
                    ) {
                        append(headerText2)
                    }
                }
                Text(
                    text = annotatedString,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
                        color = Color.White,
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bodyText,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(600),
                        color = Color.White,
                    )
                )
            }
            Spacer(Modifier.weight(2f))
        }
        Image(
            painter = painterResource(imageId),
            contentDescription = null,
            modifier = Modifier
                .fillMaxHeight()
                .align(Alignment.CenterEnd),
            contentScale = ContentScale.FillHeight
        )
    }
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
    trialSelected: Boolean,
    onClick: (String) -> Unit,
) {
    val isSelected = (selectedPlan == planDurationText && !trialSelected)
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


