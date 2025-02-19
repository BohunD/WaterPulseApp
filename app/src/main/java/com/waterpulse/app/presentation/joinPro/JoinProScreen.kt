package com.waterpulse.app.presentation.joinPro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.presentation.joinPro.viewmodel.JoinProContract
import com.waterpulse.app.presentation.joinPro.viewmodel.JoinProViewModel
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LIFETIME_PLAN = "Lifetime"

private const val SIX_MONTHS_PLAN = "6"

private const val ONE_MONTH_PLAN = "1"

@Composable
fun JoinProScreen(
    previousRoute: String,
    onClose: () -> Unit,
    onStart: () -> Unit,
    onCalculateGoal: () -> Unit,
    onLogin: () -> Unit,
    onOnboarding: () -> Unit,

    ) {
    val viewModel: JoinProViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val context = LocalContext.current
    val activity = context as? Activity
    val subscriptionManager = remember(activity) { activity?.let { SubscriptionManager(it) } }
    LaunchedEffect(subscriptionManager) {
        subscriptionManager?.startBillingConnection {
            Log.d("JoinProScreen", "Billing client ready")
        }
    }
    val list = listOf(R.drawable.no_annoying_adverting, R.drawable.unlock_pro, R.drawable.stay_on_track)
    val pagerState = rememberPagerState(pageCount = { list.size }, initialPage = 0)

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
                        .clip(RoundedCornerShape(bottomEnd = 32.dp, bottomStart = 32.dp))
                        ,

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
                Spacer(Modifier.weight(32f))

                Row(modifier = Modifier.padding(horizontal = 25.dp)) {
                    PlanItem(
                        modifier = Modifier.weight(1f),
                        topAdditionalText = "",
                        bottomAdditionalText = "",
                        bottomAdditionalContainerColor = Color.Transparent,
                        planDurationText = ONE_MONTH_PLAN,
                        middleText = "month",
                        middleTextCrossed = false,
                        priceText = "\$1.99",
                        selectedPlan = state.selectedPlan,
                        onClick = { event(JoinProContract.Event.SelectPlan(it)) }
                    )
                    Spacer(Modifier.width(10.dp))
                    PlanItem(
                        modifier = Modifier.weight(1f),
                        topAdditionalText = "Best Offer",
                        bottomAdditionalText = "Save 16.8%",
                        bottomAdditionalContainerColor = colorResource(R.color.AccentsO100),
                        planDurationText = SIX_MONTHS_PLAN,
                        middleText = "months",
                        middleTextCrossed = false,
                        priceText = "\$9.99",
                        selectedPlan = state.selectedPlan,
                        onClick = { event(JoinProContract.Event.SelectPlan(it)) }
                    )
                    Spacer(Modifier.width(10.dp))
                    PlanItem(
                        modifier = Modifier.weight(1f),
                        topAdditionalText = "",
                        bottomAdditionalText = "Save 32.8%",
                        bottomAdditionalContainerColor = colorResource(R.color.AccentsV100),
                        planDurationText = LIFETIME_PLAN,
                        middleText = "\$39.99",
                        middleTextCrossed = true,
                        priceText = "\$29.99",
                        selectedPlan = state.selectedPlan,
                        onClick = { event(JoinProContract.Event.SelectPlan(it)) }
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Spacer(Modifier.weight(32f))
                StartButton(selectedPlan = state.selectedPlan) {
                    val planId = when (state.selectedPlan) {
                        ONE_MONTH_PLAN -> "monthly_plan_id"
                        SIX_MONTHS_PLAN -> "6_months_plan_id"
                        LIFETIME_PLAN -> "lifetime_plan_id"
                        else -> null
                    }
                    if(planId == null && state.selectedPlan == null){
                        event(JoinProContract.Event.TryTrial{
                            onClose()
                        })
                    }else {
                        planId?.let {
                            subscriptionManager?.purchaseSubscription(it)
                            onClose()
                        }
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
private fun StartButton(selectedPlan: String?, onClick: () -> Unit) {

    val annotatedString = when (selectedPlan) {
        LIFETIME_PLAN -> {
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
        }

        ONE_MONTH_PLAN -> {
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
        }

        SIX_MONTHS_PLAN -> {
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
        }

        else -> {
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
    }
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(
                colorResource(R.color.PrimaryColorPrimary)
            )
            .clickable {
                onClick()
            }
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
fun PlanItem(
    modifier: Modifier,
    topAdditionalText: String,
    bottomAdditionalText: String,
    bottomAdditionalContainerColor: Color,
    planDurationText: String,
    middleText: String,
    middleTextCrossed: Boolean,
    priceText: String,
    selectedPlan: String?,
    onClick: (String) -> Unit,
) {
    val isSelected = selectedPlan == planDurationText
    Box(modifier = modifier) {
        val bestOfferGradientColors = if (topAdditionalText.isNotEmpty())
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
                color = if (topAdditionalText.isNotEmpty()) Color(0xFFFFFFFF) else Color.Transparent,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .then(
                    if (topAdditionalText.isNotEmpty()) {
                        Modifier.border(
                            width = 1.dp,
                            shape = RoundedCornerShape(12.dp),
                            color = colorResource(R.color.NavBarGradient1).copy(alpha = 0.8f)
                        )
                    } else
                        Modifier
                )
                .gradientBackground(bestOfferGradientColors, 270f)
                .padding(top = 4.dp, bottom = 20.dp)
        )
        Text(
            text = bottomAdditionalText,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = Color.White,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(bottomAdditionalContainerColor)
                .padding(bottom = 4.dp, top = 60.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp)
                .aspectRatio(107f / 125f)
                .border(
                    shape = RoundedCornerShape(12.dp),
                    width = 2.dp,
                    color = if (isSelected) colorResource(R.color.PrimaryColorPrimary) else colorResource(
                        R.color.ThemeRelatedLines
                    )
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

    }

}

@Composable
fun BenefitItem(iconId: Int, text: String) {
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 181.dp)
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.ThemeRelatedMain))
            .padding(top = 14.dp, bottom = 14.dp, start = 16.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconId), contentDescription = null,
            modifier = Modifier.size(40.dp), tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
    }
}

@Composable
fun AutoScrollingLazyRow(featuresList: List<Pair<Int, String>>) {
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var isUserScrolling by remember { mutableStateOf(false) }

    LaunchedEffect(isUserScrolling) {
        while (!isUserScrolling) {
            coroutineScope.launch {
                lazyListState.scrollBy(2f)
            }
            delay(16L)
        }
    }

    LazyRow(
        state = lazyListState,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { isUserScrolling = true },
                    onDragEnd = { isUserScrolling = false },
                    onDragCancel = {},
                    onHorizontalDrag = { _, _ -> }
                )
            }
    ) {
        item { Spacer(modifier = Modifier.width(3.dp)) }
        items(Int.MAX_VALUE / 2) {
            BenefitItem(
                featuresList[it % featuresList.size].first,
                featuresList[it % featuresList.size].second
            )
        }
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
        modifier = modifier
            .padding(start = 12.dp),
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

@Preview
@Composable
fun JoinProScreenPrev() {
    JoinProScreen("", {}, {}, {}, {}) { }
}