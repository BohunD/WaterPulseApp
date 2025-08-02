package com.hydroguru.app.presentation.joinPro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.presentation.common.CustomSwitchButton
import com.hydroguru.app.presentation.joinPro.viewmodel.JoinProViewModel
import com.hydroguru.app.presentation.joinPro.viewmodel.JoinProContract
import com.hydroguru.app.presentation.util.GooglePlayUtils
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.ui.mvi.use
import kotlinx.coroutines.delay

private const val LIFETIME_PLAN = "Lifetime"

private const val SIX_MONTHS_PLAN = "6"

private const val TWELVE_MONTHS_PLAN = "12"

private const val ONE_MONTH_PLAN = "1"

@Composable
fun JoinProScreen(
    getProPlace: GetProPlace,
    onClose: () -> Unit,
    onStart: () -> Unit,
    onCalculateGoal: () -> Unit,
    onLogin: () -> Unit,
    onOnboarding: () -> Unit,
    ) {
    BackHandler(enabled = true) {
        // Do nothing — effectively disables the back button
    }
    val viewModel: JoinProViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val context = LocalContext.current
    val activity = context as? Activity
    val subscriptionManager = remember(activity) { activity?.let { SubscriptionManager(it) } }
    /*LaunchedEffect(subscriptionManager) {
        subscriptionManager?.startBillingConnection {
            Log.d("JoinProScreen", "Billing client ready")
        }
    }*/
    val list =
        listOf(R.drawable.no_annoying_adverting, R.drawable.unlock_pro, R.drawable.stay_on_track)
    val pagerState = rememberPagerState(pageCount = { list.size }, initialPage = 0)
    LaunchedEffect(Unit) {
        Log.d("GET_PRO_PLACE", getProPlace.name)
        event(JoinProContract.Event.LogEnterScreen(getProPlace))
    }
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3000)
            val nextPage = (pagerState.currentPage + 1) % list.size
            pagerState.animateScrollToPage(
                nextPage,
                animationSpec = tween(durationMillis = 1200, easing = LinearOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.BlackGradient2))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(380f)
            ) {
                HorizontalPager(
                    state = pagerState,
                    key = { list[it] },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(bottomEnd = 32.dp, bottomStart = 32.dp)),

                    ) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .align(Alignment.BottomCenter)
                    ) {
                        Image(
                            painter = painterResource(id = list[index]),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter),
                            contentScale = ContentScale.FillWidth,
                        )
                    }
                }
                val statusBarHeight = with(LocalDensity.current) {
                    WindowInsetsCompat.toWindowInsetsCompat(
                        LocalView.current.rootView.rootWindowInsets
                    ).systemWindowInsetTop.toDp()
                }
                Box(modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = statusBarHeight + 10.dp, end = 16.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.NeurtalsAlphaL30))
                    .clickable {
                        onClose()
                    }
                    .padding(2.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cross),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        tint = colorResource(R.color.white)
                    )
                }
                PagerIndicator(
                    modifier = Modifier
                        .padding(bottom = 26.dp)
                        .align(Alignment.BottomCenter),
                    pagerState
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(470f)
                    .clip(RoundedCornerShape(topEnd = 24.dp, topStart = 24.dp))
                    .background(colorResource(R.color.ThemeRelatedMain)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.select_your_plan),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.padding(top = 38.dp)
                )
                Spacer(Modifier.weight(16f))

                Row(modifier = Modifier.padding(horizontal = 25.dp)) {
                    PlanItem(
                        modifier = Modifier.weight(1f),
                        bottomAdditionalText = "",
                        topAdditionalText = "",
                        topAdditionalContainerColor = Color.Transparent,
                        planDurationText = ONE_MONTH_PLAN,
                        middleText = "month",
                        middleTextCrossed = false,
                        priceText = "\$1.99",
                        selectedPlan = state.selectedPlan,
                        trialSelected = state.trialSelected,
                        onClick = { event(JoinProContract.Event.SelectPlan(it)) }
                    )
                    Spacer(Modifier.width(10.dp))
                    PlanItem(
                        modifier = Modifier.weight(1f),
                        bottomAdditionalText = "Best Offer",
                        topAdditionalText = "Save 16.8%",
                        topAdditionalContainerColor = colorResource(R.color.AccentsO100),
                        planDurationText = SIX_MONTHS_PLAN,
                        middleText = "months",
                        middleTextCrossed = false,
                        priceText = "\$9.99",
                        selectedPlan = state.selectedPlan,
                        trialSelected = state.trialSelected,
                        onClick = { event(JoinProContract.Event.SelectPlan(it)) }
                    )
                    Spacer(Modifier.width(10.dp))
                    PlanItem(
                        modifier = Modifier.weight(1f),
                        bottomAdditionalText = "",
                        topAdditionalText = "Save 32.8%",
                        topAdditionalContainerColor = colorResource(R.color.AccentsV100),
                        planDurationText = LIFETIME_PLAN,
                        middleText = "\$39.99",
                        middleTextCrossed = true,
                        priceText = "\$29.99",
                        selectedPlan = state.selectedPlan,
                        trialSelected = state.trialSelected,
                        onClick = { event(JoinProContract.Event.SelectPlan(it)) }
                    )
                }
                EnableTrialToggle(state.trialSelected) { event(JoinProContract.Event.SelectTrial(it)) }
                Spacer(Modifier.weight(16f))
                StartButton(
                    selectedPlan = state.selectedPlan,
                    trialSelected = state.trialSelected
                ) {
                    val planId = when (state.selectedPlan) {
                        ONE_MONTH_PLAN -> "monthly_plan_id"
                        SIX_MONTHS_PLAN -> "6_months_plan_id"
                        LIFETIME_PLAN -> "pro_lifetime"
                        else -> null
                    }
                    if ((planId == null && state.selectedPlan == null) || state.trialSelected) {
                        event(JoinProContract.Event.TryTrial {
                            onClose()
                        })
                    } else {
                        /*planId?.let {
                            subscriptionManager?.purchaseSubscription(it)
                            event(JoinProContract.Event.LogBuyClick(it, getProPlace))
                            onClose()
                        }*/
                    }
                }

                Spacer(Modifier.weight(12f))

                Text(
                    text = state.cancelAnyTimeText,
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.raleway)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    )
                )
                Spacer(Modifier.weight(28f))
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
                            .clickable { GooglePlayUtils.openGooglePlaySubscriptions(context)}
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
                Spacer(Modifier.height(bottomBarHeight))
                Spacer(Modifier.weight(10f))
            }

        }
        Column(Modifier.align(Alignment.Center)) {
            Spacer(Modifier.weight(370f))
            Box(
                Modifier
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                colorResource(R.color.YellowGradientStart).copy(alpha = 0.4f),
                                Color.Transparent,

                                )
                        )
                    )
                    .padding(15.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pro_label_with_crown),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .scale(1.5f)
                        .width(140.dp)

                )
            }
            Spacer(Modifier.weight(470f))
        }
    }
}

