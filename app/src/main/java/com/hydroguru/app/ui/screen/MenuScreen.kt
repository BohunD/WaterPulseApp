package com.hydroguru.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import com.hydroguru.app.R
import com.hydroguru.app.domain.extension.launchActivity
import com.hydroguru.app.ui.activity.GameActivity
import com.hydroguru.app.ui.component.AppButton
import com.hydroguru.app.ui.component.DisplayLarge
import com.mukeshsolanki.snake.presentation.theme.border2dp
import com.mukeshsolanki.snake.presentation.theme.padding16dp
import com.mukeshsolanki.snake.presentation.theme.padding64dp
import com.mukeshsolanki.snake.presentation.theme.width248dp

@Composable
fun MenuScreen(navController: NavHostController) {
    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedMain))
            .padding(padding16dp)
            .border(width = border2dp, color = MaterialTheme.colorScheme.onBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val context = LocalContext.current
        DisplayLarge(text = stringResource(R.string.watersnake))
        AppButton(
            modifier =
            Modifier
                .width(width248dp)
                .padding(top = padding64dp),
            text = "New game",
        ) { context.launchActivity<GameActivity>() }
    }
}
