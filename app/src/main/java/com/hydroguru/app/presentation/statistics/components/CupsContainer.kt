package com.hydroguru.app.presentation.statistics.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import kotlin.random.Random

@Composable
internal fun CupsContainer() {
    val annotatedString = buildAnnotatedString {
        append(stringResource(R.string.statistics_leaders_text_1))
        withStyle(style = SpanStyle(color = colorResource(R.color.AccentsC100))) {
            append(
                stringResource(
                    R.string.statistics_leaders_better_than,
                    Random.nextInt(65,75)
                ) + "%"
            )
        }
        append(stringResource(R.string.statistics_leaders_text_2))
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.statistics_bg_cups),
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize(),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
        )

        Text(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            text = annotatedString,
            color = colorResource(R.color.ThemeRelatedContent),
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily(Font(R.font.nunito))
        )
    }
}