@Composable
private fun EnableTrialToggle(
    isChecked: Boolean,
    onClick: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .shadow(
                shape = RoundedCornerShape(300.dp),
                elevation = 8.dp,
                spotColor = Color.Gray,
                ambientColor = Color.Gray
            )
            .fillMaxWidth()

            .clip(RoundedCornerShape(300.dp))

            .border(
                width = 1.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = RoundedCornerShape(size = 300.dp)
            )
            .background(colorResource(R.color.ThemeRelatedMain))
            .clickable { onClick(!isChecked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.not_sure_enable_free_trial),
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(if (isChecked) R.color.PrimaryColorPrimary else R.color.ThemeRelatedContent),
            )
        )
        Spacer(Modifier.weight(1f))
        CustomSwitchButton(modifier = Modifier
            .padding(1.dp)
            .width(57.dp)
            .height(28.dp),
            onText = "",
            offText = "",
            isChecked = isChecked,
            onCheckedChange = { onClick(it) })
    }
}

@Composable
fun Modifier.shimmerEffect(): Modifier {
    val infiniteTransition = rememberInfiniteTransition(label = "Shimmer Effect")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -200f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                -200f at 0
                800f at 1000
                1200f at 2000
                -200f at 3000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "Shimmer Offset"
    )
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                0f at 0
                0.2f at 200
                0.2f at 1000
                0.1f at 1300
                0f at 1700
                0f at 2000
                0f at 3000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "Shimmer Alpha"
    )
    return this.drawBehind {
        val brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color.Transparent,
                Color.White.copy(alpha = shimmerAlpha),
                Color.White.copy(alpha = shimmerAlpha),
                Color.Transparent,
            ),
            start = Offset(shimmerOffset, 0f),
            end = Offset(shimmerOffset + 150f, size.height)
        )
        drawRect(brush = brush, size = size)
    }
}

@Composable
fun StartButton(selectedPlan: String?, trialSelected: Boolean, paddingValues: PaddingValues = PaddingValues(horizontal = 24.dp), onClick: () -> Unit) {

    val annotatedString = if (selectedPlan == LIFETIME_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string.lifetime_plan))
            }

        }
    } else if (selectedPlan == ONE_MONTH_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string._1_month))
            }

        }
    } else if (selectedPlan == SIX_MONTHS_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string._6_months))
            }

        }
    } else if (selectedPlan == TWELVE_MONTHS_PLAN && !trialSelected) {
        buildAnnotatedString {
            append(stringResource(R.string.continue_with))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string._12_months))
            }

        }
    } else {
        buildAnnotatedString {
            append(stringResource(R.string.start_3_days))

            withStyle(
                style = SpanStyle(
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = Color.White,
                )
            ) {
                append(stringResource(R.string.free))
            }
            append(stringResource(R.string.trial))

        }
    }

    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(
                colorResource(R.color.PrimaryColorPrimary)
            )
            .clickable {
                onClick()
            }
            .shimmerEffect()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = annotatedString,
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(300),
                color = Color.White,
            )
        )

    }
}


