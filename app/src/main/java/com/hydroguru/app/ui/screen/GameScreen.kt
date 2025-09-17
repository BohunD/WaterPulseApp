package com.hydroguru.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import com.hydroguru.app.R
import com.hydroguru.app.domain.game.GameEngine
import com.hydroguru.app.domain.game.SnakeDirection
import com.hydroguru.app.ui.activity.GameActivity
import com.hydroguru.app.ui.component.AppBar
import com.hydroguru.app.ui.component.Board
import com.hydroguru.app.ui.component.Controller

@Composable
fun GameScreen(
    gameEngine: GameEngine,
    score: Int,
) {
    val state = gameEngine.state.collectAsState(initial = null)
    val activity = LocalContext.current as GameActivity
    AppBar(
        title = "Your score: $score",
        onBackClicked = { activity.finish() },
    ) { contentPadding ->
        Column(
            modifier = Modifier.fillMaxSize().background(colorResource(R.color.ThemeRelatedMain)).padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            state.value?.let { Board(it) }
            Controller {
                when (it) {
                    SnakeDirection.Up -> gameEngine.move = Pair(0, -1)
                    SnakeDirection.Left -> gameEngine.move = Pair(-1, 0)
                    SnakeDirection.Right -> gameEngine.move = Pair(1, 0)
                    SnakeDirection.Down -> gameEngine.move = Pair(0, 1)
                }
            }
        }
    }
}
