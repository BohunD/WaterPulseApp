package com.hydroguru.app.presentation.homeScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.gradientBackground
import kotlinx.coroutines.launch

@Composable
fun IntakeCarousel(waterMeasure: WaterMeasure, defaultIntake: Int, onSelectIntake: (Int) -> Unit, onAddIntake: () -> Unit) {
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

    Column(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .border(
                shape = RoundedCornerShape(32.dp),
                color = colorResource(R.color.ThemeRelatedLines),
                width = 1.dp
            )
            .padding(top = 20.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.intake_carousel_add_water) + "(" + stringResource(
                waterMeasure.suffixLowercaseId
            ) + ")",
            fontSize = 14.sp,
            color = colorResource(R.color.StaticSecondary),
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight.W600
        )

        Spacer(Modifier.height(24.dp))
        Box(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth(),
                    pageSpacing = 0.dp,
                    contentPadding = PaddingValues(horizontal = (LocalConfiguration.current.screenWidthDp * 0.37).dp),
                ) { page ->
                    val isSelected = pagerState.currentPage == page

                    val fontSize = if (isSelected) {
                        if (screenWidthDp > 410) 32.sp else 28.sp
                    } else {
                        if (screenWidthDp > 410) 20.sp else 16.sp
                    }
                    val font = Font(R.font.nunito)
                    val fontWeight = FontWeight.W700
                    val fontColor =
                        if (isSelected) colorResource(R.color.ThemeRelatedContent) else colorResource(
                            R.color.StaticSecondary
                        )


                    Text(
                        text = (if (waterMeasure == WaterMeasure.LITERS) intakeValues[page].toString() else UnitConverter.millilitersToOunces(
                            intakeValues[page]
                        )).toString(),
                        maxLines = 1,
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        fontFamily = FontFamily(font),
                        color = fontColor,
                        textAlign = if (isSelected) TextAlign.Center else TextAlign.Center,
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

                Spacer(Modifier.height(16.dp))

                Image(
                    painter = painterResource(R.drawable.ic_intake_ruler),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )


            }
            Box(
                modifier = Modifier.matchParentSize().gradientBackground(
                    angle = 0f,
                    colors = listOf(
                        colorResource(R.color.ThemeRelatedMain).copy(alpha = 0.8f),
                        colorResource(R.color.ThemeRelatedMain).copy(alpha = 0.6f),
                        Color.Transparent,
                        Color.Transparent,
                        Color.Transparent,
                        Color.Transparent,
                        colorResource(R.color.ThemeRelatedMain).copy(alpha = 0.6f),
                        colorResource(R.color.ThemeRelatedMain).copy(alpha = 0.8f),
                    )
                )
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .fillMaxWidth()
                .clip(CircleShape)
                .clickable(onClick = onAddIntake)
                .background(color = colorResource(R.color.PrimaryColorPrimary))
                .padding(vertical = 24.dp),
                text = stringResource (R.string.home_intake_plus_drink_btn) + "$defaultIntake " + stringResource(
                waterMeasure.suffixLowercaseId
            ),
            textAlign = TextAlign.Center,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontSize = 16.sp,
            color = colorResource(R.color.white),
            fontWeight = FontWeight.W600
        )
    }

}

@Preview
@Composable
private fun IntakeCarouselPreview() {
    Column(
        Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedMain)),
        verticalArrangement = Arrangement.Center
    ) {
        IntakeCarousel(
            waterMeasure = WaterMeasure.LITERS,
            defaultIntake = 150,
            onSelectIntake = {},
            onAddIntake = {}
            )

    }
}