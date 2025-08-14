package com.hydroguru.app.presentation.homeScreen.views

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.util.UnitConverter
import kotlinx.coroutines.launch

@Composable
fun IntakeCarousel(waterMeasureName: String, defaultIntake: Int, onSelectIntake: (Int) -> Unit) {
    val intakeValues = listOf(150, 250, 350, 500)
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
        pagerState.animateScrollToPage(intakeValues.indexOf(defaultIntake))
    }


    LaunchedEffect(pagerState.currentPage) {
        if (userInteracted.value) {
            onSelectIntake(intakeValues[pagerState.currentPage])
        }
    }
    val screenWidthDp = LocalConfiguration.current.screenWidthDp

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth(),
        pageSpacing = 0.dp,
        contentPadding = PaddingValues(horizontal = (LocalConfiguration.current.screenWidthDp * 0.33).dp),
         ) { page ->
        val isSelected = pagerState.currentPage == page

        val fontSize = if (isSelected){ if(screenWidthDp> 410) 40.sp else 34.sp} else {if(screenWidthDp> 410) 20.sp else 16.sp}
        val font = Font(if (isSelected) R.font.nunito_bold else R.font.nunito)
        val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.W500
        val fontColor =
            if (isSelected) colorResource(R.color.ThemeRelatedContent) else colorResource(R.color.StaticSecondary)

        Text(
            text = stringResource(
                if (waterMeasureName == WaterMeasure.LITERS.name) R.string.value_ml_lower else R.string.value_oz_lower,
                if (waterMeasureName == WaterMeasure.LITERS.name) intakeValues[page].toString() else UnitConverter.millilitersToOunces(intakeValues[page])
            ),
            maxLines = 1,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = FontFamily(font),
            color = fontColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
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
