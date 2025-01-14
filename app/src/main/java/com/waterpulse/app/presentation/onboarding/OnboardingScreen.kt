package com.waterpulse.app.presentation.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.Loader
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.onboarding.util.Constants
import com.waterpulse.app.presentation.onboarding.util.OnboardingPagerItem
import com.waterpulse.app.presentation.onboarding.viewmodel.OnBoardingContract
import com.waterpulse.app.presentation.onboarding.viewmodel.OnboardingViewModel
import com.waterpulse.app.presentation.onboarding.views.PagerIndicator
import com.waterpulse.app.ui.mvi.collectInLaunchedEffect
import com.waterpulse.app.ui.mvi.use
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun OnboardingScreen(
    onGetPro: () -> Unit, onSkip: () -> Unit, onNavigationBarScreen: () -> Unit,
    onEnterNameScreen: () -> Unit, onEnterAgeScreen: () -> Unit,
    onEnterWeightScreen: () -> Unit, onEnterDailyGoalScreen: () -> Unit,
) {
    val context = LocalContext.current
    val list = Constants.getOnboardingItems(context)
    val viewModel: OnboardingViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)

    LaunchedEffect(Unit) {
        event(OnBoardingContract.Event.CheckIfUserIsGuestOrLoggedIn)
    }
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                event(OnBoardingContract.Event.EnableNotifications(true))
            } else {
                event(OnBoardingContract.Event.EnableNotifications(false))
                Toast.makeText(context, "Permission denied for notifications", Toast.LENGTH_SHORT)
                    .show()
            }
            event(OnBoardingContract.Event.CheckIfUserHasAllData)
        }
    )
    effect.collectInLaunchedEffect {
        when (it) {
            OnBoardingContract.Effect.OpenEnterAgeScreen -> onEnterAgeScreen()
            OnBoardingContract.Effect.OpenEnterDailyGoalScreen -> onEnterDailyGoalScreen()
            OnBoardingContract.Effect.OpenEnterNameScreen -> onEnterNameScreen()
            OnBoardingContract.Effect.OpenEnterWeightScreen -> onEnterWeightScreen()
            OnBoardingContract.Effect.OpenHomeScreen -> onNavigationBarScreen()
            OnBoardingContract.Effect.RequestPermission -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val permission = Manifest.permission.POST_NOTIFICATIONS
                    if (ContextCompat.checkSelfPermission(
                            context,
                            permission
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        requestPermissionLauncher.launch(permission)
                    }else{
                        event(OnBoardingContract.Event.CheckIfUserHasAllData)

                    }
                }else{
                    event(OnBoardingContract.Event.CheckIfUserHasAllData)
                }
            }
        }
    }
    LaunchedEffect(key1 = state.permissionChecked, key2 = state.isGuestOrLoggedIn) {
        if (state.isGuestOrLoggedIn != null&& state.permissionChecked) {
            delay(500)
            event(OnBoardingContract.Event.HideLoader)
        }
    }



    OnboardingContent(list, onGetPro, onSkip)
    if (state.isLoading) {
        Loader()
    }
}

@Composable
fun OnboardingContent(list: List<OnboardingPagerItem>, onGetPro: () -> Unit, onSkip: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { list.size })
    var currentIndex by remember { mutableIntStateOf(0) }
    var nextClicked by remember { mutableIntStateOf(0) }
    val statusBarHeight = with (LocalDensity.current){
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()}

    Column(
        Modifier
            .fillMaxSize()
            .background(colorResource(R.color.MainBG))
            .padding(top = statusBarHeight+26.dp)
            .verticalScroll(rememberScrollState()),

        ) {
        LaunchedEffect(pagerState.currentPage) {
            currentIndex = pagerState.currentPage
        }
        Column(modifier = Modifier.weight(2.6f)) {
            OnboardingPager(pagerState, list)
        }
        Column(modifier = Modifier.weight(2f)) {
            OnboardingText(pagerState, list, currentIndex)
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .background(Color.Black)
            )
            OnboardingButtonsBox(
                currentIndex,
                list,
                onNextClicked = { nextClicked += 1 },
                onGetPro,
                onSkip
            )
        }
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
) {
    Column(
        Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
    ) {
        PagerIndicator(
            modifier = Modifier.padding(top = 20.dp),
            pagerState = pagerState,
        )
        Text(
            text = list[currentIndex].headerText,
            fontSize = 32.sp,
            lineHeight = 32.sp,
            color = colorResource(R.color.ThemeRelatedContent),
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            fontWeight = FontWeight(900),
            modifier = Modifier.padding(top = 10.dp)
        )
        Text(
            text = list[currentIndex].bodyText,
            color = colorResource(R.color.ThemeRelatedContent),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(600),
        )
    }
}

@Composable
private fun OnboardingPager(
    pagerState: PagerState,
    list: List<OnboardingPagerItem>,
) {
    HorizontalPager(
        state = pagerState,
        key = { list[it].imageId },
        contentPadding = PaddingValues(horizontal = 30.dp),
        pageSpacing = 10.dp,
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()

    ) { index ->
        val pageOffset = pagerState.currentPage - index + pagerState.currentPageOffsetFraction
        val scale = 0.9f + (1 - abs(pageOffset)) * 0.1f
        Image(
            painter = painterResource(id = list[index].imageId),
            contentDescription = null,
            modifier = Modifier
                .graphicsLayer {
                    scaleY = scale
                }
                .clip(RoundedCornerShape(32.dp))
                .fillMaxWidth()
                .fillMaxHeight(),

            contentScale = ContentScale.FillBounds,
        )
    }
}

@Composable
internal fun OnboardingButtonsBox(
    currentIndex: Int,
    list: List<OnboardingPagerItem>,
    onNextClicked: () -> Unit,
    onGetPro: () -> Unit, onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Bottom
    ) {
        if (currentIndex == list.size - 1) {
            RoundedButton(
                paddingValues = PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp),
                containerColorId = R.color.ThemeRelatedBG,
                textColorId = R.color.ThemeRelatedContent,
                text = stringResource(R.string.skip),
            ) {
                onSkip()
            }

        }
        RoundedButton(
            paddingValues = PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 40.dp),
            containerColorId = R.color.PrimaryColorPrimary,
            textColorId = R.color.white,
            text =
            if (currentIndex == list.size - 1) {
                stringResource(R.string.get_pro)
            } else {
                stringResource(
                    R.string.next
                )
            }
        )
        {
            if (currentIndex < list.size - 1) {
                onNextClicked()
            } else {
                onGetPro()
            }
        }

    }
}

