package com.hydroguru.app.presentation.statistics.components

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.presentation.statistics.LocalStateComposition
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.abs

@Composable
internal fun LazyRowPager() {
    val state = LocalStateComposition.current

    val context = LocalContext.current

    val listSize = Int.MAX_VALUE

    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var isUserScrolling by remember { mutableStateOf(false) }

    val flingBehavior = rememberSnapFlingBehavior(lazyListState, snapPosition = SnapPosition.Start)

    var previousItemWidthPx by remember { mutableStateOf(0) }

    val referenceData = remember {
        val inputStream = context.resources.openRawResource(R.raw.water_volume_comparisons_real)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        Json.decodeFromString<List<VolumeReference>>(jsonString)
    }

    LaunchedEffect(isUserScrolling) {
        while (true) {
            if (!isUserScrolling) {
                delay(2000)

                val visibleItems = lazyListState.layoutInfo.visibleItemsInfo
                var itemWidthPx = visibleItems.firstOrNull()?.size ?: 0

                if (itemWidthPx == previousItemWidthPx) {
                    itemWidthPx = visibleItems.getOrNull(1)?.size ?: itemWidthPx
                }

                previousItemWidthPx = itemWidthPx

                Log.d("itemWidthPx", itemWidthPx.toString())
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
            contentPadding = PaddingValues(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxWidth()
        ) {

            items(listSize) { index ->
                if(index ==0){
                    Spacer(Modifier.width(18.dp))
                }

                val realIndex = index % 3
                val totalLiters = state.totalIntake / 1000
                val closest = referenceData.minByOrNull { abs(it.liters - totalLiters) }

                val (headerText, bodyText) = when (realIndex) {
                    0 -> {
                        if (closest != null) {
                            closest.icon to closest.title
                        } else {
                            "💧" to "${totalLiters} L"
                        }
                    }

                    1 -> "\uD83E\uDD1F" to
                            stringResource(
                                R.string.statistics_l_per_day,
                                state.averageIntakePerDayLiters
                            )

                    2 -> "\uD83E\uDD79" to
                            "199 mmdf"

                    else -> "" to ""
                }


                PagerItem(
                    modifier = Modifier.padding(end = 12.dp),
                    backgroundColor = when (realIndex) {
                        0 -> Color(0xFF1675FF).copy(alpha = 0.1f)
                        1 -> Color(0xFF60B42C).copy(alpha = 0.2f)
                        else -> Color(0xFFD73159).copy(alpha = 0.1f)
                    },
                    headerText = headerText,
                    bodyText = bodyText,
                    onClick = {
                        if(realIndex == 0 && !closest?.message.isNullOrEmpty())
                            Toast.makeText(context,  closest?.message!!, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
internal fun PagerItem(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    headerText: String,
    bodyText: String,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .background(backgroundColor)
            .padding(12.dp)
    ) {
        Text(text = headerText, fontSize = 24.sp)

        Spacer(Modifier.height(8.dp))

        Text(text = bodyText,
            fontSize = 14.sp,
            color = colorResource(R.color.ThemeRelatedContent),
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight.Bold
        )
    }
}

@Serializable
data class VolumeReference(
    val liters: Int,
    val icon: String,
    val title: String,
    val message: String
)
