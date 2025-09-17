package com.hydroguru.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R

@Composable
fun RoundedButton(
    text: String,
    containerColorId: Int,
    textColorId: Int,
    textSize: TextUnit = 18.sp,
    paddingValues: PaddingValues,
    buttonWidth: Dp? = null,
    iconId: Int? = null,
    iconHeight: Dp? = null,
    iconWidth: Dp? = null,
    iconPaddingStart: Dp? = null,
    textStyle: TextStyle? = null,
    height: Dp = 56.dp,
    fontWeight: FontWeight = FontWeight(700),

    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(paddingValues)
            .height(height)
            .clip(RoundedCornerShape(46.dp))
            .background(colorResource(containerColorId))
            .clickable { onClick() }
            .then(
                buttonWidth?.let { Modifier.width(it) } ?: Modifier.fillMaxWidth()
            ),
        contentAlignment = Alignment.Center
    ) {
        if (iconId != null && iconHeight != null && iconWidth != null && iconPaddingStart != null) {
            Icon(
                painter = painterResource(iconId),
                tint = colorResource(textColorId),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = iconPaddingStart)
                    .align(Alignment.CenterStart)
                    .height(iconHeight)
                    .width(iconWidth)
            )
        }
        Text(
            text = text,
            style = textStyle?: TextStyle(
                fontSize = textSize,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = fontWeight,
                color = colorResource(textColorId),
            ),
        )
    }
}

@Composable
fun RoundedButtonCenterContent(
    modifier: Modifier,
    text: String,
    textColorId: Int,
    paddingValues: PaddingValues,
    iconId: Int,
    iconHeight: Dp,
    iconWidth: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(paddingValues)
            .height(56.dp)
            .clip(RoundedCornerShape(46.dp))
            .clickable { onClick() }
            .then(modifier),
        contentAlignment = Alignment.Center
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(iconId),
                tint = colorResource(textColorId),
                contentDescription = null,
                modifier = Modifier
                    .height(iconHeight)
                    .width(iconWidth)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(600),
                    color = colorResource(textColorId),
                    textAlign = TextAlign.Center
                ),
            )
        }
    }
}
