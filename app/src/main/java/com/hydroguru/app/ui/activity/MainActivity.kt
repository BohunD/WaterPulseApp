package com.hydroguru.app.ui.activity

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hydroguru.app.domain.base.BaseActivity
import com.hydroguru.app.domain.navigation.Screen
import com.hydroguru.app.ui.screen.HighScoreScreen
import com.hydroguru.app.ui.screen.MenuScreen
import com.hydroguru.app.ui.screen.SettingScreen
import com.mukeshsolanki.snake.presentation.screen.AboutScreen

class MainActivity : BaseActivity() {
    private lateinit var navController: NavHostController

    @Composable
    override fun Content() {
        navController = rememberNavController()
        SetupNavigation()
    }

    @Composable
    private fun SetupNavigation() {
        NavHost(navController = navController, startDestination = Screen.Menu.route) {
            composable(Screen.Menu.route) { MenuScreen(navController) }
            composable(Screen.HighScores.route) { HighScoreScreen(navController) }
            composable(Screen.Settings.route) { SettingScreen(navController) }
            composable(Screen.About.route) { AboutScreen(navController) }
        }
    }
}
