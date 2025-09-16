package com.hydroguru.app.presentation.statistics.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.presentation.statistics.LocalStateComposition

@Composable
internal fun HydratedAndSkippedDaysContainer(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    shape = RoundedCornerShape(16.dp),
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines)
                )
        ) {
            HydratedAndSkippedDaysItem(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp),
                color = colorResource(R.color.GreenSuccess),
                description = stringResource(
                    R.string.statistics_fully_hydrated_days
                )
            )



            HydratedAndSkippedDaysItem(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp),
                color = colorResource(R.color.SuccessFail100),
                description = stringResource(R.string.statistics_goal_skipped_days)
            )
        }
        Box(
            modifier = Modifier.matchParentSize()
        ) {
            VerticalDivider(
                color = colorResource(R.color.ThemeRelatedLines),
                thickness = 1.dp,
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.Center)
            )
        }
    }
}

@Composable
internal fun HydratedAndSkippedDaysItem(
    modifier: Modifier = Modifier,
    color: Color,
    description: String,
) {
    val state = LocalStateComposition.current

    val totalDays = state.daysOfIntake
    val goalDays = when (color) {
        colorResource(R.color.GreenSuccess) -> state.fullyHydratedDays
        else -> state.goalSkippedDays
    }

    val iconId = when (color) {
        colorResource(R.color.GreenSuccess) -> R.drawable.ic_statistics_drop_green
        else -> R.drawable.ic_statistics_drop_red
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { if(totalDays!=0){goalDays / totalDays.toFloat()} else{0f} },
                color = color,
                trackColor = colorResource(R.color.ThemeRelatedLines),
                strokeWidth = 2.dp,
                strokeCap = StrokeCap.Round,
                gapSize = (-3).dp
            )

            Icon(
                painter = painterResource(iconId),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = Color.Unspecified
            )
        }

        Spacer(Modifier.height(8.dp))

        Row {
            Text(
                text = goalDays.toString(), color = colorResource(R.color.ThemeRelatedContent),
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight.Black,
                fontSize = 24.sp
            )

            Text(
                text = " / ",
                color = colorResource(R.color.ThemeRelatedSecondary).copy(alpha = 0.4f),
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight.Black,
                fontSize = 24.sp
            )

            Text(
                text = totalDays.toString(), color = colorResource(R.color.ThemeRelatedContent),
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight.Black,
                fontSize = 24.sp
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            modifier = Modifier.padding(horizontal = 8.dp),
            text = description, color = colorResource(R.color.ThemeRelatedSecondary),
            fontFamily = FontFamily(Font(R.font.nunito_light)),
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}