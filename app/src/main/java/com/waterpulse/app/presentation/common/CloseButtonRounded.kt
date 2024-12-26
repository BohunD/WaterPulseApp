package com.waterpulse.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.waterpulse.app.R

@Composable
fun CloseButtonRounded(modifier: Modifier = Modifier, paddingValues: PaddingValues, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .padding(paddingValues)
            .size(32.dp)
            .clip(CircleShape)
            .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_dismiss),
            contentDescription = "close",
            modifier = Modifier
                .size(20.dp),
            tint = colorResource(R.color.ThemeRelatedContent)
        )
    }
}