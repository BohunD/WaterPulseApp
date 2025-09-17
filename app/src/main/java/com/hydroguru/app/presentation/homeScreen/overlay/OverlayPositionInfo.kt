package com.hydroguru.app.presentation.homeScreen.overlay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

data class OverlayPositionInfo(
    var position: Offset?,
    val size: IntSize
)