@Composable
private fun PlanItem(
    modifier: Modifier,
    bottomAdditionalText: String,
    topAdditionalText: String,
    topAdditionalContainerColor: Color,
    planDurationText: String,
    middleText: String,
    middleTextCrossed: Boolean,
    priceText: String,
    selectedPlan: String?,
    trialSelected: Boolean,
    onClick: (String) -> Unit,
) {
    val isSelected = (selectedPlan == planDurationText && !trialSelected)
    Box(modifier = modifier) {
        val bestOfferGradientColors = if (bottomAdditionalText.isNotEmpty())
            listOf(
                colorResource(R.color.NavBarGradient1),
                colorResource(R.color.NavBarGradient2),
                colorResource(R.color.NavBarGradient2),
            ) else listOf(
            colorResource(R.color.transparent),
            colorResource(R.color.transparent)
        )

        Text(
            text = topAdditionalText,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = Color.White,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(topAdditionalContainerColor)
                .padding(top = 4.dp, bottom = 60.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp)
                .aspectRatio(107f / 125f)
                .border(
                    shape = RoundedCornerShape(12.dp),
                    width = 2.dp,
                    color = if (isSelected) colorResource(R.color.PrimaryColorPrimary) else {
                        if (bottomAdditionalText.isEmpty()) colorResource(R.color.ThemeRelatedLines) else colorResource(
                            R.color.ThemeRelatedContent
                        )
                    }
                )
                .clip(RoundedCornerShape(12.dp))
                .background(colorResource(R.color.ThemeRelatedMain))
                .clickable {
                    onClick(planDurationText)
                }
                .then(
                    if (isSelected)
                        Modifier.gradientBackground(
                            colors = listOf(
                                colorResource(R.color.PrimaryColorPrimary).copy(alpha = 0.25f),
                                colorResource(R.color.ThemeRelatedMain)
                            ), angle = 270f
                        )
                    else
                        Modifier
                )
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = planDurationText,
                style = TextStyle(
                    fontSize = if (planDurationText.length > 2) 20.sp else 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(Modifier.height(8.dp))
            if (middleTextCrossed) {
                Text(
                    text = middleText,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textDecoration = TextDecoration.LineThrough,
                    )
                )
            } else {
                Text(
                    text = middleText,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = priceText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )
        }

        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_checkmark),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 28.dp, end = 6.dp)
                    .size(24.dp)
            )
        }
        Text(
            text = bottomAdditionalText,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = if (bottomAdditionalText.isNotEmpty()) Color(0xFFFFFFFF) else Color.Transparent,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)

                .clip(RoundedCornerShape(12.dp))
                .then(
                    if (bottomAdditionalText.isNotEmpty()) {
                        Modifier.border(
                            width = 1.dp,
                            shape = RoundedCornerShape(12.dp),
                            color = colorResource(R.color.NavBarGradient1).copy(alpha = 0.8f)
                        )
                    } else
                        Modifier
                )
                .gradientBackground(bestOfferGradientColors, 270f)
                .padding(horizontal = 8.dp, vertical = 4.dp)

        )

    }

}


@Composable
fun PagerIndicator(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
) {
    val listState = rememberLazyListState()

    val indicatorWidth = 6.dp
    val indicatorHeight = 6.dp

    val activeColor = colorResource(id = R.color.white)
    val defaultColor = colorResource(id = R.color.white).copy(alpha = 0.2f)
    val indicatorShape: Shape = CircleShape
    val spaceBetweenIndicators: Dp = 8.dp
    val widthInPx = with(LocalDensity.current) { indicatorWidth.toPx() }

    val currentItem by remember {
        derivedStateOf {
            pagerState.currentPage
        }
    }
    val itemCount = pagerState.pageCount
    LaunchedEffect(key1 = currentItem) {
        val viewportSize = listState.layoutInfo.viewportSize
        listState.animateScrollToItem(
            currentItem,
            (widthInPx / 2 - viewportSize.width / 2).toInt(),
        )
    }

    LazyRow(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(vertical = spaceBetweenIndicators),
        horizontalArrangement = Arrangement.spacedBy(spaceBetweenIndicators),
        verticalAlignment = Alignment.CenterVertically,
        userScrollEnabled = false,
    ) {
        indicatorItems(
            itemCount,
            currentItem,
            indicatorShape,
            activeColor,
            defaultColor,
            indicatorWidth,
            indicatorHeight,
        )
    }

}

private fun LazyListScope.indicatorItems(
    itemCount: Int,
    currentItem: Int,
    indicatorShape: Shape,
    activeColor: Color,
    defaultColor: Color,
    indicatorWidth: Dp,
    indicatorHeight: Dp,
) {
    items(itemCount) { index ->
        val isSelected = (index == currentItem)
        val scale = 1f
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(indicatorShape)
                .width(indicatorWidth)
                .height(indicatorHeight)
                .background(
                    if (isSelected) activeColor else defaultColor,
                    indicatorShape,
                ),
        )
    }
}

