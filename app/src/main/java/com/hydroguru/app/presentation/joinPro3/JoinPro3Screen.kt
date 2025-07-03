package com.hydroguru.app.presentation.joinPro3

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.joinPro.StartButton
import com.hydroguru.app.presentation.joinPro.SubscriptionManager
import com.hydroguru.app.presentation.joinPro3.viewmodel.JoinPro3Contract
import com.hydroguru.app.presentation.joinPro3.viewmodel.JoinPro3ViewModel
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.delay

private const val LIFETIME_PLAN = "Lifetime"

private const val SIX_MONTHS_PLAN = "6"
private const val TWELVE_MONTHS_PLAN = "12"

private const val ONE_MONTH_PLAN = "1"

@Composable
fun JoinPro3Screen(
    getProPlace: GetProPlace,
    onClose: () -> Unit,
    onNext: () -> Unit,
) {
    var bottomVisible by remember { mutableStateOf(false) }
    val viewModel: JoinPro3ViewModel = hiltViewModel()
    val (state, event) = use(viewModel)

    LaunchedEffect(Unit) {
        event(JoinPro3Contract.Event.LogEnterScreen(getProPlace))
    }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(if (bottomVisible) Color.Black else colorResource(R.color.ThemeRelatedBG)),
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
            state,
            event,
            getProPlace,
            subscriptionManager,
            bottomVisible,
            Modifier
                .fillMaxWidth()
                .weight(5f),
        ) {
            if (getProPlace == GetProPlace.SETUP_DAILY_GOAL) {
                onNext()
            } else {
                onClose()
            }
        }
    }
}

