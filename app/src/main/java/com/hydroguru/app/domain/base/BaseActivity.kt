package com.hydroguru.app.domain.base

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.hydroguru.app.R
import com.hydroguru.app.ui.theme.HydroGuruTheme

abstract class BaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HydroGuruTheme {
                Surface(
                    modifier = Modifier.fillMaxSize().background(colorResource(R.color.ThemeRelatedMain)),
                    color = colorResource(R.color.ThemeRelatedMain),
                ) { Content() }
            }
        }
    }

    @Composable
    abstract fun Content()
}