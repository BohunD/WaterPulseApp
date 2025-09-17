package com.hydroguru.app.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import com.hydroguru.app.R
import com.hydroguru.app.domain.game.GameEngine
import com.mukeshsolanki.snake.data.model.State
import com.mukeshsolanki.snake.presentation.theme.border2dp
import com.mukeshsolanki.snake.presentation.theme.corner4dp
import com.mukeshsolanki.snake.presentation.theme.padding16dp

@Composable
fun Board(state: State) {
    BoxWithConstraints(Modifier.padding(padding16dp)) {
        val tileSize = maxWidth / GameEngine.BOARD_SIZE
        Box(
            Modifier
                .size(maxWidth)
                .border(border2dp, colorResource(R.color.ThemeRelatedLines)),
        )
        Icon(
            painter = painterResource(id = R.drawable.drop),
            contentDescription = null,
            tint = colorResource(R.color.PrimaryColorPrimary),
            modifier =
                Modifier
                    .offset(x = tileSize * state.food.first, y = tileSize * state.food.second)
                    .size(tileSize)
                    .clip(CircleShape),
        )
        state.snake.forEach {
            Icon(
                painter = painterResource(id = R.drawable.mug),
                contentDescription = null,
                tint = colorResource(R.color.PrimaryColorPrimary),
                modifier =
                    Modifier
                        .offset(x = tileSize * it.first, y = tileSize * it.second)
                        .size(tileSize)
                        .clip(RoundedCornerShape(corner4dp)),
            )
        }
    }
}
