package com.hydroguru.app.presentation.homeScreen.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.hydroguru.app.R

private enum class OverlayId {
    TOP_TEXT,
    CONTENT
}

@Composable
fun CustomOverlay(
    positionInfo: OverlayPositionInfo,
    onDismissRequest: () -> Unit,
    topTextContent: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val statusBarHeight = WindowInsets.statusBars.getTop(LocalDensity.current)


    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            decorFitsSystemWindows = true,
        )
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.setDimAmount(0.92f)
        }
        Box {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 16.dp, end = 16.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.NeurtalsAlphaL10))
                    .clickable { onDismissRequest() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cross_not_rounded),
                    tint = colorResource(R.color.NeurtalsAlphaL50),
                    contentDescription = null,
                    modifier = Modifier.size(13.dp)
                )
            }

            Layout(
                content = {
                    Box(Modifier.layoutId(OverlayId.TOP_TEXT)) {
                        topTextContent()
                    }
                    Box(Modifier.layoutId(OverlayId.CONTENT)) {
                        content()
                    }
                }
            ) { measurables, constraints ->

                val textPlaceable = measurables
                    .first { it.layoutId == OverlayId.TOP_TEXT }
                    .measure(constraints)

                val contentPlaceable = measurables
                    .first { it.layoutId == OverlayId.CONTENT }
                    .measure(constraints)

                layout(constraints.maxWidth, constraints.maxHeight) {
                    positionInfo.position?.let { position ->
                        val x = position.x.toInt()
                            .coerceIn(0, constraints.maxWidth - contentPlaceable.width)
                        val contentY = (position.y.toInt() - statusBarHeight).coerceAtLeast(0)

                        val textY = (contentY - textPlaceable.height).coerceAtLeast(0)
                        textPlaceable.place(x, textY)

                        contentPlaceable.place(x, contentY)
                    }
                }
            }
        }
    }
}
