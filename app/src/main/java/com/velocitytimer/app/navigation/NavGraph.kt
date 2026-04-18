package com.velocitytimer.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.velocitytimer.app.ui.screens.CreateProfileScreen
import com.velocitytimer.app.ui.screens.ProfileScreen
import com.velocitytimer.app.ui.screens.ScrambleScreen
import com.velocitytimer.app.ui.screens.SettingsScreen
import com.velocitytimer.app.ui.screens.TimerScreen

sealed class Screen(val route: String) {
    object Timer         : Screen("timer")
    object Scramble      : Screen("scramble")
    object Settings      : Screen("settings")
    object Profile       : Screen("profile")
    object CreateProfile : Screen("profile/create")
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Timer.route
    ) {
        composable(Screen.Timer.route) {
            TimerScreen(navController = navController)
        }
        composable(Screen.Scramble.route) {
            ScrambleScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
        composable(Screen.CreateProfile.route) {
            CreateProfileScreen(navController = navController)
        }
    }
}
