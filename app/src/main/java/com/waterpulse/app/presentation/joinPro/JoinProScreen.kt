package com.waterpulse.app.presentation.joinPro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.presentation.joinPro.viewmodel.JoinProContract
import com.waterpulse.app.presentation.joinPro.viewmodel.JoinProViewModel
import com.waterpulse.app.presentation.onboarding.ONBOARDING_ROUTE
import com.waterpulse.app.presentation.registration.enterWeight.ENTER_WEIGHT_ROUTE
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val featuresList = listOf(
        Pair(
            R.drawable.ic_no_annoying_adverting,
            stringResource(R.string.no_annoying_adverting)
        ),
        Pair(
            R.drawable.ic_custom_messages,
            stringResource(R.string.custom_messages)
        ),
        Pair(
            R.drawable.ic_daily_suggestions,
            stringResource(R.string.daily_suggestions)
        ),
        Pair(
            R.drawable.ic_instant_statistics,
            stringResource(R.string.instant_statistics)
        ),
        Pair(
            R.drawable.ic_custom_sounds,
            stringResource(R.string.custom_sounds)
        ),
        Pair(
            R.drawable.ic_notification_input,
            stringResource(R.string.add_from_messages)
        )
    )
    LaunchedEffect(subscriptionManager) {
        subscriptionManager?.startBillingConnection {
            Log.d("JoinProScreen", "Billing client ready")
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBG)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(bottomEnd = 24.dp, bottomStart = 24.dp)),
            painter = painterResource(R.drawable.join_pro_gradient),
            contentDescription = null,
            contentScale = ContentScale.FillBounds

        )
        Spacer(modifier = Modifier.weight(3f))
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(10f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = statusBarHeight)
        ) {
            Box(
                modifier = Modifier
                    .padding(end = 20.dp)
                    .align(Alignment.TopEnd)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.NeurtalsAlphaL30))
                    .clickable {
                        when (previousRoute) {
                            ONBOARDING_ROUTE -> onOnboarding()
                            else -> onClose()
                        }

                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_dismiss), contentDescription = "close",
                    tint = Color.White, modifier = Modifier
                        .size(20.dp)
                )
            }
        }
        Spacer(Modifier.weight(4f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.join),
                style = TextStyle(
                    fontSize = 40.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.white),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .gradientBackground(
                        listOf(
                            colorResource(R.color.YellowGradientEnd),
                            colorResource(R.color.YellowGradientStart),
                        ), angle = 180f
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_crown), tint = Color.Unspecified,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.pro_lower),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                    )
                )
            }
        }
        Spacer(Modifier.weight(45f))
        AutoScrollingLazyRow(featuresList)
        Spacer(modifier = Modifier.weight(19f))
        Text(
            text = stringResource(R.string.select_your_plan),
            style = TextStyle(
                fontSize = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.weight(16f))
        PlanItem(
            header = stringResource(R.string.monthly),
            mainText = stringResource(R.string._2_99),
            mainTextSecond = stringResource(R.string.month),
            mainTextSecondSize = 16.sp,
            secondaryText = stringResource(R.string.renews_monthly_cancel_anytime),
        ) {
            subscriptionManager?.purchaseSubscription("monthly_plan_id")
        }
        Spacer(modifier = Modifier.weight(8f))
        PlanItem(
            header = stringResource(R.string._6_months),
            headerLabel = stringResource(R.string.save_44),
            mainText = stringResource(R.string._9_99),
            mainTextSecond = stringResource(R.string._6_month),
            mainTextSecondSize = 16.sp,
            secondaryText = stringResource(R.string._1_66_per_months_cancel_anytime),
        ) {
            subscriptionManager?.purchaseSubscription("6_months_plan_id")
        }
        Spacer(modifier = Modifier.weight(8f))
        PlanItem(
            header = stringResource(R.string.lifetime),
            mainText = stringResource(R.string._29_99),
            mainTextSecond = stringResource(R.string._59_99),
            isMainTextSecondCrossed = true,
            mainTextSecondSize = 14.sp,
            secondaryText = stringResource(R.string.one_time_payment),
        ) {
            subscriptionManager?.purchaseSubscription("lifetime_plan_id")
        }
        Spacer(Modifier.weight(22f))
        if(state.isTrialAvailable) {
            var goToNextScreen by remember { mutableStateOf(false) }
            if(goToNextScreen) {
                when (previousRoute) {
                    ONBOARDING_ROUTE -> onLogin()
                    ENTER_WEIGHT_ROUTE -> onCalculateGoal()
                    else -> onStart()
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
                        event(JoinProContract.Event.TryTrial {
                            goToNextScreen = true
                        })
                    }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row() {
                    Text(
                        text = stringResource(R.string.start_3_days),
                        style = TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(400),
                            color = Color.White,
                        )
                    )
                    Text(
                        text = stringResource(R.string.free),
                        style = TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = Color.White,
                        )
                    )
                    Text(
                        text = stringResource(R.string.trial),
                        style = TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(400),
                            color = Color.White,
                        )
                    )


                }

            }
        }

        Spacer(Modifier.weight(16f))
        Text(
            text = stringResource(R.string.then_2_99_per_month_cancel_anytime),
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
        Spacer(Modifier.weight(19f))
        Spacer(Modifier.height(bottomBarHeight))
    }
}


@Composable
fun PlanItem(
    header: String,
    headerLabel: String = "",
    mainText: String,
    mainTextSecond: String,
    mainTextSecondSize: TextUnit,
    isMainTextSecondCrossed: Boolean = false,
    secondaryText: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                colorResource(R.color.ThemeRelatedMain)
            )
            .clickable { onClick() }
            .padding(start = 16.dp, end = 41.dp, top = 16.dp, bottom = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = header,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            if (headerLabel.isNotEmpty()) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(27.dp))
                        .background(colorResource(R.color.PrimaryColorPrimary))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = headerLabel,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.raleway)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.white)
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(
                text = mainText,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontFamily = FontFamily(Font(R.font.roboto)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = mainTextSecond,
                modifier = Modifier.padding(2.dp),
                style = TextStyle(
                    fontSize = mainTextSecondSize,
                    fontFamily = FontFamily(Font(R.font.roboto)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textDecoration = if (isMainTextSecondCrossed) TextDecoration.LineThrough else TextDecoration.None,
                )
            )
            Spacer(Modifier.weight(1f))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_settings),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .size(24.dp)
                    .rotate(180f)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = secondaryText,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedSecondary),
            )
        )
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

