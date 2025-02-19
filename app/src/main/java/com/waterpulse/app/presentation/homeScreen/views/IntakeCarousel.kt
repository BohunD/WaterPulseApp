package com.waterpulse.app.presentation.homeScreen.views

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import kotlinx.coroutines.launch
@Composable
fun IntakeCarousel(waterMeasureName: String, defaultIntake: Int, onSelectIntake: (Int) -> Unit) {
    Log.d("INTAKE_CAROUSEL_DEFAULT", defaultIntake.toString())

    val intakeValues =
        if (waterMeasureName == WaterMeasure.LITERS.name) listOf(150, 250, 350, 500) else
            listOf(5, 10, 12, 15)
    val defaultPage = intakeValues.indexOf(defaultIntake).coerceAtLeast(0)

    val pagerState = rememberPagerState(
        initialPage = defaultPage,
        pageCount = { intakeValues.size }
    )
    val coroutineScope = rememberCoroutineScope()
    val userInteracted = remember { mutableStateOf(false) }
    val previousPage = remember { mutableStateOf(defaultPage) }

    LaunchedEffect(pagerState.currentPage, pagerState.currentPageOffsetFraction) {
        if (pagerState.currentPage != previousPage.value || pagerState.currentPageOffsetFraction != 0f) {
            userInteracted.value = true
        }
        previousPage.value = pagerState.currentPage
    }
    LaunchedEffect(intakeValues) {
        Log.d(
            "DEFAUlT_LAUNCHED",
            "defaultIntake: $defaultIntake, intakeValues.indexOf(defaultIntake): ${intakeValues.indexOf(defaultIntake)}"
        )
        pagerState.animateScrollToPage(intakeValues.indexOf(defaultIntake))
    }


    LaunchedEffect(pagerState.currentPage) {
        Log.d("LAUNCHED_CAROUSEL", "userInteracted.value: ${userInteracted.value}")
        if (userInteracted.value) {
            onSelectIntake(intakeValues[pagerState.currentPage])
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = (LocalConfiguration.current.screenWidthDp * 0.37).dp)
    ) { page ->
        val isSelected = pagerState.currentPage == page

        val fontSize = if (isSelected) 24.sp else 20.sp
        val font = if (isSelected) Font(R.font.nunito_bold) else Font(R.font.nunito)
        val fontColor =
            if (isSelected) colorResource(R.color.white) else colorResource(R.color.NeurtalsAlphaL30)

        Text(
            text = stringResource(
                if (waterMeasureName == WaterMeasure.LITERS.name) R.string.value_ml_lower else R.string.value_oz_lower,
                intakeValues[page].toString()
            ),
            fontSize = fontSize,
            fontFamily = FontFamily(font),
            color = fontColor,
            modifier = Modifier
                .padding(start = 10.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    coroutineScope.launch {
                        userInteracted.value = true
                        pagerState.animateScrollToPage(page)
                    }
                }
        )
    }
}
