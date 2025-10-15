package com.hydroguru.app.presentation.statistics

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.hydroguru.app.R
import com.hydroguru.app.presentation.statistics.components.CupsContainer
import com.hydroguru.app.presentation.statistics.components.HydrationThemeContainer
import com.hydroguru.app.presentation.statistics.components.TotalWaterIntakeContainer
import com.hydroguru.app.presentation.statistics.components.WeekdaysStatisticContainer
import com.hydroguru.app.presentation.statistics.viewmodel.StatisticsContract
import com.hydroguru.app.presentation.statistics.viewmodel.StatisticsPeriod
import com.hydroguru.app.presentation.statistics.viewmodel.StatisticsViewModel
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.ui.mvi.use

val LocalStateComposition =
    compositionLocalOf<StatisticsContract.State> { error("No state provided") }

@Composable
fun StatisticsRoute() {
    val viewModel: StatisticsViewModel = hiltViewModel()
    val (state, event, effect) = use(viewModel)
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        event(StatisticsContract.Event.GetInfo(context))
    }
    CompositionLocalProvider(
        LocalStateComposition provides state
    ) {
        StatisticsScreen(
            onSelectPeriod = { event(StatisticsContract.Event.SelectPeriod(context, it)) }
        )
    }
}

@Composable
private fun StatisticsScreen(
    onSelectPeriod: (period: StatisticsPeriod) -> Unit,
) {
    val state = LocalStateComposition.current
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .background(colorResource(R.color.ThemeRelatedBg2))
                .statusBarsPadding()
                .padding(top = 35.dp)
                .zIndex(1f)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatisticsPeriod.entries.forEach { period ->
                    PeriodItem(period = period, onClick = { onSelectPeriod(period) })
                }
            }
            Spacer(Modifier.height(16.dp))

            HorizontalDivider(
                thickness = 1.dp,
                modifier = Modifier.fillMaxWidth(),
                color = colorResource(R.color.ThemeRelatedLines)
            )
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(colorResource(R.color.ThemeRelatedBg2))
                .statusBarsPadding()
                .padding(top = 35.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatisticsPeriod.entries.forEach { period ->
                    PeriodItem(period = period, onClick = {})
                }
            }

            Spacer(Modifier.height(42.dp))

            Text(
                text = stringResource(R.string.statistics_title_my_results),
                fontSize = 40.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Text(
                text = state.title,
                fontSize = 40.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(33.dp))

            CupsContainer()

            Spacer(Modifier.height(20.dp))

            TotalWaterIntakeContainer()

            Spacer(Modifier.height(24.dp))

            HydrationThemeContainer()

            Spacer(Modifier.height(24.dp))

            WeekdaysStatisticContainer()

            Spacer(Modifier.height(24.dp))

            ThreeDatsStreakContainer(
                backgroundColor = Color(0xC9044173),
                gradientColors = listOf(
                    Color(0xC9058CFA),
                    Color.Transparent,
                    Color.Transparent,
                    Color(0xC447B8BB)
                ),
                title = stringResource(R.string.statistics_a_result_i_m_proud_of),
                emojiText = "\uD83E\uDD1F",
                times = state.threeDaysFullyHydratedTimes,
                description = stringResource(R.string.statistics_three_days_in_row_with_fully_hydration_level)
            )

            Spacer(Modifier.height(16.dp))

            ThreeDatsStreakContainer(
                backgroundColor = Color(0xFF8F2510),
                gradientColors = listOf(
                    Color(0xC9FA5B05),
                    Color.Transparent,
                    Color.Transparent,
                    Color(0xC4FA0505)
                ),
                title = stringResource(R.string.statistics_perfection_knows_no_bounds),
                emojiText = "\uD83D\uDE22",
                times = state.threeDaysSkippedTimes,
                description = stringResource(R.string.three_days_in_row_goal_skipped)
            )

            Spacer(Modifier.height(52.dp))

            Image(
                painter = painterResource(id = R.drawable.ic_logo_smile_gray),
                contentDescription = null,
                contentScale = ContentScale.None,
                modifier = Modifier
                    .padding(0.dp)
                    .width(35.94382.dp)
                    .height(43.41897.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.home_widgets_are_coming_soon),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.sf_pro)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedTertiary),
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.1.sp,
                )
            )

            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(130.dp)
            )
        }
    }
}

@Composable
internal fun ThreeDatsStreakContainer(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    gradientColors: List<Color>,
    title: String,
    times: Int,
    emojiText: String,
    description: String,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .gradientBackground(
                colors = gradientColors,
                angle = -25f
            )
            .padding(vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .padding(start = 24.dp)
                .clip(CircleShape)
                .background(Color(0xFF000000).copy(alpha = 0.1f))
                .size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emojiText, fontSize = 24.sp, fontFamily = FontFamily(Font(R.font.nunito)))
        }

        Spacer(Modifier.width(24.dp))

        Column {
            Text(
                text = title,
                color = colorResource(R.color.white),
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontSize = 16.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = times.toString(),
                    color = colorResource(R.color.white),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 64.sp,
                    lineHeight = 64.sp
                )

                Spacer(Modifier.width(2.dp))

                Text(
                    modifier = Modifier.padding(bottom = 10.dp),
                    text = stringResource(R.string.statistics_times),
                    color = colorResource(R.color.NeurtalsAlphaL50),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontSize = 32.sp,
                    lineHeight = 34.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                modifier = Modifier.padding(end = 12.dp),
                text = description,
                color = colorResource(R.color.white),
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontSize = 12.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
internal fun PeriodItem(period: StatisticsPeriod, onClick: () -> Unit) {
    val state = LocalStateComposition.current
    val isSelected = state.selectedPeriod == period

    Text(
        text = stringResource(period.displayNameResId),
        color = colorResource(if (isSelected) R.color.white else R.color.ThemeRelatedContent),
        fontSize = 16.sp,
        fontFamily = FontFamily(Font(R.font.nunito)),
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .clip(CircleShape)
            .background(
                color = colorResource(
                    if (isSelected) R.color.PrimaryColorPrimary
                    else R.color.ThemeRelatedGrayOnWhite
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
@Preview
private fun StatisticsScreenPreview() {
    CompositionLocalProvider(
        LocalStateComposition provides StatisticsContract.State()
    ) {
        StatisticsScreen(
            onSelectPeriod = {}
        )
    }
}