@Composable
private fun TopColumn(
    state: JoinPro3Contract.State,
    event: (JoinPro3Contract.Event) -> Unit,
    getProPlace: GetProPlace,
    subscriptionManager: SubscriptionManager?,
    bottomVisible: Boolean,
    modifier: Modifier,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(bottomEnd = 24.dp, bottomStart = 24.dp))
                .verticalScroll(rememberScrollState()),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                modifier =
                    Modifier
                        .statusBarsPadding()
                        .padding(top = 10.dp, end = 16.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ThemeRelatedContent).copy(alpha = 0.1f))
                        .clickable {
                            onClose()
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

        /*Row(modifier = Modifier.fillMaxWidth()) {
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
                    event(JoinPro3Contract.Event.SelectPlan(it))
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
                    event(JoinPro3Contract.Event.SelectPlan(it))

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
                    event(JoinPro3Contract.Event.SelectPlan(it))

                }
            )
        }*/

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
                saveAdditionalText = "",
                planDurationText = SIX_MONTHS_PLAN,
                priceText = "\$9.99",
                selectedPlan = state.selectedPlan,
                trialSelected = state.trialSelected,
                onClick = {
                    event(JoinPro3Contract.Event.SelectPlan(it))
                },
            )
            Spacer(Modifier.height(14.dp))

            PlanItem(
                saveAdditionalText = stringResource(R.string.save_16_8),
                planDurationText = "12",
                priceText = "\$18.99",
                selectedPlan = state.selectedPlan,
                trialSelected = state.trialSelected,
                onClick = {
                    event(JoinPro3Contract.Event.SelectPlan(it))
                },
            )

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

                Column {
                    Text(
                        text = stringResource(R.string.not_sure_enable_free_trial),
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(800),
                                color = colorResource(R.color.ThemeRelatedContent),
                            ),
                    )

                    Text(
                        text = stringResource(R.string._3_days_totally_free_no_charging),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedContent),
                        )
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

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
                paddingValues = PaddingValues(0.dp)
            ) {
                val planId =
                    when (state.selectedPlan) {
                        ONE_MONTH_PLAN -> "monthly_plan_id"
                        SIX_MONTHS_PLAN -> "6_months_plan_id"
                        TWELVE_MONTHS_PLAN -> "12_months_plan_id"
                        LIFETIME_PLAN -> "lifetime_plan_id"
                        else -> null
                    }
                if ((planId == null && state.selectedPlan == null) || state.trialSelected) {
                    event(
                        JoinPro3Contract.Event.TryTrial {
                            onClose()
                        },
                    )
                } else {
                    planId?.let {
                        subscriptionManager?.purchaseSubscription(it)
                        event(JoinPro3Contract.Event.LogBuyClick(it, getProPlace))
                        onClose()
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text =
                    stringResource(
                        R.string.kick_off_your_journey_with_our_amazing_plan_starting_today_for_just_6_99_every_six_months_you_can_enjoy_all_the_benefits_we_offer),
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
                modifier =
                    Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.terms_of_use),
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(24.dp)
                            .clickable {
                                val intent =
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(context.getString(R.string.terms_of_use_url)),
                                    )
                                context.startActivity(intent)
                            }
                            .wrapContentHeight(align = Alignment.CenterVertically),
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.raleway)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            textAlign = TextAlign.Center,
                        ),
                )
                VerticalDivider(
                    thickness = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    modifier = Modifier.height(24.dp),
                )
                Text(
                    text = stringResource(R.string.privacy_policy),
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(24.dp)
                            .clickable {
                                val intent =
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(context.getString(R.string.privacy_policy_url)),
                                    )
                                context.startActivity(intent)
                            }
                            .wrapContentHeight(align = Alignment.CenterVertically),
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.raleway)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            textAlign = TextAlign.Center,
                        ),
                )
                VerticalDivider(
                    thickness = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    modifier = Modifier.height(24.dp),
                )
                Text(
                    text = stringResource(R.string.manage_subscription),
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(24.dp)
                            .clickable { }
                            .wrapContentHeight(align = Alignment.CenterVertically),
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.raleway)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedSecondary),
                            textAlign = TextAlign.Center,
                        ),
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(32.dp))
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
                bodyText =
                    stringResource(
                        R.string.gain_deeper_insights_unlock_premium_features_and_stay_on_top_of_your_water_intake_effortlessly,
                    ),
                backgroundColor = Color(0xFF0591E2),
                headerAdditionalColor = Color.White,
                imageId = R.drawable.elevate_your_hydration_game,
            )
        }
        if (index % 3 == 1) {
            CarouselItem(
                headerText1 = stringResource(R.string.unlock_pro_stay),
                headerText2 = stringResource(R.string.hydrated_like_a_pro),
                bodyText =
                    stringResource(
                        R.string.master_your_daily_water_intake_with_smart_tracking_and_exclusive_insights_tailored_just_for_you,
                    ),
                backgroundColor = Color(0xFFE2A405),
                headerAdditionalColor = Color.White,
                imageId = R.drawable.unlock_pro_stay_hydrated,
            )
        }
        if (index % 3 == 2) {
            CarouselItem(
                headerText1 = stringResource(R.string.stay_on_track_),
                headerText2 = stringResource(R.string.stay_healthy),
                bodyText = stringResource(R.string.let_waterpulse_pro_handle_your_hydration_needs_while_you_focus_on_what_truly_matters),
                backgroundColor = Color(0xFF232323),
                headerAdditionalColor = Color(0xFFFFC055),
                imageId = R.drawable.stay_on_track_stay_healthy,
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
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(343 / 171f)
                .clip(RoundedCornerShape(16.dp))
                .background(color = backgroundColor),
    ) {
        Row(
            modifier =
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(start = 15.dp)
                        .weight(3f),
            ) {
                val annotatedString =
                    buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = 20.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(700),
                                color = Color.White,
                            ),
                        ) {
                            append(headerText1)
                        }
                        withStyle(
                            SpanStyle(
                                fontSize = 20.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(700),
                                color = headerAdditionalColor,
                            ),
                        ) {
                            append(headerText2)
                        }
                    }
                Text(
                    text = annotatedString,
                    style =
                        TextStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(800),
                            color = Color.White,
                        ),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bodyText,
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_light)),
                            fontWeight = FontWeight(600),
                            color = Color.White,
                        ),
                )
            }
            Spacer(Modifier.weight(2f))
        }
        Image(
            painter = painterResource(imageId),
            contentDescription = null,
            modifier =
                Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterEnd),
            contentScale = ContentScale.FillHeight,
        )
    }
}

@Composable
fun PlanItem(
    saveAdditionalText: String,
    planDurationText: String,
    priceText: String,
    selectedPlan: String?,
    trialSelected: Boolean,
    onClick: (String) -> Unit,
) {
    val isSelected = (selectedPlan == planDurationText && !trialSelected)
    Row(
        modifier =
            Modifier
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

        if (saveAdditionalText.isNotEmpty()) {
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
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF87F1FF))
                        .padding(4.dp),
            )
        }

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
