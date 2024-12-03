package com.waterpulse.app.presentation.onboarding.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.waterpulse.app.R

@Composable
fun PagerIndicator(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
) {
    val listState = rememberLazyListState()

    val indicatorWidth = 10.dp
    val indicatorHeight = 4.dp

    val activeColor = colorResource(id = R.color.PrimaryColorPrimary)
    val defaultColor = colorResource(id = R.color.PrimaryColorPrimaryBG)
    val indicatorShape: Shape = RoundedCornerShape(10.dp)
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

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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