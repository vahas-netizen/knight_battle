package com.example.knightbattle

sealed class Screen (val route: String) {
    object Enter: Screen (route = "enter_screen")
    object Main: Screen (route = "detail_screen")
}