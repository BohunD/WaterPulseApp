package com.hydroguru.app.presentation.onboarding_2


import android.util.Log
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.login.lightGradientBackground
import com.hydroguru.app.presentation.onboarding_2.viewmodel.OnboardingContract
import com.hydroguru.app.presentation.onboarding_2.viewmodel.OnboardingViewModel
import com.hydroguru.app.ui.mvi.use

data class OnboardingQuestion(
    val title: String,
    val question: String,
    val optionsList: List<Pair<String, String>>,
    val advice: String,
)

@Composable
fun OnboardingScreen(onBack: () -> Unit, onGetStarted: () -> Unit) {
    val viewModel: OnboardingViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    if (state.currentPage == 0) {
        FirstOnboardingPage(state.buttonEnabled, { onBack() }) {
            event(OnboardingContract.Event.SetNext)
        }
    } else if (state.currentPage <= state.allQuestions.size) {
        if (state.allQuestions.isNotEmpty()) {
            QuestionPage(state, event)
        }
    } else {
        FinalPage { onGetStarted() }
    }
}

@Composable
private fun FinalPage(onGetStarted: () -> Unit) {
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .lightGradientBackground()
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(statusBarHeight + 46.dp))
            Text(
                text = stringResource(R.string.take_control_of_your_hydration_today),
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.boost_your_energy_focus_health_with_smart_hydration),
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Spacer(Modifier.height(3.dp))

            Spacer(Modifier.height(21.dp))
            FeatureRow(
                R.drawable.ic_smart_reminders, stringResource(R.string.smart_reminders),
                stringResource(R.string.never_forget_to_drink_water_again)
            )
            Spacer(Modifier.height(21.dp))
            FeatureRow(
                R.drawable.ic_detailed_statistics, stringResource(R.string.detailed_statistics),
                stringResource(R.string.track_your_progress_see_improvements)
            )
            Spacer(Modifier.height(21.dp))
            FeatureRow(
                R.drawable.ic_daily_tips, stringResource(R.string.daily_tips),
                stringResource(R.string.science_backed_advice_for_better_hydration)
            )
            Spacer(Modifier.height(21.dp))
            FeatureRow(
                R.drawable.ic_fun_challenges, stringResource(R.string.fun_challenges),
                stringResource(R.string.stay_motivated_build_healthy_habits)
            )
            Spacer(Modifier.height(21.dp))
            FeatureRow(
                R.drawable.ic_personalized_goals, stringResource(R.string.personalized_goals),
                stringResource(R.string.adjusted_to_your_lifestyle_needs)
            )

            Spacer(Modifier.weight(1f))

            Text(
                text = stringResource(R.string.start_now_feel_the_difference),
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.padding(top = 40.dp)
            )
            Spacer(Modifier.height(10.dp))
            RoundedButton(
                text = stringResource(R.string.get_started),
                containerColorId = R.color.PrimaryColorPrimary,
                textColorId = R.color.white,
                textSize = 18.sp,
                paddingValues = PaddingValues(),
            ) {
                onGetStarted()
            }
            Spacer(Modifier.height(32.dp + bottomBarHeight))
        }
    }
}


@Composable
private fun FeatureRow(iconId: Int, headerText: String, bodyText: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(iconId),
            contentDescription = null, tint = Color.Unspecified,
            modifier = Modifier.size(32.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = headerText,
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
            Text(
                text = bodyText,
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                )
            )
        }
    }
}

