package com.hydroguru.app.presentation.statistics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.statistics.LocalStateComposition
import com.hydroguru.app.presentation.util.formatWithCommas
import com.hydroguru.app.presentation.util.gradientBackground

@Composable
internal fun TotalWaterIntakeContainer(modifier: Modifier = Modifier) {
    val state = LocalStateComposition.current

    val preloaderLottieComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(
            R.raw.side_looking
        )
    )
    val preloaderProgress by animateLottieCompositionAsState(
        preloaderLottieComposition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(color = colorResource(R.color.ThemeRelatedMain))
            .gradientBackground(
                colors = listOf(
                    Color(0xE122A7EF).copy(alpha = 0.5f),
                    Color(0xE122A7EF).copy(alpha = 0.3f),
                    Color(0xFFAEE0FA).copy(alpha = 0.3f),
                    Color.Transparent,
                    Color.Transparent,
                    Color.Transparent,
                    Color.Transparent,
                    Color.Transparent,
                    Color.Transparent,
                ),
                angle = 270f
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 8.dp, top = 8.dp)
        ) {

            LottieAnimation(
                composition = preloaderLottieComposition,
                progress = preloaderProgress,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .scale(1.8f)
                    .size(59.dp)
            )

            Spacer(Modifier.weight(1f))

            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colorResource(R.color.black)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            modifier = Modifier.padding(horizontal = 24.dp),
            text = stringResource(R.string.statistics_total_water_intake),
            color = colorResource(R.color.ThemeRelatedContent),
            fontFamily = FontFamily(Font(R.font.nunito_light)),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                modifier = Modifier.padding(start = 24.dp, end = 4.dp),
                text = formatWithCommas(state.totalIntake),
                color = colorResource(R.color.ThemeRelatedContent),
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.Medium,
                fontSize = 64.sp
            )

            Text(
                text = if (state.currentWaterMeasure == WaterMeasure.LITERS)
                    stringResource(R.string.statistics_ml)
                else stringResource(R.string.statistics_oz),
                color = colorResource(R.color.ThemeRelatedSecondary).copy(alpha = 0.3f),
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        LazyRowPager()

        Spacer(Modifier.height(24.dp))

        HydratedAndSkippedDaysContainer(modifier = Modifier.padding(horizontal = 24.dp))

        Spacer(Modifier.height(24.dp))

    }
}