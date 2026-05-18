package com.example.nammashasane.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Home : Screen("home_screen")
    object Add : Screen("add_screen/-1")
    object Detail : Screen("detail_screen/{shasaneId}") {
        fun createRoute(id: Int) = "detail_screen/$id"
    }
}