package com.hydroguru.app.presentation.onboarding_2.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun PagerItem(
    modifier: Modifier = Modifier,
    iconId: Int,
    backgroundColor: Color,
    headerText: String,
    bodyText: String,
) {
    Box(modifier = modifier.wrapContentHeight()) {
        Icon(
            painter = painterResource(iconId),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = Color.Unspecified
        )
        Column(
            modifier = Modifier
                .padding(start = 16.dp, top = 18.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(color = backgroundColor)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .width(260.dp)
        ) {
            Spacer(Modifier.height(40.dp))

            Text(
                text = headerText, color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontSize = 24.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = bodyText, color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun LazyRowPager() {
    val listSize = Int.MAX_VALUE

    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var isUserScrolling by remember { mutableStateOf(false) }

    val flingBehavior = rememberSnapFlingBehavior(lazyListState, snapPosition = SnapPosition.Start)

    LaunchedEffect(isUserScrolling) {
        while (true) {
            if (!isUserScrolling) {
                delay(2000)

                val itemWidthPx = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0
                val spacingPx = 0

                scope.launch {
                    lazyListState.animateScrollBy(
                        value = (itemWidthPx + spacingPx).toFloat(),
                        animationSpec = tween(durationMillis = 800)
                    )
                }
            } else {
                delay(100)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    isUserScrolling = true
                    tryAwaitRelease()
                    isUserScrolling = false
                })
            }
    ) {
        LazyRow(
            state = lazyListState,
            contentPadding = PaddingValues(end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxWidth()
        ) {
            items(listSize) { index ->
                val realIndex = index % 3

                val (headerText, bodyText) = when (realIndex) {
                    0 -> stringResource(R.string.onboarding_card_1_title) to
                            stringResource(R.string.onboarding_card_1_details)

                    1 -> stringResource(R.string.onboarding_card_2_title) to
                            stringResource(R.string.onboarding_card_2_details)

                    2 -> stringResource(R.string.onboarding_card_3_title) to
                            stringResource(R.string.onboarding_card_3_details)

                    else -> "" to ""
                }


                PagerItem(
                    modifier = Modifier,
                    iconId = when (realIndex) {
                        0 -> R.drawable.ic_drop_pager_onboarding
                        1 -> R.drawable.ic_chart_pager_onboarding
                        else -> R.drawable.ic_heart_pager_onboarding
                    },
                    backgroundColor = when (realIndex) {
                        0 -> Color(0xFF1675FF).copy(alpha = 0.1f)
                        1 -> Color(0xFF60B42C).copy(alpha = 0.2f)
                        else -> Color(0xFFD73159).copy(alpha = 0.1f)
                    },
                    headerText = headerText,
                    bodyText = bodyText
                )
            }
        }
    }
}