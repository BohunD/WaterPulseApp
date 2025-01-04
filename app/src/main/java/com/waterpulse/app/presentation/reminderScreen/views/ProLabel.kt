package com.waterpulse.app.presentation.reminderScreen.views

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R
import com.waterpulse.app.presentation.util.gradientBackground


@Composable
fun ProLabel(modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .gradientBackground(
                colors = listOf(colorResource(R.color.ProBg1), colorResource(R.color.ProBg2)),
                angle = 0f
            )
            .border(
                width = 1.dp,
                color = colorResource(R.color.ProBorder),
                shape = RoundedCornerShape(15.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.pro),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                brush = Brush.horizontalGradient(
                    tileMode = TileMode.Mirror,
                    colors = listOf(
                        colorResource(R.color.ProText1),
                        colorResource(R.color.ProText2)
                    ),
                ),

                )
        )
    }
}