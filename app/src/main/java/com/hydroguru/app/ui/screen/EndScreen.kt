package com.hydroguru.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextAlign
import com.hydroguru.app.R
import com.hydroguru.app.ui.activity.GameActivity
import com.hydroguru.app.ui.component.AppBar
import com.hydroguru.app.ui.component.AppButton
import com.hydroguru.app.ui.component.DisplayLarge
import com.hydroguru.app.ui.component.TitleLarge
import com.mukeshsolanki.snake.presentation.theme.padding8dp

@Composable
fun EndScreen(
    score: Int,
    onTryAgain: () -> Unit,
) {
    val activity = LocalContext.current as GameActivity
    AppBar(title = "", onBackClicked = { activity.finish() }) { contentPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            DisplayLarge(
                modifier = Modifier.padding(padding8dp),
                text = "Game over",
                textAlign = TextAlign.Center,
            )
            TitleLarge(
                modifier = Modifier.padding(padding8dp),
                text = "Your score: $score",
            )
            AppButton(text = "Try again") { onTryAgain.invoke() }
        }
    }
}
