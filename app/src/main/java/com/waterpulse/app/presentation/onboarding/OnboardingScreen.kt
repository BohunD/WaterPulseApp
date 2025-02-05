package com.waterpulse.app.presentation.onboarding

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import com.waterpulse.app.R
import com.waterpulse.app.presentation.mainActivity.MainActivityViewModel
import com.waterpulse.app.presentation.onboarding.util.Constants
import com.waterpulse.app.presentation.onboarding.util.OnboardingPagerItem
import com.waterpulse.app.presentation.onboarding.views.PagerIndicator
import kotlin.math.abs

@Composable
fun OnboardingScreen(
    pageIndex: Int,
    mainActivityViewModel: MainActivityViewModel,
    onGetPro: () -> Unit, onSkip: () -> Unit,
) {

    val context = LocalContext.current
    val activity = context as Activity
    val list = Constants.getOnboardingItems(context)

    val interstitialLoaded by mainActivityViewModel.isInterstitialLoaded.collectAsState()
    if (pageIndex == 0) {
        OnboardingContent(pageIndex, list, onGetPro, onSkip = {
            /*if (interstitialLoaded) {
                mainActivityViewModel.showInterstitialAd(activity) {
                    onSkip()
                }
            } else {*/
            onSkip()
            // }
        })

    } else {
        OnboardingContent(pageIndex, list, onGetPro, onSkip = {
            onSkip()
        })
    }
}

@Composable
fun OnboardingContent(
    pageIndex: Int,
    list: List<OnboardingPagerItem>,
    onGetPro: () -> Unit,
    onSkip: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { list.size }, initialPage = pageIndex)
    var currentIndex by remember { mutableIntStateOf(0) }
    var nextClicked by remember { mutableIntStateOf(0) }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val configuration = LocalContext.current.resources.configuration
    val screenWidthPx = with(LocalDensity.current) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(LocalDensity.current) { configuration.screenHeightDp.dp.toPx() }
    val averageDimensionPx = (screenWidthPx + screenHeightPx) / 2
    val headerFontSize = (averageDimensionPx * 0.052).toSp()
    val bodyFontSize = (averageDimensionPx * 0.026).toSp()
    val buttonFontSize = (averageDimensionPx * 0.026 * 18 / 16).toSp()
    val buttonHeight = with(LocalDensity.current) {
        (screenHeightPx * 0.07).toInt().toDp()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(colorResource(R.color.MainBG))
            .padding(top = statusBarHeight + 26.dp)
        //.verticalScroll(rememberScrollState()),

    ) {
        LaunchedEffect(pagerState.currentPage) {
            currentIndex = pagerState.currentPage
        }
        Column(modifier = Modifier) {
            OnboardingPager(pagerState, list)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier) {
            OnboardingText(pagerState, list, currentIndex, headerFontSize, bodyFontSize)
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .background(Color.Black)
            )
            OnboardingButtonsBox(
                buttonHeight,
                currentIndex,
                list,
                buttonFontSize,
                onNextClicked = { nextClicked += 1 },
                onSkip, //TODO TEST VERSION
                onSkip
            )
            Spacer(Modifier.height(bottomBarHeight))

        }
        Spacer(modifier = Modifier.height(20.dp))

        LaunchedEffect(nextClicked) {
            if (nextClicked != 0)
                pagerState.animateScrollToPage(currentIndex + 1)
        }
    }
}

@Composable
private fun OnboardingText(
    pagerState: PagerState,
    list: List<OnboardingPagerItem>,
    currentIndex: Int,
    headerFontSize: TextUnit,
    bodyFontSize: TextUnit,
) {

    Column(
        Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
    ) {
        PagerIndicator(
            pagerState = pagerState,
        )
        Text(
            text = list[currentIndex].headerText,
            fontSize = headerFontSize,
            lineHeight = headerFontSize * 1.1,
            color = colorResource(R.color.ThemeRelatedContent),
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            fontWeight = FontWeight(900),
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            text = list[currentIndex].bodyText,
            color = colorResource(R.color.ThemeRelatedContent),
            fontSize = bodyFontSize,
            lineHeight = bodyFontSize * 1.5,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(600),
            style = TextStyle(hyphens = Hyphens.Auto)
        )
    }
}

@Composable
fun Double.toSp(): TextUnit = (this / LocalDensity.current.density).sp


@Composable
private fun OnboardingPager(
    pagerState: PagerState,
    list: List<OnboardingPagerItem>,
) {
    val screenHeight = with(LocalDensity.current) {
        LocalContext.current.resources.configuration.screenHeightDp.dp
    }

    HorizontalPager(
        state = pagerState,
        key = { list[it].imageId },
        contentPadding = PaddingValues(horizontal = 30.dp),
        pageSpacing = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(screenHeight * 3 / 5),

        ) { index ->
        val pageOffset = pagerState.currentPage - index + pagerState.currentPageOffsetFraction
        val scale = 0.9f + (1 - abs(pageOffset)) * 0.1f
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = list[index].imageId),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .aspectRatio(342 / 446f)
                    .graphicsLayer { scaleY = scale }
                    .clip(RoundedCornerShape(32.dp))
                    .fillMaxWidth()
                    .fillMaxHeight(),
                contentScale = ContentScale.FillHeight,
            )
        }
    }
}


@Composable
internal fun OnboardingButtonsBox(
    buttonHeight: Dp,
    currentIndex: Int,
    list: List<OnboardingPagerItem>,
    buttonFontSize: TextUnit,
    onNextClicked: () -> Unit,
    onGetPro: () -> Unit, onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Bottom
    ) {
        /*if (currentIndex == list.size - 1) {
            Box(
                modifier = Modifier
                    .padding(PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp))
                    .fillMaxWidth()
                    .height(buttonHeight)
                    .clip(RoundedCornerShape(46.dp))
                    .background(colorResource(R.color.ThemeRelatedBG))
                    .clickable {
                        onSkip()
                    },
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = stringResource(R.string.skip),
                    style = TextStyle(
                        fontSize = buttonFontSize,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                )
            }
        }*/

        Box(
            modifier = Modifier
                .padding(
                    PaddingValues(
                        start = 24.dp,
                        top = 8.dp,
                        end = 24.dp,
                        bottom = 40.dp
                    ),
                )
                .fillMaxWidth()
                .height(buttonHeight)
                .clip(RoundedCornerShape(46.dp))
                .background(colorResource(R.color.PrimaryColorPrimary))
                .clickable {

                    if (currentIndex < list.size - 1) {
                        onNextClicked()

                    } else {
                        onGetPro()
                    }
                },
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = if (currentIndex == list.size - 1) {
                    //stringResource(R.string.get_pro)
                    stringResource(R.string._continue)
                } else {
                    stringResource(
                        R.string.next
                    )
                },
                style = TextStyle(
                    fontSize = buttonFontSize,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.white),
                ),
            )
        }


    }
}