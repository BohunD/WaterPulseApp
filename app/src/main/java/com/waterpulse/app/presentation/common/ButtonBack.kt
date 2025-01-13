package com.waterpulse.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import com.waterpulse.app.R

@Composable
fun ButtonBack(onClick: ()->Unit){
    val statusBarHeight = with (LocalDensity.current){
        WindowInsetsCompat.toWindowInsetsCompat(
        androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
    ).systemWindowInsetTop.toDp()}
    Box(
        modifier = Modifier
            .padding(top = 22.dp.plus(statusBarHeight))
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.MainBG))
            .border(
                width = 1.5.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back_settings),
            contentDescription = null,
            tint = colorResource(R.color.ThemeRelatedContent),
            modifier = Modifier.padding(1.dp)
                .width(24.dp)
                .height(24.dp)
        )
    }
}