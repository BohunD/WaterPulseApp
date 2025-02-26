package com.waterpulse.app.presentation.homeScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.util.UnitConverter
import com.waterpulse.app.presentation.util.rememberHapticFeedbackHelper

@Composable
fun TotalDrankSection(
    volume: Int,
    selectedItem: String,
    waterMeasureName: String,
    onSelectPeriod: (String) -> Unit,
    onShareWithFriends: () -> Unit,
) {
    val periods = listOf(
        stringResource(R.string.daily),
        stringResource(R.string.weekly), stringResource(R.string.quarterly),
        stringResource(R.string.yearly), stringResource(R.string.all)
    )
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        LazyRow(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
        ) {
            item {
                Spacer(Modifier.width(11.dp))
            }
            items(periods) {
                PeriodItem(it, it == selectedItem) { onSelectPeriod(it) }
            }
        }

        Box(
            contentAlignment = Alignment.Center, modifier = Modifier
                .padding(top = 26.dp)
                .paint(
                    painterResource(id = R.drawable.total_drank_volume_bg),
                    contentScale = ContentScale.FillBounds
                )
        ) {
            val totalDrankText = if(waterMeasureName == WaterMeasure.LITERS.name)
                stringResource(R.string.value_ml, volume)
            else stringResource(R.string.value_oz, UnitConverter.millilitersToOunces(volume))
            Text(
                totalDrankText,
                modifier = Modifier.padding(25.dp),
                style = TextStyle(
                    fontSize = 40.93.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    brush = Brush.verticalGradient(
                        tileMode = TileMode.Mirror,
                        colors = listOf(
                            colorResource(R.color.GradientFullBlue1),
                            colorResource(R.color.GradientFullBlue2)
                        ),
                    ),
                    textAlign = TextAlign.Center,
                )
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(top = 25.dp, bottom = 24.dp)
                .clip(RoundedCornerShape(46.dp))
                .background(colorResource(R.color.ThemeRelatedWhiteOnWhite))
                .border(
                    width = 1.5.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    shape = RoundedCornerShape(46.dp)
                )
                .clickable { onShareWithFriends() },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_share),
                contentDescription = "Share",
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
                    .size(20.dp)
            )
            Text(
                text = stringResource(R.string.share_with_friends),
                modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 14.dp, bottom = 12.dp),
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(600),
                    color = colorResource(R.color.ThemeRelatedContent),
                )
            )
        }
    }
}

@Composable
fun PeriodItem(text: String, isSelected: Boolean, onSelectItem: () -> Unit) {
    val hapticHelper = rememberHapticFeedbackHelper()
    Box(
        modifier = Modifier
            .padding(horizontal = 5.dp)
            .clip(RoundedCornerShape(46.dp))
            .background(
                if (isSelected) colorResource(R.color.ThemeRelatedContent) else colorResource(R.color.ThemeRelatedWhiteOnWhite)
            )
            .border(
                width = 1.5.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = RoundedCornerShape(46.dp)
            )
            .clickable {
                hapticHelper.low()
                onSelectItem()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            modifier = Modifier.padding(12.dp),
            text = text,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(500),
                color = colorResource(if (isSelected) R.color.ThemeRelatedMain else R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
    }
}