@Composable
private fun QuestionPage(
    state: OnboardingContract.State,
    event: (OnboardingContract.Event) -> Unit,
) {
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val adaptiveTitleFontSize = when {
        screenHeightDp < 700 -> 26.sp
        screenHeightDp < 900 -> 36.sp
        else -> 40.sp
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.ThemeRelatedMain))
                .padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                ButtonBack { event(OnboardingContract.Event.SetPrevious) }
                Text(
                    text = "Step ${state.currentPage} of ${state.allQuestions.size}",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(43.dp))
                    .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(state.currentPage.toFloat() / state.allQuestions.size)
                        .height(8.dp)
                        .clip(RoundedCornerShape(43.dp))
                        .background(colorResource(R.color.PrimaryColorPrimary))
                )
            }
            Spacer(Modifier.weight(32f))

            Spacer(Modifier.weight(6f))


            Text(
                text = state.currentQuestion?.title ?: "",
                style = TextStyle(
                    fontSize = adaptiveTitleFontSize,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.weight(24f))
            state.currentQuestion?.optionsList?.forEach {
                OptionItem(it, state.selectedOption, isSelected = it == state.selectedOption) {
                    event(OnboardingContract.Event.SelectOption(it))
                }
                Spacer(Modifier.height(8.dp))
            }
            Text(
                text = state.currentQuestion?.advice ?: "",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                )
            )
            Spacer(Modifier.weight(43f))
            Box(
                modifier = Modifier

                    .height(56.dp)
                    .clip(RoundedCornerShape(46.dp))
                    .background(colorResource(if (state.buttonEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedGrayOnWhite))
                    .width(190.dp)
                    .clickable {
                        if (state.buttonEnabled) event(OnboardingContract.Event.SetNext)
                    },
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = stringResource(R.string.next),
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(if (state.buttonEnabled) R.color.white else R.color.ThemeRelatedTertiary),
                    ),
                )
            }
            val bottomBarHeight = with(LocalDensity.current) {
                WindowInsetsCompat.toWindowInsetsCompat(
                    LocalView.current.rootView.rootWindowInsets
                ).systemWindowInsetBottom.toDp()
            }
            Spacer(modifier = Modifier.height(bottomBarHeight))
            Spacer(modifier = Modifier.weight(32f))
        }
        if (state.currentPage == state.allQuestions.size) {
            val statusBarHeight = with(LocalDensity.current) {
                WindowInsetsCompat.toWindowInsetsCompat(
                    LocalView.current.rootView.rootWindowInsets
                ).systemWindowInsetTop.toDp()
            }
            Text(
                text = stringResource(R.string.that_s_last),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 72.dp + statusBarHeight, end = 28.dp)
                    .rotate(35f)
                    .clip(RoundedCornerShape(54.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .border(
                        width = 1.dp,
                        color = colorResource(R.color.ThemeRelatedLines),
                        shape = RoundedCornerShape(54.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun OptionItem(
    option: Pair<String, String>,
    selectedOption: Pair<String, String>?,
    isSelected: Boolean,
    onClick: () -> Unit,
) {

    val transitionFraction by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "Gradient Animation"
    )

    val iconOffset by animateDpAsState(
        targetValue = if (!isSelected) 0.dp else 16.dp,
        animationSpec =  tween(durationMillis = 300, easing = FastOutSlowInEasing) ,
        label = "Icon Offset Animation"
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing) ,
        label = "Emoji Alpha Animation"
    )
    val emojiOffset by animateDpAsState(
        targetValue = if (selectedOption==null) 16.dp else 0.dp,
        animationSpec =  tween(durationMillis = 300, easing = FastOutSlowInEasing) ,
        label = "Icon Offset Animation"
    )

    val emojiAlpha by animateFloatAsState(
        targetValue = if (selectedOption==null) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing) ,
        label = "Emoji Alpha Animation"
    )

    val gradientColors = if (isSelected)
        listOf(colorResource(R.color.PrimaryColorPrimaryBG), colorResource(R.color.transparent))
    else
        listOf(Color.Transparent, Color.Transparent)

    val interactionSource = remember { MutableInteractionSource() }

    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val adaptiveFontSize = when {
        screenHeightDp < 800 -> 14.sp
        else -> 16.sp
    }

    val adaptiveEmojiSize = when {
        screenHeightDp < 700 -> 20.sp
        screenHeightDp < 900 -> 22.sp
        else -> 24.sp
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = gradientColors,
                    startX = 0f,
                    endX = transitionFraction * 500f
                )
            )
            .border(
                shape = RoundedCornerShape(12.dp),
                width = 2.dp,
                color = colorResource(
                    if (isSelected) R.color.PrimaryColorPrimary else R.color.ThemeRelatedLines
                )
            )
            .clickable(interactionSource = interactionSource, indication = null ) {
                onClick()
            }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if(isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_tick),
                tint = colorResource(R.color.PrimaryColorPrimary),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = iconOffset, end = 8.dp)
                    .size(20.dp)
                    .alpha(iconAlpha)
            )
        }else{
            Spacer(Modifier.width(16.dp))
        }
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 33.dp)
                .weight(if (isSelected) 1f else 0.85f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = option.first,
                style = TextStyle(
                    fontSize = adaptiveFontSize,
                    lineHeightStyle = LineHeightStyle(
                        LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.None
                    ),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(if (isSelected) 800 else 500),
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
            )
        }

        Text(
            text = option.second,
            style = TextStyle(
                fontSize = adaptiveEmojiSize,
                lineHeight = 22.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.End
            ),
            modifier = Modifier
                .padding(end = emojiOffset)
                .weight(0.15f)
                .alpha(emojiAlpha)
        )

    }
}


@Composable
private fun FirstOnboardingPage(
    buttonEnabled: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .lightGradientBackground()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth()) {
            ButtonBack(onBack)
            Box(
                Modifier.padding(top = 62.dp),
                contentAlignment = Alignment.Center

            ) {
                val preloaderLottieComposition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.firework)
                )

                var isPlaying by remember { mutableStateOf(true) }
                val preloaderProgress by animateLottieCompositionAsState(
                    composition = preloaderLottieComposition,
                    iterations = 1,
                    isPlaying = isPlaying,
                    speed = 1f
                )

                LaunchedEffect(preloaderProgress) {
                    if (preloaderProgress >= 0.55f) {
                        isPlaying = false
                    }
                }

                LottieAnimation(
                    composition = preloaderLottieComposition,
                    progress = preloaderProgress,
                    modifier = Modifier
                        .padding(horizontal = 26.dp)
                        .aspectRatio(1f)
                        .fillMaxWidth()
                )
                val preloaderSmileComposition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(
                        R.raw.side_looking
                    )
                )
                val preloaderSmileProgress by animateLottieCompositionAsState(
                    preloaderLottieComposition,
                    iterations = LottieConstants.IterateForever,
                    isPlaying = true
                )
                LottieAnimation(
                    composition = preloaderSmileComposition,
                    progress = preloaderSmileProgress,
                    modifier = Modifier
                        .scale(1.8f)
                        .width(79.85052.dp)
                        .height(96.45682.dp)
                )


            }
        }
        Text(
            text = stringResource(R.string.help_us_personalize_your_experience),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.your_answers_remain_completely_anonymous_and_help_us_create_a_more_personalized_experience_just_for_you),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier

                .height(56.dp)
                .clip(RoundedCornerShape(46.dp))
                .background(colorResource(if (buttonEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedGrayOnWhite))
                .width(190.dp)
                .clickable {
                    if (buttonEnabled)
                        onNext()
                },
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = stringResource(R.string.next),
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(700),
                    color = colorResource(if (buttonEnabled) R.color.white else R.color.ThemeRelatedTertiary),
                ),
            )
        }
        val bottomBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetBottom.toDp()
        }
        Spacer(modifier = Modifier.height(bottomBarHeight + 32.dp))

    }
}

