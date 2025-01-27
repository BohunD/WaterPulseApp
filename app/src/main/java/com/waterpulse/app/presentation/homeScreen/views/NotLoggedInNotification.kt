package com.waterpulse.app.presentation.homeScreen.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waterpulse.app.R

@Composable
fun NotLoggedInNotification(onClose: () -> Unit, onLogin: ()->Unit) {
    Box(
        modifier = Modifier
            .padding(start = 10.dp, end = 16.dp, top = 27.dp, bottom = 20.dp)
            .fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .padding(start = 6.dp, top = 7.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(color = colorResource(R.color.NeurtalsAlphaL10))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.you_re_not_logged_in),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.log_in_to_save_your_progress_and_access_personalized_hydration_tracking),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.white),
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .padding(start = 20.dp)
                    .shadow(elevation = 4.dp, spotColor = Color.Gray, ambientColor = Color.Gray)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .clickable {
                        onLogin()
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ){
                Text(
                    text = stringResource(R.string.login2),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                    maxLines = 1
                )
            }

        }
        Icon(
            painter = painterResource(R.drawable.ic_close_rounded_bold),
            contentDescription = null,
            modifier = Modifier
                .size(27.dp)
                .padding(1.dp)
                .clip(RoundedCornerShape(100.dp))
                .clickable { onClose() },
            tint = colorResource(R.color.white)
        )
    }
}