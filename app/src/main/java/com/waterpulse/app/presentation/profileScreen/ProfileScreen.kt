package com.waterpulse.app.presentation.profileScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {

    Box(modifier = Modifier.fillMaxSize()){
        Text(text = "PROFILE SCREEN", fontSize = 40.sp)
    }
}