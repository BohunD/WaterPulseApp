package com.hydroguru.app.presentation.onboarding_2.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R

@Composable
internal fun OnboardingTypeButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    startIconId: Int,
    headerText: String,
    bodyText: String,
    textColor: Color = Color.White,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(46.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(startIconId), contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.width(16.dp))

        Column {
            Text(
                text = headerText, color = textColor, fontFamily = FontFamily(
                    Font(R.font.nunito_bold)
                ),
                fontWeight = FontWeight(700),
                fontSize = 16.sp
            )

            Text(
                text = bodyText,
                color = textColor.copy(alpha = 0.5f),
                fontFamily = FontFamily(
                    Font(R.font.nunito)
                ),
                fontWeight = FontWeight(500),
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Icon(
            painter = painterResource(R.drawable.ic_widget_arrow_blue), contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(24.dp)
        )
    }
}