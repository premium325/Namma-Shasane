package com.example.nammashasane.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.nammashasane.viewmodel.ShasaneViewModel
import com.example.nammashasane.ui.screens.HomeScreen
import com.example.nammashasane.ui.screens.AddScreen
import com.example.nammashasane.ui.screens.DetailScreen
import com.example.nammashasane.ui.screens.SplashScreen

@Composable
fun SetupNavGraph(
    navController: NavHostController,
    viewModel: ShasaneViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // 1. Splash Screen
        composable(route = Screen.Splash.route) {
            SplashScreen(navController)
        }

        // 2. Home Screen
        composable(route = Screen.Home.route) {
            HomeScreen(navController, viewModel)
        }

        // 3. Add / Edit Screen Route
        // We update the route to accept an optional ID
        composable(
            route = "add_screen/{shasaneId}",
            arguments = listOf(
                navArgument("shasaneId") {
                    type = NavType.IntType
                    defaultValue = -1 // This allows the Home Screen to open AddScreen normally
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("shasaneId") ?: -1
            AddScreen(navController, viewModel, id)
        }

        // 4. Detail Screen Route
        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("shasaneId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("shasaneId") ?: 0
            DetailScreen(navController, viewModel, id)
        }
    }
}