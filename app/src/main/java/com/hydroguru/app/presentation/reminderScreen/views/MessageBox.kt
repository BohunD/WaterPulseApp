package com.hydroguru.app.presentation.reminderScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R


@Composable
fun MessageBox(isPro: Boolean, currentText: String, isActive: Boolean, onClick: () -> Unit, onContainerClicked: ()->Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(if (isActive) R.color.ThemeRelatedMain else R.color.ThemeRelatedBG))
            .then(
                if (isActive) Modifier else Modifier.border(
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedMain),
                    shape = RoundedCornerShape(16.dp)
                )
            )
            .then(
                if(!isPro)
                    Modifier.clickable { onContainerClicked() }
                else Modifier
            )
            .padding(16.dp)
    ) {
        val headerTextColor =
            colorResource(if (isActive) R.color.ThemeRelatedContent else R.color.ThemeRelatedSecondary)
        val bodyTextColor =
            colorResource(if (isActive) R.color.ThemeRelatedSecondary else R.color.ThemeRelatedTertiary)
        Row(
            modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Absolute.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.reminder_message_title),
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = headerTextColor,
                )
            )
            if (!isPro) {
                ProLabel(modifier = Modifier)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(
            color = colorResource(R.color.ThemeRelatedLines), modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp
        )
        Spacer(modifier = Modifier.height(14.dp))
        Column(modifier = Modifier
            .fillMaxWidth()
            .then(
                if(isPro && isActive)
                    Modifier.clickable { onContainerClicked() }
                else Modifier
            )) {
            Text(
                text = currentText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = headerTextColor,
                )
            )
            Text(
                text = if (isPro) stringResource(R.string.reminder_message_edit_body)
                else stringResource(R.string.reminder_need_pro_description),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(500),
                    color = bodyTextColor,
                )
            )
        }
    }
}

