package com.example.knightbattle

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable


@Composable
fun SetupNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Enter.route) {
        composable(
            route = Screen.Enter.route
        ) {
            EnterScreen(navController, viewModel())
        }

        composable(
            route = Screen.Main.route
        ) {
            val viewModel: MyViewModel = viewModel()
            MainScreen(viewModel)
        }

    }
}

